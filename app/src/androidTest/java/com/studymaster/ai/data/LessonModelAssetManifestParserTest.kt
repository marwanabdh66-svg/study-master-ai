package com.studymaster.ai.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.studymaster.ai.data.catalog.LessonModelAssetManifestImporter
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LessonModelAssetManifestParserTest {
    @Test
    fun parsesAWellFormedPdfAssetWithoutInventingDefaults() {
        val assets = LessonModelAssetManifestImporter.parseAssets("locked-profile", validManifest())
        assertEquals(1, assets.size)
        assertEquals("existing-book", assets.single().bookId)
        assertEquals(12, assets.single().pageIndex)
        assertEquals(null, assets.single().locatorHref)
        assertEquals("redistribution_allowed", assets.single().rightsStatus)
        assertEquals("b".repeat(64), assets.single().expectedSha256)
    }

    @Test
    fun scopesTheSameManifestAssetToDifferentStudentProfiles() {
        val first = LessonModelAssetManifestImporter.parseAssets("student-one", validManifest()).single()
        val second = LessonModelAssetManifestImporter.parseAssets("student-two", validManifest()).single()
        org.junit.Assert.assertNotEquals(first.assetId, second.assetId)
        assertEquals(first.bookId, second.bookId)
    }

    @Test
    fun rejectsAnEmptyManifest() {
        val root = validManifest()
        root.put("assets", org.json.JSONArray())
        assertThrows(IllegalArgumentException::class.java) {
            LessonModelAssetManifestImporter.parseAssets("locked-profile", root)
        }
    }

    @Test
    fun rejectsUnverifiedOrNonRedistributableMetadata() {
        val root = validManifest()
        root.getJSONArray("assets").getJSONObject(0).put("rightsStatus", "personal_use")
        assertThrows(IllegalArgumentException::class.java) {
            LessonModelAssetManifestImporter.parseAssets("locked-profile", root)
        }
    }

    @Test
    fun rejectsMissingCreatorAttribution() {
        val root = validManifest()
        root.getJSONArray("assets").getJSONObject(0).remove("attribution")
        assertThrows(org.json.JSONException::class.java) {
            LessonModelAssetManifestImporter.parseAssets("locked-profile", root)
        }
    }

    @Test
    fun rejectsAnAssetWithoutAnExactReaderLocation() {
        val root = validManifest()
        root.getJSONArray("assets").getJSONObject(0).put("pageIndex", JSONObject.NULL)
        assertThrows(IllegalArgumentException::class.java) {
            LessonModelAssetManifestImporter.parseAssets("locked-profile", root)
        }
    }

    private fun validManifest() = JSONObject().apply {
        put("manifest", JSONObject().put("formatVersion", 1).put("catalogId", "test-fixture"))
        put("assets", org.json.JSONArray().put(JSONObject().apply {
            put("assetId", "fixture-model")
            put("bookId", "existing-book")
            put("lessonId", "verified-lesson")
            put("lessonTitle", "Fixture lesson")
            put("pageIndex", 12)
            put("sourceUrl", "https://assets.example.test/model.glb")
            put("sizeBytes", 128)
            put("sha256", "b".repeat(64))
            put("mimeType", "model/gltf-binary")
            put("rightsStatus", "redistribution_allowed")
            put("rightsEvidenceUrl", "https://assets.example.test/license")
            put("attribution", "Test creator, CC BY 4.0")
        }))
    }
}
