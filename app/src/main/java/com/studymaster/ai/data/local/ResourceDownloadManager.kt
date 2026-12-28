package com.studymaster.ai.data.local

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import okhttp3.Dns
import com.studymaster.ai.learning.ThreeDAssetPolicy
import com.studymaster.ai.learning.ThreeDAssetDescriptor
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import java.io.File
import java.io.FileOutputStream
import java.net.InetAddress
import java.net.Proxy
import java.util.concurrent.TimeUnit
import java.util.concurrent.ConcurrentHashMap
import java.util.Collections

data class DownloadSnapshot(
    val downloadId: Long,
    val status: Int,
    val bytesDownloaded: Long,
    val totalBytes: Long,
    val reason: Int
) {
    val progress: Float?
        get() = totalBytes.takeIf { it > 0 }?.let {
            (bytesDownloaded.toFloat() / it.toFloat()).coerceIn(0f, 1f)
        }
    val isComplete: Boolean get() = status == DownloadManager.STATUS_SUCCESSFUL
    val isActive: Boolean get() = status == DownloadManager.STATUS_PENDING || status == DownloadManager.STATUS_RUNNING
}

/**
 * Reject empty downloads and PDF URLs that actually return an HTML/error page.
 * This checks file bytes, not the untrusted filename or response headers.
 */
object DownloadedResourceValidation {
    private val pdfSignature = byteArrayOf(0x25, 0x50, 0x44, 0x46, 0x2D)

    fun requireExpectedLength(declaredLength: Long, actualLength: Long) {
        require(actualLength > 0L) { "المصدر أعاد ملفاً فارغاً." }
        require(declaredLength < 0L || actualLength == declaredLength) {
            "انقطع نقل الملف قبل اكتمال الحجم الذي أعلنه المصدر."
        }
    }

    fun requireValid(file: File, extension: String, expectedSha256: String? = null) {
        require(file.isFile && file.length() > 0L) { "المصدر أعاد ملفاً فارغاً." }
        if (extension.equals("pdf", ignoreCase = true)) {
            val matchesPdfSignature = file.inputStream().use { input ->
                val prefix = ByteArray(pdfSignature.size)
                val count = input.read(prefix)
                count == pdfSignature.size && prefix.contentEquals(pdfSignature)
            }
            require(matchesPdfSignature) { "الملف لا يحتوي على ترويسة PDF صحيحة؛ قد يكون صفحة خطأ من الموقع." }
        }
        if (expectedSha256 != null) {
            require(expectedSha256.matches(Regex("[A-Fa-f0-9]{64}"))) {
                "بصمة SHA-256 المعتمدة في بيانات المصدر غير صالحة."
            }
            require(sha256Hex(file).equals(expectedSha256, ignoreCase = true)) {
                "بصمة الملف لا تطابق البصمة المعتمدة من الفهرس؛ عُزل الملف ولم يُعتمد."
            }
        }
    }

    fun sha256Hex(file: File): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { byte ->
            (byte.toInt() and 0xff).toString(16).padStart(2, '0')
        }
    }
}

/** Strict parser for byte-range responses; never append a server-chosen offset. */
internal object DownloadRangeResponse {
    fun totalLength(contentRange: String?, expectedStart: Long): Long {
        require(expectedStart > 0L) { "A range response requires a non-zero local offset." }
        val match = contentRange?.let {
            Regex("^bytes (\\d+)-(\\d+)/(\\d+)$").matchEntire(it)
        } ?: throw IllegalArgumentException("Missing or invalid Content-Range.")
        val start = match.groupValues[1].toLong()
        val end = match.groupValues[2].toLong()
        val total = match.groupValues[3].toLong()
        require(start == expectedStart && end >= start && total > end) {
            "Content-Range does not continue the existing partial file."
        }
        return total
    }
}

/**
 * Controlled downloader: redirects are validated hop-by-hop and DNS results
 * are checked by the resolver used by the actual HTTP connection.
 * Files remain in app-private storage and IDs are scoped to their student.
 */
class ResourceDownloadManager(context: Context) {
    private val appContext = context.applicationContext
    private val ownership = appContext.getSharedPreferences("resource_download_ownership", Context.MODE_PRIVATE)
    private val records = appContext.getSharedPreferences("resource_download_records", Context.MODE_PRIVATE)
    private val legacyDownloadManager = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    private val downloadDirectory: File
        get() = File(appContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: appContext.filesDir, "study_resources")

    private val client = OkHttpClient.Builder()
        .proxy(Proxy.NO_PROXY)
        .protocols(listOf(Protocol.HTTP_1_1))
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .callTimeout(5, TimeUnit.MINUTES)
        .dns(object : Dns {
            override fun lookup(hostname: String): List<InetAddress> {
                val addresses = InetAddress.getAllByName(hostname).toList()
                require(addresses.isNotEmpty() && addresses.all(ResourceDownloadUrlPolicy::isPublicAddress)) {
                    "عنوان المصدر يحل إلى عنوان شبكة غير عام أو غير مسموح."
                }
                return addresses
            }
        })
        .build()

    @Synchronized
    fun enqueue(
        record: StudyRecord,
        policy: StudentExperiencePolicy,
        onProgress: ((DownloadSnapshot) -> Unit)? = null,
        downloadIdOverride: Long? = null,
        workKey: String? = null,
        retainPartialOnFailure: Boolean = false,
        onStarted: ((Long) -> Unit)? = null
    ): Long {
        require(policy.isConfigured && policy.allows(record)) { "resource is outside the active student's academic scope" }
        require(record.institutionId.isNotBlank()) { "institution identity is missing" }
        require(ResourceDownloadUrlPolicy.canDownload(record)) {
            "download requires verified source provenance, permitted usage rights and a valid HTTPS URL"
        }
        val expectedContentSha256 = record.contentSha256?.trim()
        require(expectedContentSha256 != null && expectedContentSha256.matches(Regex("[A-Fa-f0-9]{64}"))) {
            "لا يمكن اعتماد الكتاب: فهرس المصدر لا يحتوي على بصمة SHA-256 موثوقة."
        }

        val id = downloadIdOverride ?: records.getLong("next_id", FIRST_HTTP_DOWNLOAD_ID).coerceAtLeast(FIRST_HTTP_DOWNLOAD_ID)
        require(id >= FIRST_HTTP_DOWNLOAD_ID) { "معرف التنزيل الدائم غير صالح." }
        val existingOwner = ownership.getString(id.toString(), null)
        require(existingOwner == null || existingOwner == policy.studentScopeId) {
            "معرف التنزيل مرتبط بنطاق طالب آخر."
        }
        if (downloadIdOverride == null) {
            check(records.edit().putLong("next_id", id + 1L).commit()) { "تعذر إنشاء سجل التنزيل." }
        }
        check(ownership.edit().putString(id.toString(), policy.studentScopeId).commit()) { "تعذر حفظ ملكية التنزيل." }
        check(records.edit().putString(id.toString() + ".sha256", expectedContentSha256).commit()) {
            "تعذر حفظ بصمة المصدر المعتمدة."
        }
        if (workKey != null) {
            require(workKey.isNotBlank() && workKey.length <= 240)
            check(records.edit()
                .putLong(workMappingKey(workKey), id)
                .putBoolean(id.toString() + ".workManaged", true)
                .putString(id.toString() + ".workKey", workKey)
                .commit()) { "تعذر ربط التنزيل بمهمة الخلفية." }
        }
        val safeInstitution = ResourceDownloadUrlPolicy.safeFileToken(record.institutionId, "institution")
        val safeCode = ResourceDownloadUrlPolicy.safeFileToken(record.courseCode, "resource")
        val studentDirectory = studentDirectory(policy.studentScopeId)
        require(studentDirectory.isDirectory || studentDirectory.mkdirs()) {
            "تعذر إنشاء مساحة تنزيلات الطالب المعزولة."
        }
        val sourceName = Uri.parse(record.sourceUrl!!.trim()).lastPathSegment.orEmpty()
        val extension = sourceName.substringAfterLast('.', "").takeIf {
            it.matches(Regex("[A-Za-z0-9]{2,5}"))
        } ?: "bin"
        val target = File(studentDirectory, id.toString() + "_" + safeInstitution + "_" + safeCode + "." + extension)
        val temporary = File(studentDirectory, id.toString() + ".part")

        if (target.isFile) {
            val alreadyComplete = runCatching {
                DownloadedResourceValidation.requireValid(target, extension, expectedContentSha256)
            }.isSuccess
            if (alreadyComplete) {
                check(records.edit()
                    .putString(id.toString() + ".path", target.absolutePath)
                    .putInt(id.toString() + ".status", DownloadManager.STATUS_SUCCESSFUL)
                    .putLong(id.toString() + ".bytes", target.length())
                    .putLong(id.toString() + ".total", target.length())
                    .commit()) { "تعذر استعادة حالة الملف المكتمل." }
                onStarted?.invoke(id)
                return id
            }
            target.delete()
        }

        val expectedPartialLength = records.getLong(id.toString() + ".total", -1L)
        if (temporary.isFile && expectedPartialLength > 0L &&
            temporary.length() == expectedPartialLength &&
            runCatching { DownloadedResourceValidation.requireValid(temporary, extension, expectedContentSha256) }.isSuccess
        ) {
            check(temporary.renameTo(target)) { "تعذر اعتماد الملف الجزئي المكتمل." }
            check(records.edit()
                .putString(id.toString() + ".path", target.absolutePath)
                .putInt(id.toString() + ".status", DownloadManager.STATUS_SUCCESSFUL)
                .putLong(id.toString() + ".bytes", target.length())
                .putLong(id.toString() + ".total", target.length())
                .commit()) { "تعذر استعادة حالة الملف المكتمل." }
            onStarted?.invoke(id)
            return id
        }

        DownloadCancellationRegistry.begin(id)
        inFlightDownloadIds.add(id)
        try {
            onStarted?.invoke(id)
            check(records.edit()
                .putInt(id.toString() + ".status", DownloadManager.STATUS_RUNNING)
                .putLong(id.toString() + ".bytes", temporary.length())
                .putLong(id.toString() + ".total", -1L)
                .putInt(id.toString() + ".reason", 0)
                .commit()) { "تعذر حفظ حالة التنزيل." }
            downloadFollowingValidatedRedirects(record.sourceUrl.trim(), temporary, id, onProgress)
            DownloadCancellationRegistry.throwIfCancelled(id)
            DownloadedResourceValidation.requireValid(temporary, extension)
            DownloadCancellationRegistry.throwIfCancelled(id)
            check(temporary.renameTo(target)) { "تعذر حفظ الملف بعد اكتمال التنزيل." }
            check(records.edit()
                .putString(id.toString() + ".path", target.absolutePath)
                .putInt(id.toString() + ".status", DownloadManager.STATUS_SUCCESSFUL)
                .putLong(id.toString() + ".bytes", target.length())
                .putLong(id.toString() + ".total", target.length())
                .commit()) { "تعذر حفظ حالة التنزيل." }
            check(DownloadCancellationRegistry.complete(id)) { "تم إلغاء التنزيل قبل اعتماده النهائي." }
            return id
        } catch (error: Exception) {
            if (retainPartialOnFailure && error is java.io.IOException &&
                !DownloadCancellationRegistry.isCancelled(id)) {
                records.edit()
                    .putInt(id.toString() + ".status", DownloadManager.STATUS_RUNNING)
                    .putLong(id.toString() + ".bytes", temporary.length())
                    .putInt(id.toString() + ".reason", 0)
                    .commit()
            } else {
                temporary.delete()
                target.delete()
                records.edit()
                    .remove(id.toString() + ".status")
                    .remove(id.toString() + ".bytes")
                    .remove(id.toString() + ".total")
                    .remove(id.toString() + ".reason")
                    .remove(id.toString() + ".path")
                    .remove(id.toString() + ".sha256")
                    .remove(id.toString() + ".workManaged")
                    .remove(id.toString() + ".workKey")
                    .commit()
                ownership.edit().remove(id.toString()).commit()
                if (workKey != null) records.edit().remove(workMappingKey(workKey)).commit()
            }
            throw error
        } finally {
            inFlightDownloadIds.remove(id)
            activeCalls.remove(id)?.cancel()
            DownloadCancellationRegistry.finish(id)
        }
    }

    private fun downloadFollowingValidatedRedirects(
        initialUrl: String,
        destination: File,
        id: Long,
        onProgress: ((DownloadSnapshot) -> Unit)?
    ) {
        var lastNetworkError: java.io.IOException? = null
        for (attempt in 0..MAX_RESUME_RETRIES) {
            var current = initialUrl.toHttpUrlOrNull()
                ?: throw IllegalArgumentException("رابط المصدر غير صالح.")
            val offset = destination.takeIf { it.isFile }?.length() ?: 0L
            try {
                for (hop in 0..MAX_REDIRECTS) {
                    require(ResourceDownloadUrlPolicy.isAllowed(current.toString())) {
                        "تم رفض وجهة التنزيل لأنها لا تطابق سياسة HTTPS الآمنة."
                    }
                    DownloadCancellationRegistry.throwIfCancelled(id)
                    val requestBuilder = Request.Builder().url(current).get()
                    if (offset > 0L) requestBuilder.header("Range", "bytes=$offset-")
                    val call = client.newCall(requestBuilder.build())
                    activeCalls[id] = call
                    if (DownloadCancellationRegistry.isCancelled(id)) call.cancel()
                    call.execute().use { response ->
                        if (response.code in REDIRECT_CODES) {
                            require(hop < MAX_REDIRECTS) { "تجاوز المصدر الحد المسموح للتحويلات." }
                            val location = response.header("Location")
                                ?: throw IllegalStateException("أعاد المصدر تحويلاً دون وجهة.")
                            current = current.resolve(location)
                                ?: throw IllegalStateException("وجهة التحويل غير صالحة.")
                        } else {
                            if (response.code == 416 && offset > 0L) {
                                destination.delete()
                                throw java.io.IOException("تعذر متابعة النطاق المحفوظ؛ ستتم إعادة المحاولة من بداية الملف.")
                            }
                            if (response.code in TRANSIENT_HTTP_CODES) {
                                throw java.io.IOException("استجابة مؤقتة من المصدر (HTTP " + response.code + ").")
                            }
                            if (response.code != 200 && response.code != 206) {
                                throw IllegalStateException("فشل تنزيل المصدر (HTTP " + response.code + ").")
                            }
                            val resumed = response.code == 206
                            val contentRange = response.header("Content-Range")
                            val totalFromRange = if (resumed) {
                                DownloadRangeResponse.totalLength(contentRange, offset)
                            } else null
                            val body = response.body
                                ?: throw IllegalStateException("المصدر أعاد ملفاً فارغاً.")
                            val declaredLength = body.contentLength()
                            val totalLength = totalFromRange ?: declaredLength
                            require(totalLength <= MAX_DOWNLOAD_BYTES) {
                                "حجم الملف يتجاوز الحد المسموح للتنزيل."
                            }
                            records.edit().putLong(id.toString() + ".total", totalLength).apply()
                            require(destination.parentFile?.let { it.isDirectory || it.mkdirs() } == true) {
                                "تعذر تجهيز مجلد الطالب قبل حفظ الملف."
                            }
                            var downloadedBytes = if (resumed) offset else 0L
                            body.byteStream().use { input ->
                                FileOutputStream(destination, resumed).use { output ->
                                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                                    var lastProgressWrite = downloadedBytes
                                    while (true) {
                                        DownloadCancellationRegistry.throwIfCancelled(id)
                                        val count = input.read(buffer)
                                        if (count < 0) break
                                        downloadedBytes += count
                                        require(downloadedBytes <= MAX_DOWNLOAD_BYTES) {
                                            "حجم الملف تجاوز الحد المسموح أثناء التنزيل."
                                        }
                                        output.write(buffer, 0, count)
                                        if (downloadedBytes - lastProgressWrite >= PROGRESS_WRITE_INTERVAL_BYTES) {
                                            records.edit().putLong(id.toString() + ".bytes", downloadedBytes).apply()
                                            lastProgressWrite = downloadedBytes
                                            onProgress?.invoke(
                                                DownloadSnapshot(id, DownloadManager.STATUS_RUNNING, downloadedBytes, totalLength, 0)
                                            )
                                        }
                                    }
                                    output.fd.sync()
                                }
                            }
                            DownloadedResourceValidation.requireExpectedLength(totalLength, downloadedBytes)
                            records.edit().putLong(id.toString() + ".bytes", downloadedBytes).apply()
                            onProgress?.invoke(
                                DownloadSnapshot(id, DownloadManager.STATUS_RUNNING, downloadedBytes, totalLength, 0)
                            )
                            return
                        }
                    }
                }
                throw IllegalStateException("تعذر إكمال التنزيل.")
            } catch (error: java.io.IOException) {
                if (DownloadCancellationRegistry.isCancelled(id) || attempt == MAX_RESUME_RETRIES) throw error
                lastNetworkError = error
            }
        }
        throw lastNetworkError ?: java.io.IOException("تعذر استئناف التنزيل.")
    }

    /**
     * Recover legacy synchronous downloads only. WorkManager-owned records keep
     * their partial file and stable ID because WorkManager will recreate the
     * worker and continue with a validated HTTP Range request.
     */
    fun recoverInterruptedDownloads() {
        records.all.forEach { (key, value) ->
            if (key.endsWith(".status") && value == DownloadManager.STATUS_RUNNING) {
                val id = key.removeSuffix(".status").toLongOrNull() ?: return@forEach
                if (id !in inFlightDownloadIds && !records.getBoolean(id.toString() + ".workManaged", false)) {
                    partialFileFor(id).delete()
                    records.edit()
                        .putInt(key, DownloadManager.STATUS_FAILED)
                        .putInt(id.toString() + ".reason", DownloadManager.ERROR_FILE_ERROR)
                        .commit()
                }
            }
        }
    }

    /** Stable WorkManager mapping so a retried worker reuses the same partial-file ID. */
    fun downloadIdForWorkKey(workKey: String): Long? {
        if (workKey.isBlank()) return null
        return records.getLong(workMappingKey(workKey), 0L).takeIf { it >= FIRST_HTTP_DOWNLOAD_ID }
    }

    fun clearWorkMapping(workKey: String, downloadId: Long? = null) {
        if (workKey.isBlank()) return
        val editor = records.edit().remove(workMappingKey(workKey))
        if (downloadId != null) {
            editor.remove(downloadId.toString() + ".workManaged")
                .remove(downloadId.toString() + ".workKey")
        }
        editor.commit()
    }

    /** Removes an orphaned task whose resource or saved student profile no longer exists. */
    fun discardWorkDownload(workKey: String) {
        val id = downloadIdForWorkKey(workKey) ?: return
        if (inFlightDownloadIds.contains(id) || DownloadCancellationRegistry.isActive(id)) {
            DownloadCancellationRegistry.cancel(id)
            activeCalls[id]?.cancel()
            return
        }
        val path = records.getString(id.toString() + ".path", null)
        val targetDeleted = path?.let { runCatching { File(it).canonicalFile.delete() }.getOrDefault(false) } ?: true
        val partial = partialFileFor(id)
        val partialDeleted = partial.delete() || !partial.exists()
        if (!targetDeleted || !partialDeleted) return
        records.edit()
            .remove(workMappingKey(workKey))
            .remove(id.toString() + ".path")
            .remove(id.toString() + ".status")
            .remove(id.toString() + ".bytes")
            .remove(id.toString() + ".total")
            .remove(id.toString() + ".reason")
            .remove(id.toString() + ".sha256")
            .remove(id.toString() + ".workManaged")
            .remove(id.toString() + ".workKey")
            .commit()
        ownership.edit().remove(id.toString()).commit()
    }

    private fun studentDirectory(studentScopeId: String): File {
        val scopeToken = ResourceDownloadUrlPolicy.safeFileToken(studentScopeId, "student")
        return File(File(downloadDirectory, "students"), scopeToken)
    }

    private fun partialFileFor(downloadId: Long): File {
        val scopeId = ownership.getString(downloadId.toString(), null)
        val parent = scopeId?.let(::studentDirectory) ?: File(downloadDirectory, "quarantine")
        return File(parent, downloadId.toString() + ".part")
    }

    private fun workMappingKey(workKey: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(workKey.toByteArray(Charsets.UTF_8))
        val token = digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return "work_id_" + token
    }

    fun cancelDownloadsOutsideScope(policy: StudentExperiencePolicy): Int {
        require(policy.isConfigured && policy.ownsStudentScope(policy.studentScopeId)) {
            "a configured student policy is required"
        }
        var cancelled = 0
        ownership.all.forEach { (rawId, rawScope) ->
            val id = rawId.toLongOrNull()
            if (id == null || rawScope !is String || rawScope.isBlank()) {
                ownership.edit().remove(rawId).commit()
            } else if (isLegacyDownloadId(id)) {
                // Stop downloads queued by older app versions before they can
                // continue using DownloadManager's automatic redirect handling.
                if (cancelLegacyOwnedDownload(id)) cancelled++
            } else if (rawScope != policy.studentScopeId && deleteOwnedDownload(id)) cancelled++
        }
        return cancelled
    }

    fun cancelAllOwnedDownloads(): Int {
        var cancelled = 0
        ownership.all.keys.toList().forEach { rawId ->
            val id = rawId.toLongOrNull()
            if (id == null) ownership.edit().remove(rawId).commit()
            else if (isLegacyDownloadId(id)) {
                if (cancelLegacyOwnedDownload(id)) cancelled++
            } else if (deleteOwnedDownload(id)) cancelled++
        }
        return cancelled
    }

    fun query(downloadId: Long, policy: StudentExperiencePolicy): DownloadSnapshot? {
        if (!owns(downloadId, policy)) return null
        return DownloadSnapshot(
            downloadId = downloadId,
            status = records.getInt(downloadId.toString() + ".status", DownloadManager.STATUS_FAILED),
            bytesDownloaded = records.getLong(downloadId.toString() + ".bytes", 0L),
            totalBytes = records.getLong(downloadId.toString() + ".total", -1L),
            reason = records.getInt(downloadId.toString() + ".reason", 0)
        )
    }

    /** Returns only currently active downloads owned by the selected student. */
    fun activeDownloads(policy: StudentExperiencePolicy): List<DownloadSnapshot> {
        if (!policy.isConfigured || !policy.ownsStudentScope(policy.studentScopeId)) return emptyList()
        return ownership.all.entries.mapNotNull { (rawId, rawScope) ->
            val id = rawId.toLongOrNull() ?: return@mapNotNull null
            if (rawScope != policy.studentScopeId) return@mapNotNull null
            query(id, policy)?.takeIf { it.isActive }
        }.sortedBy { it.downloadId }
    }

    /**
     * Fetches a small interactive-book manifest into app-private storage.
     * The expected digest must originate from trusted catalogue metadata.
     * Redirects are intentionally not followed; the manifest must be hosted
     * at the exact allow-listed HTTPS URL stored with the book record.
     */
    fun downloadVerifiedInteractiveManifest(
        url: String,
        expectedSha256: String,
        bookId: String,
        policy: StudentExperiencePolicy
    ): Uri? {
        if (!policy.isConfigured || !policy.ownsStudentScope(policy.studentScopeId) ||
            bookId.isBlank() || bookId.length > 160 ||
            !expectedSha256.matches(Regex("[A-Fa-f0-9]{64}")) ||
            !ResourceDownloadUrlPolicy.isAllowed(url)
        ) return null

        val scopeToken = ResourceDownloadUrlPolicy.safeFileToken(policy.studentScopeId, "student")
        val bookToken = ResourceDownloadUrlPolicy.safeFileToken(bookId, "book")
        val folder = File(downloadDirectory, "interactive_manifests")
        if (!folder.exists() && !folder.mkdirs()) return null
        val target = File(folder, "${scopeToken}_${bookToken}.json")
        val temporary = File(folder, "${scopeToken}_${bookToken}.part")
        return runCatching {
            if (target.isFile && target.length() in 1..2_000_000L &&
                ThreeDAssetPolicy.sha256Hex(target.readBytes()).equals(expectedSha256, ignoreCase = true)
            ) return@runCatching Uri.fromFile(target)
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                require(response.isSuccessful && response.code !in 300..399)
                val body = response.body ?: error("empty manifest response")
                require(body.contentLength() in 1..2_000_000L)
                body.byteStream().use { input ->
                    FileOutputStream(temporary).use { output ->
                        val buffer = ByteArray(8 * 1024)
                        var total = 0L
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            require(total <= 2_000_000L)
                            output.write(buffer, 0, count)
                        }
                        output.fd.sync()
                        require(total > 0L)
                    }
                }
            }
            val bytes = temporary.readBytes()
            require(ThreeDAssetPolicy.sha256Hex(bytes).equals(expectedSha256, ignoreCase = true))
            require(bytes.toString(Charsets.UTF_8).isNotBlank())
            if (target.exists()) require(target.delete())
            require(temporary.renameTo(target))
            Uri.fromFile(target)
        }.getOrElse {
            temporary.delete()
            null
        }
    }

    /** Downloads a manifest-approved 3D asset into the active student's private store. */
    fun downloadVerifiedThreeDAsset(
        asset: ThreeDAssetDescriptor,
        bookId: String,
        policy: StudentExperiencePolicy
    ): Uri? {
        if (!policy.isConfigured || !policy.ownsStudentScope(policy.studentScopeId) ||
            bookId.isBlank() || !ThreeDAssetPolicy.canPreviewLocally(asset)
        ) return null

        val scopeToken = ResourceDownloadUrlPolicy.safeFileToken(policy.studentScopeId, "student")
        val bookToken = ResourceDownloadUrlPolicy.safeFileToken(bookId, "book")
        val assetToken = ResourceDownloadUrlPolicy.safeFileToken(asset.assetId, "asset")
        val extension = asset.format.name.lowercase()
        asset.localAssetPath?.let { relativePath ->
            val packageRoot = File(File(downloadDirectory, "interactive_packages"), "${scopeToken}_${bookToken}").canonicalFile
            val packagedFile = File(packageRoot, relativePath).canonicalFile
            if (packagedFile.path.startsWith(packageRoot.path + File.separator) &&
                packagedFile.isFile && packagedFile.length() == asset.fileSizeBytes
            ) {
                val digest = runCatching { ThreeDAssetPolicy.sha256Hex(packagedFile.readBytes()) }.getOrNull()
                if (digest.equals(asset.sha256, ignoreCase = true)) return Uri.fromFile(packagedFile)
            }
            if (asset.sourceUrl.isBlank()) return null
        }
        val folder = File(downloadDirectory, "interactive_assets")
        if (!folder.exists() && !folder.mkdirs()) return null
        val target = File(folder, "${scopeToken}_${bookToken}_${assetToken}.${extension}")
        val temporary = File(folder, "${scopeToken}_${bookToken}_${assetToken}.part")
        return runCatching {
            if (target.isFile && target.length() == asset.fileSizeBytes) {
                val existingDigest = ThreeDAssetPolicy.sha256Hex(target.readBytes())
                if (existingDigest.equals(asset.sha256, ignoreCase = true)) return@runCatching Uri.fromFile(target)
                require(target.delete())
            }
            val request = Request.Builder().url(asset.sourceUrl).get().build()
            client.newCall(request).execute().use { response ->
                require(response.isSuccessful && response.code !in 300..399)
                val body = response.body ?: error("empty 3D asset response")
                require(body.contentLength() == asset.fileSizeBytes)
                body.byteStream().use { input ->
                    FileOutputStream(temporary).use { output ->
                        val buffer = ByteArray(16 * 1024)
                        var total = 0L
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            total += count
                            require(total <= ThreeDAssetPolicy.MAX_ASSET_BYTES && total <= asset.fileSizeBytes)
                            output.write(buffer, 0, count)
                        }
                        output.fd.sync()
                        require(total == asset.fileSizeBytes)
                    }
                }
            }
            val digest = temporary.inputStream().use { input ->
                val md = java.security.MessageDigest.getInstance("SHA-256")
                val buffer = ByteArray(16 * 1024)
                while (true) {
                    val count = input.read(buffer)
                    if (count < 0) break
                    md.update(buffer, 0, count)
                }
                md.digest().joinToString("") { byte -> "%02x".format(byte.toInt() and 0xff) }
            }
            require(digest.equals(asset.sha256, ignoreCase = true))
            if (target.exists()) require(target.delete())
            require(temporary.renameTo(target))
            Uri.fromFile(target)
        }.getOrElse {
            temporary.delete()
            null
        }
    }

    fun completedUri(downloadId: Long, policy: StudentExperiencePolicy): Uri? {
        if (query(downloadId, policy)?.isComplete != true) return null
        val path = records.getString(downloadId.toString() + ".path", null) ?: return null
        val file = File(path).canonicalFile
        val root = downloadDirectory.canonicalFile
        if (!file.path.startsWith(root.path + File.separator) || !file.isFile) return null
        val trustedDigest = records.getString(downloadId.toString() + ".sha256", null) ?: return null
        if (!trustedDigest.matches(Regex("[A-Fa-f0-9]{64}")) ||
            !runCatching { DownloadedResourceValidation.sha256Hex(file).equals(trustedDigest, ignoreCase = true) }.getOrDefault(false)
        ) {
            file.renameTo(File(file.parentFile, file.name + ".corrupt"))
            records.edit()
                .putInt(downloadId.toString() + ".status", DownloadManager.STATUS_FAILED)
                .putInt(downloadId.toString() + ".reason", DownloadManager.ERROR_FILE_ERROR)
                .remove(downloadId.toString() + ".path")
                .commit()
            return null
        }
        return Uri.fromFile(file)
    }

    fun cancel(downloadId: Long, policy: StudentExperiencePolicy): Boolean {
        if (!owns(downloadId, policy)) return false
        return deleteOwnedDownload(downloadId)
    }

    /** Stops an active HTTP call without discarding its partial file for WorkManager rescheduling. */
    fun interruptWorkDownload(downloadId: Long, policy: StudentExperiencePolicy) {
        if (!owns(downloadId, policy)) return
        activeCalls[downloadId]?.cancel()
    }

    private fun owns(downloadId: Long, policy: StudentExperiencePolicy): Boolean =
        downloadId > 0 && policy.isConfigured && policy.ownsStudentScope(policy.studentScopeId) &&
            ownership.getString(downloadId.toString(), null) == policy.studentScopeId

    private fun deleteOwnedDownload(id: Long): Boolean {
        if (ownership.getString(id.toString(), null) == null) return false
        if (inFlightDownloadIds.contains(id) || DownloadCancellationRegistry.isActive(id)) {
            if (DownloadCancellationRegistry.cancel(id)) {
                activeCalls[id]?.cancel()
                return true
            }
            // Successful finalization already won. Do not turn a late cancel
            // tap into deletion while enqueue() is returning its completed ID.
            return false
        }
        if (isLegacyDownloadId(id)) return cancelLegacyOwnedDownload(id)
        val path = records.getString(id.toString() + ".path", null)
        val workKey = records.getString(id.toString() + ".workKey", null)
        val fileDeleted = path?.let { runCatching { File(it).canonicalFile.delete() }.getOrDefault(false) } ?: true
        val partial = partialFileFor(id)
        val partialDeleted = partial.delete() || !partial.exists()
        if (!fileDeleted || !partialDeleted) return false
        val editor = records.edit()
        listOf("path", "status", "bytes", "total", "reason", "sha256", "workManaged", "workKey").forEach { editor.remove(id.toString() + "." + it) }
        if (!editor.commit()) return false
        if (workKey != null) records.edit().remove(workMappingKey(workKey)).commit()
        return ownership.edit().remove(id.toString()).commit()
    }

    private fun cancelLegacyOwnedDownload(id: Long): Boolean {
        if (ownership.getString(id.toString(), null) == null) return false
        return try {
            legacyDownloadManager.remove(id)
            ownership.edit().remove(id.toString()).commit()
        } catch (_: Exception) {
            false
        }
    }

    private fun isLegacyDownloadId(id: Long): Boolean = id in 1 until FIRST_HTTP_DOWNLOAD_ID

    private companion object {
        val inFlightDownloadIds: MutableSet<Long> = Collections.newSetFromMap(ConcurrentHashMap<Long, Boolean>())
        val activeCalls: MutableMap<Long, Call> = ConcurrentHashMap()
        const val FIRST_HTTP_DOWNLOAD_ID = 0x534D000000000001L
        const val MAX_DOWNLOAD_BYTES = 100L * 1024L * 1024L
        const val PROGRESS_WRITE_INTERVAL_BYTES = 256L * 1024L
        const val MAX_REDIRECTS = 5
        const val MAX_RESUME_RETRIES = 2
        val REDIRECT_CODES = setOf(300, 301, 302, 303, 307, 308)
        val TRANSIENT_HTTP_CODES = setOf(408, 425, 429) + (500..599)
    }
}
