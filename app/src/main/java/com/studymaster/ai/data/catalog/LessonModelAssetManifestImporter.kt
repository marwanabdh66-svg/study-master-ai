package com.studymaster.ai.data.catalog

import android.content.Context
import com.studymaster.ai.data.local.LessonModelAssetEntity
import com.studymaster.ai.data.repository.LessonModelAssetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.InputStream
import java.net.URL
import java.security.MessageDigest

data class LessonModelManifestImportResult(val importedAssets: Int, val manifestVersion: Int)

/**
 * Imports a curator-authored manifest. It never discovers or guesses asset URLs.
 * Every entry must identify a real profile book and one exact EPUB locator or PDF page.
 */
class LessonModelAssetManifestImporter(context: Context) {
    private val repository = LessonModelAssetRepository(context.applicationContext)

    suspend fun importFrom(profileId: String, input: InputStream): LessonModelManifestImportResult =
        withContext(Dispatchers.IO) {
            require(profileId.isNotBlank())
            val bytes = input.use { stream ->
                val output = java.io.ByteArrayOutputStream()
                val buffer = ByteArray(8192)
                while (true) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    require(output.size() + count <= MAX_MANIFEST_BYTES) {
                        "Lesson model manifest exceeds the supported size"
                    }
                    output.write(buffer, 0, count)
                }
                output.toByteArray()
            }
            val root = JSONObject(String(bytes, Charsets.UTF_8))
            val manifest = root.getJSONObject("manifest")
            val version = manifest.getInt("formatVersion")
            require(version == SUPPORTED_FORMAT_VERSION) { "Unsupported lesson model manifest version" }
            val parsed = parseAssets(profileId, root)
            repository.registerAll(parsed)
            LessonModelManifestImportResult(parsed.size, version)
        }

    companion object {
        private const val SUPPORTED_FORMAT_VERSION = 1
        private const val MAX_MANIFEST_BYTES = 1_048_576

        internal fun parseAssets(profileId: String, root: JSONObject): List<LessonModelAssetEntity> {
            val manifest = root.getJSONObject("manifest")
            require(manifest.getString("catalogId").isNotBlank())
            val assets = root.getJSONArray("assets")
            require(assets.length() in 1..500) { "Manifest must contain at least one real model asset" }
            val now = System.currentTimeMillis()
            val parsed = (0 until assets.length()).map { index ->
                val item = assets.getJSONObject(index)
                val pageIndex = if (item.has("pageIndex") && !item.isNull("pageIndex")) {
                    item.getInt("pageIndex")
                } else null
                val locatorHref = item.optString("locatorHref").takeIf { it.isNotBlank() }
                require((pageIndex != null && pageIndex >= 0 && locatorHref == null) ||
                    (pageIndex == null && locatorHref != null)) {
                    "Each model must point to exactly one PDF page or EPUB locator"
                }
                val sourceUrl = item.getString("sourceUrl")
                val rightsEvidenceUrl = item.getString("rightsEvidenceUrl")
                require(URL(sourceUrl).protocol.equals("https", true))
                require(URL(rightsEvidenceUrl).protocol.equals("https", true))
                val rightsStatus = item.getString("rightsStatus")
                require(rightsStatus in setOf("redistribution_allowed", "public_domain")) {
                    "Only redistribution-cleared or public-domain assets may enter the student catalog"
                }
                val mime = item.getString("mimeType").substringBefore(';').trim()
                require(mime.equals("model/gltf-binary", true))
                val hash = item.getString("sha256")
                require(hash.matches(Regex("(?i)[a-f0-9]{64}")))
                val size = item.getLong("sizeBytes")
                require(size in 1..100_000_000L)
                val manifestAssetId = item.getString("assetId")
                require(manifestAssetId.matches(Regex("[A-Za-z0-9._-]{1,100}")))
                val profilePrefix = MessageDigest.getInstance("SHA-256")
                    .digest(profileId.toByteArray(Charsets.UTF_8))
                    .take(6).joinToString("") { "%02x".format(it) }
                LessonModelAssetEntity(
                    // The Room primary key is global, so scope it to a profile to
                    // keep identical manifest assets isolated across student profiles.
                    assetId = "$profilePrefix-$manifestAssetId",
                    profileId = profileId,
                    bookId = item.getString("bookId"),
                    lessonId = item.getString("lessonId"),
                    lessonTitle = item.getString("lessonTitle"),
                    pageIndex = pageIndex,
                    locatorHref = locatorHref,
                    sourceUrl = sourceUrl,
                    expectedSizeBytes = size,
                    expectedSha256 = hash.lowercase(),
                    mimeType = mime,
                    rightsStatus = rightsStatus,
                    rightsEvidenceUrl = rightsEvidenceUrl,
                    attributionText = item.getString("attribution"),
                    localRelativePath = null,
                    downloadState = "pending",
                    verifiedAt = null,
                    updatedAt = now
                )
            }
            require(parsed.map { it.assetId }.distinct().size == parsed.size) {
                "Duplicate assetId values in lesson model manifest"
            }
            parsed
        }
    }
}
