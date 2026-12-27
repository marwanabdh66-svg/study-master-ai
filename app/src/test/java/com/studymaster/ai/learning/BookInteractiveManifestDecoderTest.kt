package com.studymaster.ai.learning

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookInteractiveManifestDecoderTest {
    private fun manifest(
        bookId: String = "book-01",
        extra: String = ""
    ) = """
        {
          "schemaVersion": 1,
          "bookId": "$bookId",
          "learningObjects": [{
            "pageIndex": 0,
            "objectId": "object-01",
            "pageId": "page-1",
            "domain": "PHYSICS",
            "displayName": "الدائرة الكهربائية",
            "sourceReference": "https://publisher.example/book/page-1"
          }],
          "labBindings": [],
          "threeDAssets": []
          $extra
        }
    """.trimIndent()

    @Test
    fun decodesValidPageLinkedLearningObject() {
        val decoded = BookInteractiveManifestDecoder.decode(manifest(), "book-01")
        assertNotNull(decoded)
        assertTrue(decoded!!.pageObjects[0].orEmpty().single().objectId == "object-01")
        assertTrue(decoded.isValidFor(12))
    }

    @Test
    fun rejectsManifestForDifferentBook() {
        assertNull(BookInteractiveManifestDecoder.decode(manifest(), "book-02"))
    }

    @Test
    fun rejectsUnsupportedSchemaAndMalformedJson() {
        assertNull(BookInteractiveManifestDecoder.decode(manifest().replace("\"schemaVersion\": 1", "\"schemaVersion\": 2"), "book-01"))
        assertNull(BookInteractiveManifestDecoder.decode("{broken", "book-01"))
    }

    @Test
    fun rejectsLearningObjectWithNonHttpsSource() {
        val invalid = manifest().replace("https://publisher.example", "http://publisher.example")
        assertNull(BookInteractiveManifestDecoder.decode(invalid, "book-01"))
    }

    @Test
    fun rejectsManifestPageReferencesOutsidePdfRange() {
        val decoded = BookInteractiveManifestDecoder.decode(manifest(), "book-01")
        assertNotNull(decoded)
        assertFalse(decoded!!.isValidFor(0))
    }
    @Test
    fun modelReferenceMustResolveToAnAssetOnTheSamePdfPage() {
        val withModel = manifest().replace(
            "\"sourceReference\": \"https://publisher.example/book/page-1\"",
            "\"sourceReference\": \"https://publisher.example/book/page-1\", \"modelId\": \"model-001\""
        )
        val withoutAsset = BookInteractiveManifestDecoder.decode(withModel, "book-01")
        assertNotNull(withoutAsset)
        assertFalse(withoutAsset!!.isValidFor(12))

        val asset = """
            {"pageIndex":0,"assetId":"model-001","title":"نموذج موثق",
             "sourceUrl":"https://models.example.edu/model-001.glb",
             "publisher":"ناشر تعليمي","format":"GLB","fileSizeBytes":128,
             "sha256":"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa","rights":"CC_BY",
             "verification":"SOURCE_CHECKED"}
        """.trimIndent()
        val withSamePageAsset = withModel.replace(
            "\"threeDAssets\": []",
            "\"threeDAssets\": [$asset]"
        )
        val valid = BookInteractiveManifestDecoder.decode(withSamePageAsset, "book-01")
        assertNotNull(valid)
        assertTrue(valid!!.isValidFor(12))

        val crossPageAsset = withSamePageAsset.replace(
            "\"pageIndex\":0,\"assetId\"",
            "\"pageIndex\":1,\"assetId\""
        )
        val crossPage = BookInteractiveManifestDecoder.decode(crossPageAsset, "book-01")
        assertNotNull(crossPage)
        assertFalse(crossPage!!.isValidFor(12))
    }

    @Test
    fun verifiedDecoderRequiresTrustedMatchingDigest() {
        val source = manifest()
        val digest = ThreeDAssetPolicy.sha256Hex(source.toByteArray(Charsets.UTF_8))
        assertNotNull(
            VerifiedBookInteractiveManifestDecoder.decode(source, "book-01", digest)
        )
        assertNull(
            VerifiedBookInteractiveManifestDecoder.decode(source, "book-01", "0".repeat(64))
        )
        assertNull(
            VerifiedBookInteractiveManifestDecoder.decode(source, "book-01", "not-a-digest")
        )
    }

}
