package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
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

    private fun manifestV2(
        id: String = "book-02",
        bbox: String = """{"x":0.12,"y":0.24,"width":0.30,"height":0.20}"""
    ) = """
        {
          "schemaVersion": 2,
          "book": {
            "id": "$id",
            "title": "كتاب العلوم",
            "stage": "ثانوي",
            "grade": "الأول الثانوي",
            "specialization": "",
            "version": "1.0.0"
          },
          "source_reference": "https://publisher.example/science",
          "pages": [{
            "page_number": 3,
            "hotspots": [{
              "id": "microscope_01",
              "label_ar": "المجهر الضوئي",
              "description_ar": "أداة تستخدم لتكبير العينات الدقيقة.",
              "domain": "BIOLOGY",
              "bbox": $bbox,
              "default_transform": {
                "rotation": {"x": -20, "y": 32, "z": 0},
                "zoom": 1.2
              }
            }]
          }]
        }
    """.trimIndent()

    @Test
    fun decodesVersionTwoBookMetadataAndOneBasedHotspotCoordinates() {
        val decoded = BookInteractiveManifestDecoder.decode(manifestV2(), "book-02")
        assertNotNull(decoded)
        decoded!!
        assertEquals("كتاب العلوم", decoded.title)
        assertEquals("ثانوي", decoded.academicStage)
        assertEquals("الأول الثانوي", decoded.grade)
        val hotspot = decoded.pageObjects[2].orEmpty().single()
        assertEquals("microscope_01", hotspot.objectId)
        assertEquals("المجهر الضوئي", hotspot.displayName)
        assertEquals("أداة تستخدم لتكبير العينات الدقيقة.", hotspot.descriptionAr)
        assertEquals(0.12f, hotspot.hotspotLeft!!, 0.0001f)
        assertEquals(0.24f, hotspot.hotspotTop!!, 0.0001f)
        assertEquals(0.30f, hotspot.hotspotWidth!!, 0.0001f)
        assertEquals(0.20f, hotspot.hotspotHeight!!, 0.0001f)
        assertEquals(1.2f, hotspot.initialZoom, 0.0001f)
        assertEquals(Math.toRadians(-20.0).toFloat(), hotspot.initialRotationX, 0.0001f)
        assertEquals(Math.toRadians(32.0).toFloat(), hotspot.initialRotationY, 0.0001f)
        assertEquals(0f, hotspot.initialRotationZ, 0.0001f)
        assertTrue(decoded.isValidFor(3))
        assertFalse(decoded.isValidFor(2))
    }

    @Test
    fun decodesOfflineInlineTranslationsWithPageRelativeCoordinates() {
        val source = manifestV2().replace(
            """"hotspots": [{""",
            """"translations": [{
              "source_text": "The cell is small.",
              "translated_text": "الخلية صغيرة.",
              "bbox": {"x": 0.12, "y": 0.52, "width": 0.5, "height": 0.06}
            }],
            "hotspots": [{"""
        )
        val decoded = BookInteractiveManifestDecoder.decode(source, "book-02")
        assertNotNull(decoded)
        val region = decoded!!.pageTranslations[2].orEmpty().single()
        assertEquals("The cell is small.", region.sourceText)
        assertEquals("الخلية صغيرة.", region.translatedText)
        assertEquals(0.12f, region.left, 0.0001f)
        assertTrue(decoded.isValidFor(3))

        val invalid = source.replace(
            """"width": 0.5, "height": 0.06""",
            """"width": 0.95, "height": 0.06"""
        )
        assertNull(BookInteractiveManifestDecoder.decode(invalid, "book-02"))
    }

    @Test
    fun rejectsVersionTwoManifestForDifferentBookAndInvalidBoundingBox() {
        assertNull(BookInteractiveManifestDecoder.decode(manifestV2(), "another-book"))
        val invalid = manifestV2(bbox = """{"x":0.8,"y":0.2,"width":0.4,"height":0.3}""")
        assertNull(BookInteractiveManifestDecoder.decode(invalid, "book-02"))
    }

    @Test
    fun rejectsDuplicatePageNumbersAndDuplicateHotspotIds() {
        val source = manifestV2()
        val duplicatePages = source.replace(
            """"pages": [{""",
            """"pages": [{ "page_number": 3, "hotspots": [] }, {"""
        )
        assertNull(BookInteractiveManifestDecoder.decode(duplicatePages, "book-02"))
        val duplicateHotspots = source.replace(
            """"hotspots": [{""",
            """"hotspots": [{ "id": "microscope_01", "label_ar": "مكرر", "description_ar": "", "domain": "BIOLOGY", "source_reference": "https://publisher.example/science", "bbox": {"x":0.1,"y":0.1,"width":0.2,"height":0.2} }, {"""
        )
        assertNull(BookInteractiveManifestDecoder.decode(duplicateHotspots, "book-02"))
    }

    @Test
    fun decodesV2VerifiedGlbAssetForTheSameHotspotPage() {
        val source = manifestV2().replace(
            """"domain": "BIOLOGY",""",
            """"domain": "BIOLOGY",
              "model": {
                "asset_id": "microscope_glb_01",
                "title": "مجسم المجهر",
                "model_url": "https://models.example.edu/microscope.glb",
                "local_asset": "models/microscope.glb",
                "publisher": "ناشر تعليمي",
                "format": "GLB",
                "file_size_bytes": 128,
                "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                "rights": "CC_BY",
                "verification": "SOURCE_CHECKED"
              },"""
        )
        val decoded = BookInteractiveManifestDecoder.decode(source, "book-02")
        assertNotNull(decoded)
        decoded!!
        assertEquals("microscope_glb_01", decoded.pageObjects[2].orEmpty().single().modelId)
        assertEquals(1, decoded.pageAssets[2].orEmpty().size)
        assertTrue(decoded.isValidFor(3))
    }

    @Test
    fun declaredEmptyManifestPagesMustStillFitThePdf() {
        val source = manifestV2().replace(
            """"page_number": 3,""",
            """"page_number": 3,"""
        ).replace(
            """"pages": [{""",
            """"pages": [{"page_number": 4, "hotspots": []}, {"""
        )
        val decoded = BookInteractiveManifestDecoder.decode(source, "book-02")
        assertNotNull(decoded)
        assertFalse(decoded!!.isValidFor(3))
    }

    @Test
    fun acceptsSafeLocalPackageAssetWithoutRemoteUrl() {
        val source = manifestV2().replace(
            """"domain": "BIOLOGY",""",
            """"domain": "BIOLOGY",
              "model": {
                "asset_id": "microscope_local_01",
                "local_asset": "models/microscope.glb",
                "publisher": "ناشر تعليمي",
                "format": "GLB",
                "file_size_bytes": 128,
                "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                "rights": "CC_BY",
                "verification": "SOURCE_CHECKED"
              },"""
        )
        val decoded = BookInteractiveManifestDecoder.decode(source, "book-02")
        assertNotNull(decoded)
        assertEquals("models/microscope.glb", decoded!!.pageAssets[2].orEmpty().single().localAssetPath)
        assertTrue(decoded.isValidFor(3))
    }

    @Test
    fun rejectsTraversalInLocalPackageAssetPath() {
        val source = manifestV2().replace(
            """"domain": "BIOLOGY",""",
            """"domain": "BIOLOGY",
              "model": {
                "asset_id": "microscope_local_01",
                "local_asset": "../outside.glb",
                "publisher": "ناشر تعليمي",
                "format": "GLB",
                "file_size_bytes": 128,
                "sha256": "aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa",
                "rights": "CC_BY",
                "verification": "SOURCE_CHECKED"
              },"""
        )
        assertNull(BookInteractiveManifestDecoder.decode(source, "book-02"))
    }

}
