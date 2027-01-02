package com.studymaster.ai.data.repository

import android.content.Context
import com.studymaster.ai.data.local.LessonModelAssetEntity
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import org.json.JSONObject

class LessonModelAssetRepository(
    context: Context,
    database: StudyDatabase? = null,
    private val connectionFactory: (URL) -> HttpURLConnection = {
        it.openConnection() as HttpURLConnection
    }
) {
    private val app = context.applicationContext
    private val db = database ?: StudyDatabase.getInstance(app)
    private val dao = db.lessonModelAssetDao()

    suspend fun getForBook(profileId: String, bookId: String) = dao.getForBook(profileId, bookId)

    /** Trusted manifests are validated as a complete batch before any row is written. */
    suspend fun registerAll(assets: List<LessonModelAssetEntity>) {
        require(assets.isNotEmpty()) { "A model manifest must contain at least one verified asset" }
        require(assets.map { it.assetId }.distinct().size == assets.size) { "Duplicate model asset IDs" }
        assets.forEach(::validateMetadata)
        val profileIds = assets.map { it.profileId }.distinct()
        require(profileIds.size == 1) { "A manifest import is scoped to one student profile" }
        val profileId = profileIds.single()
        val profile = requireNotNull(db.studentProfileDao().getProfile(profileId))
        require(profile.isLocked) { "Student profile must be confirmed and locked" }
        assets.forEach { asset ->
            require(db.studyBookDao().getBook(profileId, asset.bookId) != null) {
                "Model asset references a book that is not assigned to this profile"
            }
        }
        val prepared = assets.map { incoming ->
            val existing = dao.getAsset(incoming.assetId, incoming.profileId, incoming.bookId)
            val sameVerifiedSource = existing != null &&
                existing.sourceUrl == incoming.sourceUrl &&
                existing.expectedSizeBytes == incoming.expectedSizeBytes &&
                existing.expectedSha256.equals(incoming.expectedSha256, true) &&
                existing.mimeType == incoming.mimeType &&
                existing.rightsStatus == incoming.rightsStatus &&
                existing.rightsEvidenceUrl == incoming.rightsEvidenceUrl &&
                existing.attributionText == incoming.attributionText &&
                existing.lessonId == incoming.lessonId &&
                existing.lessonTitle == incoming.lessonTitle &&
                existing.pageIndex == incoming.pageIndex &&
                existing.locatorHref == incoming.locatorHref
            if (sameVerifiedSource) {
                incoming.copy(
                    localRelativePath = existing!!.localRelativePath,
                    downloadState = existing.downloadState,
                    verifiedAt = existing.verifiedAt
                )
            } else {
                incoming.copy(localRelativePath = null, downloadState = "pending", verifiedAt = null)
            }
        }
        dao.upsertAll(prepared)
    }

    suspend fun register(asset: LessonModelAssetEntity) = registerAll(listOf(asset))

    private fun validateMetadata(asset: LessonModelAssetEntity) {
        require(asset.assetId.matches(Regex("[A-Za-z0-9._-]{1,120}")))
        require(asset.profileId.isNotBlank() && asset.bookId.isNotBlank() &&
            asset.lessonId.isNotBlank() && asset.lessonTitle.isNotBlank())
        require((asset.pageIndex != null && asset.pageIndex >= 0 && asset.locatorHref.isNullOrBlank()) ||
            (asset.pageIndex == null && !asset.locatorHref.isNullOrBlank())) {
            "Exactly one PDF page index or EPUB locator is required"
        }
        require(URL(asset.sourceUrl).let { it.protocol.equals("https", true) && it.host.isNotBlank() })
        require(asset.expectedSizeBytes in 1..100_000_000L)
        require(asset.expectedSha256.matches(Regex("(?i)[a-f0-9]{64}")))
        require(asset.mimeType.substringBefore(';').trim().equals("model/gltf-binary", true))
        require(asset.rightsStatus in setOf("redistribution_allowed", "public_domain"))
        require(URL(asset.rightsEvidenceUrl).let { it.protocol.equals("https", true) && it.host.isNotBlank() })
        require(asset.attributionText.isNotBlank()) { "Creator/source attribution is required" }
    }

    suspend fun download(profileId: String, bookId: String, assetId: String): String = withContext(Dispatchers.IO) {
        val asset = requireNotNull(dao.getAsset(assetId, profileId, bookId))
        require(asset.rightsStatus in setOf("redistribution_allowed", "public_domain"))
        val relative = "models/$profileId/$bookId/$assetId.glb"
        val root = File(app.filesDir, "models").canonicalFile
        val target = File(app.filesDir, relative).canonicalFile
        require(target.path.startsWith(root.path + File.separator))
        target.parentFile?.mkdirs()
        val temp = File(target.parentFile, target.name + ".part")
        var backup: File? = null
        var installed = false
        var connection: HttpURLConnection? = null
        try {
            connection = connectionFactory(URL(asset.sourceUrl)).apply {
                connectTimeout = 20000
                readTimeout = 30000
                instanceFollowRedirects = false
                requestMethod = "GET"
            }
            require(connection.responseCode == HttpURLConnection.HTTP_OK)
            val mime = connection.contentType.orEmpty().substringBefore(';').trim()
            require(mime.equals("model/gltf-binary", true) || mime.equals("application/octet-stream", true))
            require(connection.contentLengthLong == asset.expectedSizeBytes)
            connection.inputStream.use { input ->
                temp.outputStream().buffered().use { output ->
                    val buffer = ByteArray(16384)
                    var total = 0L
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        require(total <= asset.expectedSizeBytes)
                        output.write(buffer, 0, count)
                    }
                    require(total == asset.expectedSizeBytes)
                }
            }
            require(temp.length() == asset.expectedSizeBytes && isValidGlb(temp))
            require(sha256(temp).equals(asset.expectedSha256, true))

            // Keep the previous verified file until the replacement is installed
            // and the database state has been committed successfully.
            if (target.exists()) {
                backup = File(target.parentFile, target.name + ".bak")
                if (backup!!.exists()) check(backup!!.delete())
                check(target.renameTo(backup!!)) { "Could not preserve the previous model file" }
            }
            check(temp.renameTo(target)) { "Could not install the verified model file" }
            installed = true
            dao.markVerified(assetId, profileId, bookId, relative, System.currentTimeMillis())
            backup?.delete()
            relative
        } catch (error: Exception) {
            temp.delete()
            if (installed && target.exists()) target.delete()
            backup?.let { previous ->
                if (previous.exists() && !target.exists()) previous.renameTo(target)
            }
            dao.resetDownload(assetId, profileId, bookId, System.currentTimeMillis())
            throw error
        } finally {
            connection?.disconnect()
        }
    }

    fun resolveVerifiedPath(asset: LessonModelAssetEntity): String? {
        val relativePath = asset.localRelativePath ?: return null
        if (asset.downloadState != "verified" || asset.verifiedAt == null ||
            relativePath.contains("..") || relativePath.startsWith("/")) return null
        val root = File(app.filesDir, "models").canonicalFile
        val file = File(app.filesDir, relativePath).canonicalFile
        if (!file.path.startsWith(root.path + File.separator) || !file.isFile || !file.canRead()) return null
        if (file.length() != asset.expectedSizeBytes || !isValidGlb(file)) return null
        return file.path.takeIf { sha256(file).equals(asset.expectedSha256, true) }
    }

    private fun isValidGlb(file: File): Boolean = runCatching {
        RandomAccessFile(file, "r").use { input ->
            if (input.length() < 20L) return false
            val header = ByteArray(12)
            input.readFully(header)
            val headerBuffer = java.nio.ByteBuffer.wrap(header).order(java.nio.ByteOrder.LITTLE_ENDIAN)
            val magic = ByteArray(4).also { headerBuffer.get(it) }
            val version = headerBuffer.int
            val declaredLength = headerBuffer.int.toLong()
            if (!magic.contentEquals(byteArrayOf(0x67, 0x6c, 0x54, 0x46)) ||
                version != 2 || declaredLength != input.length()) return false

            val jsonLength = readLittleEndianInt(input)
            val jsonType = readLittleEndianInt(input)
            if (jsonLength <= 0 || jsonLength % 4 != 0 ||
                jsonType != 0x4E4F534A || 20L + jsonLength > input.length()) return false

            val jsonBytes = ByteArray(jsonLength)
            input.readFully(jsonBytes)
            val document = JSONObject(String(jsonBytes, Charsets.UTF_8).trimEnd(' ', '\u0000'))
            if (document.getJSONObject("asset").optString("version") != "2.0") return false

            val buffers = document.optJSONArray("buffers")
            if (buffers != null && buffers.length() > 0) {
                if (input.length() - input.filePointer < 8L) return false
                val binaryLength = readLittleEndianInt(input)
                val binaryType = readLittleEndianInt(input)
                if (binaryLength <= 0 || binaryLength % 4 != 0 ||
                    binaryType != 0x004E4942 ||
                    input.filePointer + binaryLength != input.length()) return false
                val declaredBufferBytes = buffers.getJSONObject(0).getLong("byteLength")
                if (declaredBufferBytes < 0 || declaredBufferBytes > binaryLength ||
                    binaryLength - declaredBufferBytes > 3L) return false
            } else if (input.filePointer != input.length()) {
                return false
            }
            true
        }
    }.getOrDefault(false)

    private fun readLittleEndianInt(input: RandomAccessFile): Int {
        val bytes = ByteArray(4)
        input.readFully(bytes)
        return java.nio.ByteBuffer.wrap(bytes).order(java.nio.ByteOrder.LITTLE_ENDIAN).int
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(32768)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                digest.update(buffer, 0, n)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }
}
