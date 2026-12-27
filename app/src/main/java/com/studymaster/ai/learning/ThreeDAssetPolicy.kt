package com.studymaster.ai.learning

import com.studymaster.ai.data.local.ResourceDownloadUrlPolicy
import java.security.MessageDigest

enum class ThreeDAssetFormat { OBJ, GLB, GLTF, STL }
enum class ThreeDAssetRights { PUBLIC_DOMAIN, CC0, CC_BY, OPEN_LICENSE, PERMISSION_GRANTED, UNKNOWN, RESTRICTED }
enum class ThreeDAssetVerification { SOURCE_CHECKED, OFFICIALLY_VERIFIED, NEEDS_VERIFICATION, REJECTED }

data class ThreeDAssetDescriptor(
    val assetId: String,
    val title: String,
    val sourceUrl: String,
    val publisher: String,
    val format: ThreeDAssetFormat,
    val fileSizeBytes: Long,
    val sha256: String?,
    val rights: ThreeDAssetRights,
    val verification: ThreeDAssetVerification,
    val attribution: String? = null,
    val localAssetPath: String? = null
) {
    fun isWellFormed(): Boolean {
        val validRemote = sourceUrl.isNotBlank() && sourceUrl.length <= 2_048 &&
            ThreeDAssetPolicy.isValidHttpsUrl(sourceUrl)
        val validLocal = localAssetPath?.let { path ->
            path.length <= 240 && !path.startsWith("/") && !path.contains('\\') &&
                path.split('/').all { it.isNotBlank() && it != "." && it != ".." } &&
                path.matches(Regex("[A-Za-z0-9_./-]+"))
        } == true
        return assetId.matches(Regex("[A-Za-z0-9_-]{3,100}")) &&
            title.isNotBlank() && title.length <= 200 &&
            publisher.isNotBlank() && publisher.length <= 200 &&
            (validRemote || validLocal) &&
            fileSizeBytes in 1..ThreeDAssetPolicy.MAX_ASSET_BYTES &&
            sha256?.matches(Regex("[A-Fa-f0-9]{64}")) == true &&
            (attribution == null || attribution.length <= 2_000)
    }
}

object ThreeDAssetPolicy {
    const val MAX_ASSET_BYTES = 50L * 1024L * 1024L

    fun canDownload(asset: ThreeDAssetDescriptor): Boolean =
        asset.isWellFormed() &&
            asset.rights in setOf(
                ThreeDAssetRights.PUBLIC_DOMAIN,
                ThreeDAssetRights.CC0,
                ThreeDAssetRights.CC_BY,
                ThreeDAssetRights.OPEN_LICENSE,
                ThreeDAssetRights.PERMISSION_GRANTED
            ) &&
            asset.verification in setOf(
                ThreeDAssetVerification.SOURCE_CHECKED,
                ThreeDAssetVerification.OFFICIALLY_VERIFIED
            )

    /** OBJ, STL and bounded GLB geometry can be previewed locally; JSON glTF remains disabled. */
    fun canPreviewLocally(asset: ThreeDAssetDescriptor): Boolean =
        canDownload(asset) && asset.format in setOf(ThreeDAssetFormat.OBJ, ThreeDAssetFormat.STL, ThreeDAssetFormat.GLB)

    fun sha256Hex(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { byte ->
            (byte.toInt() and 0xff).toString(16).padStart(2, '0')
        }

    /** Reuse the download URL policy so 3D assets cannot target local/private hosts. */
    fun isValidHttpsUrl(value: String): Boolean =
        ResourceDownloadUrlPolicy.isAllowed(value)
}
