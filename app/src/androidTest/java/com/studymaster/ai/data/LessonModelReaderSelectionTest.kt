package com.studymaster.ai.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.studymaster.ai.data.local.LessonModelAssetEntity
import com.studymaster.ai.reader.LessonModelReaderBridge
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LessonModelReaderSelectionTest {
    @Test
    fun pdfReaderSelectsOnlyTheExactZeroBasedPage() {
        val assets = listOf(asset("page-seven", page = 7), asset("page-eight", page = 8))
        val selected = LessonModelReaderBridge.matchingAssets(assets, null, 7)
        assertEquals(listOf("page-seven"), selected.map { it.lessonId })
    }

    @Test
    fun epubReaderSelectsOnlyTheExactLocator() {
        val assets = listOf(
            asset("epub-a", locator = "Text/chapter4.xhtml#section-a"),
            asset("epub-b", locator = "Text/chapter4.xhtml#section-b")
        )
        val selected = LessonModelReaderBridge.matchingAssets(
            assets, "Text/chapter4.xhtml#section-b", null
        )
        assertEquals(listOf("epub-b"), selected.map { it.lessonId })
    }

    private fun asset(id: String, page: Int? = null, locator: String? = null) =
        LessonModelAssetEntity(
            assetId = id,
            profileId = "profile",
            bookId = "book",
            lessonId = id,
            lessonTitle = id,
            pageIndex = page,
            locatorHref = locator,
            sourceUrl = "https://assets.example.test/$id.glb",
            expectedSizeBytes = 128,
            expectedSha256 = "a".repeat(64),
            mimeType = "model/gltf-binary",
            rightsStatus = "redistribution_allowed",
            rightsEvidenceUrl = "https://assets.example.test/license",
            attributionText = "Test source, CC BY 4.0",
            localRelativePath = null,
            downloadState = "pending",
            verifiedAt = null,
            updatedAt = 1L
        )
}
