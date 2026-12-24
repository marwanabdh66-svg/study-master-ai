package com.studymaster.ai.data.catalog

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreeDContentModelsTest {
    private fun asset(
        url: String = "https://example.org/model.glb",
        verification: ContentVerification = ContentVerification.SOURCE_CHECKED,
        rights: ContentUsageRights = ContentUsageRights.OPEN_LICENSE
    ) = ThreeDLearningAsset(
        id = "model-test", institutionId = "ye-univ-sanaa", title = "مجسم تعليمي",
        format = ThreeDFormat.GLB, sourceUrl = url,
        fileSizeBytes = 2048, checksumSha256 = null,
        usageRights = rights, verification = verification
    )

    @Test
    fun restrictedThreeDAssetCannotBeDownloaded() {
        assertFalse(asset(rights = ContentUsageRights.RESTRICTED).canBeDownloaded())
    }

    @Test
    fun licensedThreeDAssetCanBeDownloadedFromPublicHttps() {
        assertTrue(asset().canBeDownloaded())
        assertTrue(asset(verification = ContentVerification.OFFICIALLY_VERIFIED).canBeDownloaded())
    }

    @Test
    fun threeDAssetRejectsMalformedHttpsCredentialsAndNonstandardPorts() {
        assertFalse(asset("https:///missing-host").canBeDownloaded())
        assertFalse(asset("https://user:pass@example.org/model.glb").canBeDownloaded())
        assertFalse(asset("https://example.org:9443/model.glb").canBeDownloaded())
        assertFalse(asset("https://example.org/model.glb#fragment").canBeDownloaded())
    }

    @Test
    fun threeDAssetRejectsLocalAndPrivateDownloadTargets() {
        assertFalse(asset("https://localhost/model.glb").canBeDownloaded())
        assertFalse(asset("https://192.168.1.1/model.glb").canBeDownloaded())
        assertFalse(asset("https://10.0.0.1/model.glb").canBeDownloaded())
        assertFalse(asset("https://router.local/model.glb").canBeDownloaded())
        assertFalse(asset("https://models.internal/model.glb").canBeDownloaded())
        assertFalse(asset("http://example.org/model.glb").canBeDownloaded())
    }

    @Test
    fun threeDAssetRequiresVerifiedSource() {
        assertFalse(asset(verification = ContentVerification.UNVERIFIED).canBeDownloaded())
        assertFalse(asset(verification = ContentVerification.OUTDATED).canBeDownloaded())
        assertFalse(asset(verification = ContentVerification.REJECTED).canBeDownloaded())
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
