package com.studymaster.ai.data.local

import android.graphics.pdf.PdfRenderer
import androidx.core.app.NotificationCompat
import com.studymaster.ai.learning.AppNotificationController
import com.studymaster.ai.learning.VerifiedBookInteractiveManifestDecoder
import java.io.File
import java.util.UUID

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

/**
 * Durable download execution.
 *
 * WorkManager persists the request and retries the same work key. The downloader
 * maps that key to one stable file ID, so a process restart can continue from the
 * verified local byte offset instead of creating a second partial file.
 */
private data class InteractiveBundleReadiness(
    val verified: Boolean,
    val translationsReady: Boolean
)

class ResourceDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    @Volatile private var activeDownloadId: Long? = null
    @Volatile private var activePolicy: StudentExperiencePolicy? = null
    private val lifecycleLock = Any()

    override suspend fun doWork(): Result {
        val recordId = inputData.getLong(KEY_RECORD_ID, -1L)
        val scopeId = inputData.getString(KEY_SCOPE_ID).orEmpty()
        val workKey = inputData.getString(KEY_WORK_KEY).orEmpty()
        if (recordId <= 0L || scopeId.isBlank() || workKey.isBlank() ||
            workKey != ResourceDownloadWork.workKey(recordId, scopeId)
        ) return Result.failure()

        val database = StudyMasterDatabase.getInstance(applicationContext)
        val dao = database.studyRecordDao()
        val downloader = ResourceDownloadManager(applicationContext)
        val record = dao.findById(recordId) ?: run {
            withContext(Dispatchers.IO) { downloader.discardWorkDownload(workKey) }
            return Result.failure()
        }
        val profile = StudentPreferences(applicationContext).profileForScope(scopeId) ?: run {
            withContext(Dispatchers.IO) { downloader.discardWorkDownload(workKey) }
            dao.clearDownload(recordId, scopeId)
            return Result.failure()
        }
        val policy = StudentExperiencePolicy.resolve(profile)
        if (!policy.isConfigured || policy.studentScopeId != scopeId || !policy.allows(record) ||
            !ResourceDownloadUrlPolicy.canDownload(record)
        ) {
            withContext(Dispatchers.IO) { downloader.discardWorkDownload(workKey) }
            dao.clearDownload(recordId, scopeId)
            return Result.failure()
        }

        val repository = StudyLibraryRepository(dao)
        val existingId = downloader.downloadIdForWorkKey(workKey)
        activePolicy = policy
        val cancellationDownloadId = AtomicReference(existingId)
        currentCoroutineContext()[Job]?.invokeOnCompletion { cause ->
            if (cause is CancellationException) {
                cancellationDownloadId.get()?.let { downloader.interruptWorkDownload(it, policy) }
            }
        }

        return try {
            val id = withContext(Dispatchers.IO) {
                downloader.enqueue(
                    record = record,
                    policy = policy,
                    onStarted = { startedId ->
                        synchronized(lifecycleLock) {
                            activeDownloadId = startedId
                            cancellationDownloadId.set(startedId)
                            activePolicy = policy
                            if (isStopped) throw java.io.InterruptedIOException("تم إيقاف مهمة التنزيل.")
                            runBlocking {
                                repository.attachDownload(record, policy, startedId)
                                setProgress(
                                    Data.Builder()
                                        .putLong(KEY_DOWNLOAD_ID, startedId)
                                        .putLong(KEY_BYTES, downloader.query(startedId, policy)?.bytesDownloaded ?: 0L)
                                        .putLong(KEY_TOTAL, downloader.query(startedId, policy)?.totalBytes ?: -1L)
                                        .build()
                                )
                            }
                        }
                    },
                    onProgress = { snapshot ->
                        runBlocking {
                            setProgress(
                                Data.Builder()
                                    .putLong(KEY_DOWNLOAD_ID, snapshot.downloadId)
                                    .putLong(KEY_BYTES, snapshot.bytesDownloaded)
                                    .putLong(KEY_TOTAL, snapshot.totalBytes)
                                    .build()
                            )
                        }
                    },
                    downloadIdOverride = existingId,
                    workKey = workKey,
                    retainPartialOnFailure = true
                )
            }
            if (isStopped) {
                withContext(NonCancellable) {
                    cleanup(recordId, scopeId, workKey, id, policy, downloader, dao)
                }
                return Result.failure()
            }
            val latestRecord = dao.findById(recordId)
                ?: error("لم يعد المورد موجوداً في المكتبة.")
            require(
                latestRecord.sourceUrl == record.sourceUrl &&
                    latestRecord.sourcePublisher == record.sourcePublisher &&
                    latestRecord.edition == record.edition &&
                    policy.allows(latestRecord) &&
                    ResourceDownloadUrlPolicy.canDownload(latestRecord)
            ) { "تغير مصدر المورد أو نطاقه أثناء التنزيل؛ لن يُعتمد الملف القديم." }
            val bundleReadiness = withContext(Dispatchers.IO) {
                prefetchInteractiveBookBundle(latestRecord, profile, policy, id, downloader)
            }
            repository.markDownloaded(latestRecord, policy, true)
            notifyDownloadResult(
                profile.studentId,
                latestRecord.courseName,
                succeeded = true,
                interactiveBundleVerified = bundleReadiness.verified,
                offlineReadingReady = latestRecord.interactiveManifestUrl != null &&
                    latestRecord.interactiveManifestSha256 != null &&
                    bundleReadiness.verified,
                offlineTranslationReady = bundleReadiness.translationsReady
            )
            setProgress(
                Data.Builder()
                    .putLong(KEY_DOWNLOAD_ID, id)
                    .putLong(KEY_BYTES, downloader.query(id, policy)?.bytesDownloaded ?: 0L)
                    .putLong(KEY_TOTAL, downloader.query(id, policy)?.totalBytes ?: -1L)
                    .putInt(KEY_PERCENT, 100)
                    .build()
            )
            Result.success(Data.Builder().putLong(KEY_DOWNLOAD_ID, id).build())
        } catch (_: CancellationException) {
            val stoppedId = activeDownloadId ?: existingId
            val resumable = isStopped && stoppedId != null &&
                downloader.query(stoppedId, policy) != null &&
                !DownloadCancellationRegistry.isCancelled(stoppedId)
            if (resumable) Result.retry()
            else {
                withContext(NonCancellable) {
                    cleanup(recordId, scopeId, workKey, stoppedId, policy, downloader, dao)
                }
                Result.failure()
            }
        } catch (error: IOException) {
            val stoppedId = activeDownloadId ?: existingId
            if (isStopped) {
                val resumable = stoppedId != null &&
                    downloader.query(stoppedId, policy) != null &&
                    !DownloadCancellationRegistry.isCancelled(stoppedId)
                if (resumable) {
                    Result.retry()
                } else {
                    withContext(NonCancellable) {
                        cleanup(recordId, scopeId, workKey, stoppedId, policy, downloader, dao)
                    }
                    Result.failure()
                }
            } else if (runAttemptCount < MAX_WORK_RETRIES) {
                Result.retry()
            } else {
                cleanup(recordId, scopeId, workKey, stoppedId, policy, downloader, dao)
                notifyDownloadResult(profile.studentId, record.courseName, succeeded = false)
                Result.failure()
            }
        } catch (_: Exception) {
            cleanup(recordId, scopeId, workKey, activeDownloadId ?: existingId, policy, downloader, dao)
            notifyDownloadResult(profile.studentId, record.courseName, succeeded = false)
            Result.failure()
        } finally {
            activeDownloadId = null
            activePolicy = null
        }
    }

    /**
     * Prefetches a verified interactive manifest and its page-linked 3D assets
     * as part of the same student-scoped book download. A missing/invalid sidecar
     * never invalidates an otherwise successful PDF download.
     */
    private fun prefetchInteractiveBookBundle(
        record: StudyRecord,
        profile: StudentStudyProfile,
        policy: StudentExperiencePolicy,
        downloadId: Long,
        downloader: ResourceDownloadManager
    ): InteractiveBundleReadiness {
        val manifestUrl = record.interactiveManifestUrl
        val manifestSha256 = record.interactiveManifestSha256
        if (manifestUrl == null && manifestSha256 == null) return InteractiveBundleReadiness(true, false)
        if (manifestUrl.isNullOrBlank() || manifestSha256.isNullOrBlank()) return InteractiveBundleReadiness(false, false)
        val bookId = UUID.nameUUIDFromBytes(
            listOf(
                profile.institutionId,
                profile.college,
                profile.department,
                profile.program,
                record.courseCode,
                record.academicYear,
                record.edition.orEmpty()
            ).joinToString("|").toByteArray(Charsets.UTF_8)
        ).toString()

        return runCatching {
            val manifestUri = downloader.downloadVerifiedInteractiveManifest(
                url = manifestUrl,
                expectedSha256 = manifestSha256,
                bookId = bookId,
                policy = policy
            ) ?: return@runCatching InteractiveBundleReadiness(false, false)
            val manifestFile = File(manifestUri.path ?: return@runCatching InteractiveBundleReadiness(false, false))
            if (!manifestFile.isFile || manifestFile.length() !in 1..2_000_000L) return@runCatching InteractiveBundleReadiness(false, false)
            val source = manifestFile.readText(Charsets.UTF_8)
            val manifest = VerifiedBookInteractiveManifestDecoder.decode(
                source = source,
                expectedBookId = bookId,
                trustedSha256 = manifestSha256
            ) ?: return@runCatching InteractiveBundleReadiness(false, false)

            val pdfUri = downloader.completedUri(downloadId, policy) ?: return@runCatching InteractiveBundleReadiness(false, false)
            val pageCount = applicationContext.contentResolver
                .openFileDescriptor(pdfUri, "r")
                ?.use { descriptor -> PdfRenderer(descriptor).use { renderer -> renderer.pageCount } }
                ?: return@runCatching InteractiveBundleReadiness(false, false)
            if (!manifest.isValidFor(pageCount)) return@runCatching InteractiveBundleReadiness(false, false)

            manifest.pageAssets.values.flatten()
                .distinctBy { it.assetId }
                .forEach { asset ->
                    downloader.downloadVerifiedThreeDAsset(asset, bookId, policy)
                }
            InteractiveBundleReadiness(
                verified = true,
                translationsReady = manifest.pageTranslations.isNotEmpty()
            )
        }.getOrDefault(InteractiveBundleReadiness(false, false))
    }

    private suspend fun notifyDownloadResult(
        studentId: String,
        courseName: String,
        succeeded: Boolean,
        interactiveBundleVerified: Boolean = true,
        offlineReadingReady: Boolean = false,
        offlineTranslationReady: Boolean = false
    ) {
        // A verified manifest + its page assets is a real offline-reading readiness event.
        // Route it to the reading channel instead of emitting a second download alert.
        val channelId = if (succeeded && offlineReadingReady) {
            AppNotificationController.CHANNEL_READING
        } else {
            AppNotificationController.CHANNEL_DOWNLOADS
        }
        val title = when {
            !succeeded -> "تعذر إكمال تنزيل الكتاب"
            offlineTranslationReady -> "الكتاب والترجمة جاهزان دون اتصال"
            offlineReadingReady -> "الكتاب جاهز للقراءة دون اتصال"
            else -> "اكتمل تنزيل الكتاب"
        }
        val message = when {
            !succeeded -> "لم يكتمل تنزيل «$courseName». يمكنك إعادة المحاولة من إدارة التنزيلات."
            succeeded && !interactiveBundleVerified ->
                "تم تنزيل «$courseName»، لكن تعذر التحقق من حزمة المجسمات المرتبطة."
            offlineTranslationReady -> "تم التحقق من ملف الكتاب وبيانات الترجمة السطرية؛ يمكنك استخدامهما دون اتصال."
            offlineReadingReady -> "اكتملت حزمة الكتاب التفاعلية والتحقق من مواردها لملفك الدراسي."
            else -> "أصبح «$courseName» جاهزًا للقراءة دون اتصال."
        }
        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(android.R.drawable.stat_sys_download_done)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        AppNotificationController.post(
            applicationContext,
            studentId,
            (recordNotificationId(studentId, courseName)),
            channelId,
            notification
        )
    }

    private fun recordNotificationId(studentId: String, courseName: String): Int {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest("$studentId|$courseName".toByteArray(Charsets.UTF_8))
        val value = ((digest[0].toInt() and 0xff) shl 24) or
            ((digest[1].toInt() and 0xff) shl 16) or
            ((digest[2].toInt() and 0xff) shl 8) or
            (digest[3].toInt() and 0xff)
        return if (value == Int.MIN_VALUE) 1 else kotlin.math.abs(value).coerceAtLeast(1)
    }

    private suspend fun cleanup(
        recordId: Long,
        scopeId: String,
        workKey: String,
        downloadId: Long?,
        policy: StudentExperiencePolicy,
        downloader: ResourceDownloadManager,
        dao: StudyRecordDao
    ) {
        withContext(Dispatchers.IO) {
            if (downloadId != null) downloader.cancel(downloadId, policy)
            downloader.clearWorkMapping(workKey, downloadId)
        }
        dao.clearDownload(recordId, scopeId)
    }

    companion object {
        const val KEY_RECORD_ID = "resource_record_id"
        const val KEY_SCOPE_ID = "resource_student_scope_id"
        const val KEY_WORK_KEY = "resource_work_key"
        const val KEY_DOWNLOAD_ID = "resource_download_id"
        const val KEY_BYTES = "resource_download_bytes"
        const val KEY_TOTAL = "resource_download_total"
        const val KEY_PERCENT = "resource_download_percent"
        private const val MAX_WORK_RETRIES = 3
    }
}

/** Enqueues one durable, student-scoped worker per resource record. */
object ResourceDownloadWork {
    const val TAG = "study-resource-download"

    fun workKey(recordId: Long, studentScopeId: String): String {
        require(recordId > 0L && studentScopeId.isNotBlank())
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(studentScopeId.toByteArray(Charsets.UTF_8))
        val scopeToken = digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return "resource-download|$scopeToken|$recordId"
    }

    /**
     * Automatically queues every approved resource matching the active student's
     * exact academic profile. Unique work keys make repeated startup/profile checks idempotent.
     */
    suspend fun enqueueAvailableForStudent(
        context: Context,
        profile: StudentStudyProfile,
        repository: StudyLibraryRepository
    ): Int {
        val policy = StudentExperiencePolicy.resolve(profile)
        if (!policy.isConfigured || !policy.ownsStudentScope(policy.studentScopeId)) return 0
        val records = repository.observeCoursesForStudent(profile).first()
        val eligible = records.filter { record ->
            policy.allows(record) &&
                ResourceDownloadUrlPolicy.canDownload(record) &&
                !(record.isDownloaded && record.downloadStudentScopeId == policy.studentScopeId)
        }
        eligible.forEach { record -> enqueue(context, record, policy) }
        return eligible.size
    }

    fun enqueue(context: Context, record: StudyRecord, policy: StudentExperiencePolicy): String {
        require(policy.isConfigured && policy.ownsStudentScope(policy.studentScopeId) && policy.allows(record))
        require(ResourceDownloadUrlPolicy.canDownload(record))
        val key = workKey(record.id, policy.studentScopeId)
        val name = uniqueName(key)
        val request = OneTimeWorkRequestBuilder<ResourceDownloadWorker>()
            .setInputData(
                Data.Builder()
                    .putLong(ResourceDownloadWorker.KEY_RECORD_ID, record.id)
                    .putString(ResourceDownloadWorker.KEY_SCOPE_ID, policy.studentScopeId)
                    .putString(ResourceDownloadWorker.KEY_WORK_KEY, key)
                    .build()
            )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .addTag(TAG)
            .addTag(scopeTag(policy.studentScopeId))
            .build()
        WorkManager.getInstance(context.applicationContext)
            .enqueueUniqueWork(name, ExistingWorkPolicy.KEEP, request)
            .result.get()
        return key
    }

    fun cancel(context: Context, workKey: String) {
        if (workKey.isBlank()) return
        WorkManager.getInstance(context.applicationContext).cancelUniqueWork(uniqueName(workKey))
    }

    fun workInfo(context: Context, workKey: String): WorkInfo? {
        if (workKey.isBlank()) return null
        val infos = WorkManager.getInstance(context.applicationContext)
            .getWorkInfosForUniqueWork(uniqueName(workKey)).get()
        return infos.firstOrNull { !it.state.isFinished } ?: infos.lastOrNull()
    }

    /** Cancels queued/running work belonging to every other saved student scope. */
    fun cancelOutsideScope(context: Context, activeScopeId: String): Int {
        val manager = WorkManager.getInstance(context.applicationContext)
        val infos = manager.getWorkInfosByTag(TAG).get()
        val activeTag = scopeTag(activeScopeId)
        val outside = infos.filter { info ->
            !info.state.isFinished && info.tags.any { it.startsWith("student-scope:") } &&
                scopeFromTags(info) != activeTag
        }
        outside.forEach { manager.cancelWorkById(it.id) }
        return outside.size
    }

    fun cancelAll(context: Context): Int {
        val manager = WorkManager.getInstance(context.applicationContext)
        val infos = manager.getWorkInfosByTag(TAG).get()
        val active = infos.filter { !it.state.isFinished }
        active.forEach { manager.cancelWorkById(it.id) }
        return active.size
    }

    private fun scopeTag(scopeId: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(scopeId.toByteArray(Charsets.UTF_8))
        return "student-scope:" + digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }

    private fun scopeFromTags(info: WorkInfo): String =
        info.tags.firstOrNull { it.startsWith("student-scope:") }.orEmpty()

    private fun uniqueName(workKey: String): String {
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest(workKey.toByteArray(Charsets.UTF_8))
        return "resource-download-" + digest.joinToString("") { "%02x".format(it.toInt() and 0xff) }
    }
}
