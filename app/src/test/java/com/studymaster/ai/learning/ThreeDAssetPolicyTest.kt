package com.studymaster.ai.learning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreeDAssetPolicyTest {
    private fun asset(
        rights: ThreeDAssetRights = ThreeDAssetRights.CC_BY,
        verification: ThreeDAssetVerification = ThreeDAssetVerification.SOURCE_CHECKED,
        format: ThreeDAssetFormat = ThreeDAssetFormat.OBJ
    ) = ThreeDAssetDescriptor(
        assetId = "model-001",
        title = "Educational model",
        sourceUrl = "https://models.example.edu/asset.${format.name.lowercase()}",
        publisher = "Educational publisher",
        format = format,
        fileSizeBytes = 1024,
        sha256 = "a".repeat(64),
        rights = rights,
        verification = verification,
        attribution = "Author and source"
    )

    @Test
    fun requiresExplicitRightsAndVerifiedSource() {
        assertTrue(ThreeDAssetPolicy.canDownload(asset()))
        assertFalse(ThreeDAssetPolicy.canDownload(asset(rights = ThreeDAssetRights.UNKNOWN)))
        assertFalse(ThreeDAssetPolicy.canDownload(asset(rights = ThreeDAssetRights.RESTRICTED)))
        assertFalse(ThreeDAssetPolicy.canDownload(asset(verification = ThreeDAssetVerification.NEEDS_VERIFICATION)))
        assertFalse(ThreeDAssetPolicy.canDownload(asset(verification = ThreeDAssetVerification.REJECTED)))
    }

    @Test
    fun requiresAttributionForCreativeCommonsAttributionAssets() {
        assertTrue(ThreeDAssetPolicy.canDownload(asset(rights = ThreeDAssetRights.CC_BY)))
        assertFalse(ThreeDAssetPolicy.canDownload(asset(rights = ThreeDAssetRights.CC_BY).copy(attribution = null)))
        assertFalse(ThreeDAssetPolicy.canDownload(asset(rights = ThreeDAssetRights.CC_BY).copy(attribution = "")))
        assertFalse(ThreeDAssetPolicy.canDownload(asset(rights = ThreeDAssetRights.CC_BY).copy(attribution = "   ")))
        assertTrue(ThreeDAssetPolicy.canDownload(asset(rights = ThreeDAssetRights.CC0).copy(attribution = null)))
        assertFalse(ThreeDAssetPolicy.canDownload(asset(rights = ThreeDAssetRights.CC0).copy(attribution = "   ")))
    }

    @Test
    fun objStlAndBinaryGlbCanBePreviewedButJsonGltfCannotYet() {
        assertTrue(ThreeDAssetPolicy.canPreviewLocally(asset()))
        assertTrue(ThreeDAssetPolicy.canPreviewLocally(asset(format = ThreeDAssetFormat.STL)))
        assertTrue(ThreeDAssetPolicy.canPreviewLocally(asset(format = ThreeDAssetFormat.GLB)))
        assertFalse(ThreeDAssetPolicy.canPreviewLocally(asset(format = ThreeDAssetFormat.GLTF)))
        assertTrue(ThreeDAssetPolicy.canDownload(asset(format = ThreeDAssetFormat.GLB)))
    }

    @Test
    fun calculatesStandardSha256Digest() {
        assertTrue(
            ThreeDAssetPolicy.sha256Hex("abc".toByteArray()) ==
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
        )
    }

    @Test
    fun rejectsUnsafeUrlsOversizedFilesAndMalformedDigests() {
        assertFalse(ThreeDAssetPolicy.canDownload(asset().copy(sourceUrl = "http://models.example.edu/a.obj")))
        assertFalse(ThreeDAssetPolicy.canDownload(asset().copy(sourceUrl = "https://user:pass@models.example.edu/a.obj")))
        assertFalse(ThreeDAssetPolicy.canDownload(asset().copy(fileSizeBytes = ThreeDAssetPolicy.MAX_ASSET_BYTES + 1)))
        assertFalse(ThreeDAssetPolicy.canDownload(asset().copy(sha256 = "not-a-digest")))
    }

    @Test
    fun rejectsLocalPrivateAndCredentialBearingHttpsTargets() {
        val valid = asset()
        assertTrue(ThreeDAssetPolicy.canDownload(valid.copy(sourceUrl = "https://models.example.edu/model.obj")))
        listOf(
            "https://localhost/model.obj",
            "https://192.168.1.1/model.obj",
            "https://router.local/model.obj",
            "https://10.0.0.1/model.obj",
            "https://user:pass@models.example.edu/model.obj",
            "http://models.example.edu/model.obj",
            "https://models.example.edu:8443/model.obj",
            "https://models.example.edu/model.obj#fragment"
        ).forEach { url ->
            assertFalse("Must reject unsafe URL: $url", ThreeDAssetPolicy.canDownload(valid.copy(sourceUrl = url)))
        }
    }

    @Test
    fun keepsAssetSizeAndDigestRequirementsEnforced() {
        val valid = asset()
        assertTrue(ThreeDAssetPolicy.canDownload(valid.copy(fileSizeBytes = ThreeDAssetPolicy.MAX_ASSET_BYTES)))
        assertFalse(ThreeDAssetPolicy.canDownload(valid.copy(fileSizeBytes = ThreeDAssetPolicy.MAX_ASSET_BYTES + 1)))
        assertFalse(ThreeDAssetPolicy.canDownload(valid.copy(fileSizeBytes = 0)))
        assertFalse(ThreeDAssetPolicy.canDownload(valid.copy(sha256 = null)))
        assertFalse(ThreeDAssetPolicy.canDownload(valid.copy(sha256 = "z".repeat(64))))
    }
}
