package com.studymaster.ai.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.studymaster.ai.data.local.LessonModelAssetEntity
import com.studymaster.ai.data.local.StudyDatabase
import com.studymaster.ai.data.repository.LessonModelAssetRepository
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

@RunWith(AndroidJUnit4::class)
class LessonModelAssetOfflineIntegrityTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val database = Room.inMemoryDatabaseBuilder(context, StudyDatabase::class.java)
        .allowMainThreadQueries()
        .build()
    private val repository = LessonModelAssetRepository(context, database)

    @After
    fun closeDatabase() {
        database.close()
        File(context.filesDir, "models/offline-test-profile").deleteRecursively()
    }

    @Test
    fun verifiedGlbCanBeResolvedLocallyWithoutNetworkAndRejectsTampering() {
        val bytes = ByteBuffer.allocate(12).order(ByteOrder.LITTLE_ENDIAN)
            .put(byteArrayOf(0x67, 0x6c, 0x54, 0x46))
            .putInt(2)
            .putInt(12)
            .array()
        val relative = "models/offline-test-profile/offline-test-book/offline-test-asset.glb"
        val file = File(context.filesDir, relative)
        file.parentFile?.mkdirs()
        file.writeBytes(bytes)
        val hash = MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
        val asset = LessonModelAssetEntity(
            assetId = "offline-test-asset",
            profileId = "offline-test-profile",
            bookId = "offline-test-book",
            lessonId = "offline-test-lesson",
            lessonTitle = "Offline integrity fixture",
            pageIndex = 0,
            locatorHref = null,
            sourceUrl = "https://assets.example.test/fixture.glb",
            expectedSizeBytes = bytes.size.toLong(),
            expectedSha256 = hash,
            mimeType = "model/gltf-binary",
            rightsStatus = "redistribution_allowed",
            rightsEvidenceUrl = "https://assets.example.test/license",
            localRelativePath = relative,
            downloadState = "verified",
            verifiedAt = 1L,
            updatedAt = 1L
        )

        assertNotNull("A previously verified local GLB must resolve offline",
            repository.resolveVerifiedPath(asset))

        file.appendBytes(byteArrayOf(0x01))
        assertNull("A changed local file must not be presented as verified",
            repository.resolveVerifiedPath(asset))
    }
}
