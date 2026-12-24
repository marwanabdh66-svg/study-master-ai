package com.studymaster.ai.data.catalog

enum class ThreeDFormat(val extension: String, val label: String) {
    GLB("glb", "GL Transmission Format Binary"),
    GLTF("gltf", "GL Transmission Format"),
    OBJ("obj", "Wavefront OBJ"),
    STL("stl", "Stereolithography")
}

data class ThreeDLearningAsset(
    val id: String,
    val institutionId: String,
    val title: String,
    val format: ThreeDFormat,
    val sourceUrl: String?,
    val fileSizeBytes: Long?,
    val checksumSha256: String?,
    val usageRights: ContentUsageRights,
    val verification: ContentVerification
) {
    fun isValid(): Boolean =
        id.isNotBlank() && institutionId.isNotBlank() && title.isNotBlank() &&
            (fileSizeBytes == null || fileSizeBytes > 0) &&
            (checksumSha256 == null || checksumSha256.matches(Regex("[a-fA-F0-9]{64}")))

    fun canBeDownloaded(): Boolean {
        val uri = runCatching { java.net.URI(sourceUrl?.trim().orEmpty()) }.getOrNull()
        return isValid() &&
            uri != null && uri.scheme.equals("https", ignoreCase = true) &&
            !uri.host.isNullOrBlank() && uri.userInfo == null &&
            uri.fragment == null && uri.port in listOf(-1, 443) &&
            usageRights in setOf(
                ContentUsageRights.PUBLIC_DOMAIN,
                ContentUsageRights.OPEN_LICENSE,
                ContentUsageRights.PERMISSION_GRANTED
            ) &&
            verification != ContentVerification.REJECTED
    }
}

data class OfflineLearningBundle(
    val id: String,
    val institutionId: String,
    val title: String,
    val resourceIds: List<String>,
    val threeDAssetIds: List<String>,
    val version: String,
    val manifestChecksumSha256: String?
) {
    fun isValid(): Boolean =
        id.isNotBlank() && institutionId.isNotBlank() && title.isNotBlank() &&
            version.isNotBlank() &&
            (resourceIds + threeDAssetIds).isNotEmpty() &&
            (resourceIds + threeDAssetIds).distinct().size == resourceIds.size + threeDAssetIds.size &&
            (manifestChecksumSha256 == null || manifestChecksumSha256.matches(Regex("[a-fA-F0-9]{64}")))
}
