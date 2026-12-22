package com.studymaster.ai.data.catalog

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreeDContentModelsTest {
    @Test
    fun restrictedThreeDAssetCannotBeDownloaded() {
        val asset = ThreeDLearningAsset(
            id = "model-1", institutionId = "ye-univ-sanaa", title = "خلية نباتية",
            format = ThreeDFormat.GLB, sourceUrl = "https://example.org/cell.glb",
            fileSizeBytes = 1024, checksumSha256 = null,
            usageRights = ContentUsageRights.RESTRICTED,
            verification = ContentVerification.SOURCE_CHECKED
        )
        assertFalse(asset.canBeDownloaded())
    }

    @Test
    fun licensedThreeDAssetCanBeDownloadedFromHttps() {
        val asset = ThreeDLearningAsset(
            id = "model-2", institutionId = "ye-univ-sanaa", title = "مجسم تعليمي",
            format = ThreeDFormat.GLB, sourceUrl = "https://example.org/model.glb",
            fileSizeBytes = 2048, checksumSha256 = null,
            usageRights = ContentUsageRights.OPEN_LICENSE,
            verification = ContentVerification.SOURCE_CHECKED
        )
        assertTrue(asset.canBeDownloaded())
    }

    @Test
    fun bundleCannotMixDuplicateResourceIdentifiers() {
        val bundle = OfflineLearningBundle(
            id = "bundle-1", institutionId = "ye-univ-sanaa", title = "حزمة",
            resourceIds = listOf("r1"), threeDAssetIds = listOf("r1"),
            version = "1", manifestChecksumSha256 = null
        )
        assertFalse(bundle.isValid())
    }
}
