package com.studymaster.ai.data

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.studymaster.ai.data.local.LessonModelAssetEntity
import com.studymaster.ai.data.local.StudyDatabase
import com.studymaster.ai.data.repository.LessonModelAssetRepository
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.ByteArrayInputStream
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

@RunWith(AndroidJUnit4::class)
class LessonModelAssetOfflineIntegrityTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val database = Room.inMemoryDatabaseBuilder(context, StudyDatabase::class.java)
        .allowMainThreadQueries()
        .build()

    @After
    fun closeDatabase() {
        database.close()
        File(context.filesDir, "models/offline-test-profile").deleteRecursively()
    }

    @Test
    fun downloadsRealGlbContainerChecksHashAndResolvesItOffline() = runBlocking {
        val bytes = minimalTriangleGlb()
        val hash = sha256(bytes)
        var connectionCount = 0
        val repository = LessonModelAssetRepository(context, database) { url ->
            connectionCount++
            FixtureConnection(url, bytes)
        }
        val asset = fixtureAsset(bytes.size.toLong(), hash)
        database.lessonModelAssetDao().upsert(asset)

        val relative = repository.download(asset.profileId, asset.bookId, asset.assetId)
        val refreshed = database.lessonModelAssetDao()
            .getAsset(asset.assetId, asset.profileId, asset.bookId)
        assertNotNull(refreshed)
        assertEquals("verified", refreshed!!.downloadState)
        assertEquals(relative, refreshed.localRelativePath)
        assertTrue(File(context.filesDir, relative).isFile)
        assertEquals(1, connectionCount)

        // Resolving a previously verified asset is a local-only operation.
        assertNotNull(repository.resolveVerifiedPath(refreshed))
        assertEquals("Offline lookup must not open another connection", 1, connectionCount)

        File(context.filesDir, relative).appendBytes(byteArrayOf(0x01))
        assertNull("Tampered local bytes must fail SHA-256 verification",
            repository.resolveVerifiedPath(refreshed))
    }

    private fun fixtureAsset(size: Long, hash: String) = LessonModelAssetEntity(
        assetId = "offline-test-asset",
        profileId = "offline-test-profile",
        bookId = "offline-test-book",
        lessonId = "offline-test-lesson",
        lessonTitle = "Offline integrity fixture",
        pageIndex = 0,
        locatorHref = null,
        sourceUrl = "https://assets.example.test/fixture.glb",
        expectedSizeBytes = size,
        expectedSha256 = hash,
        mimeType = "model/gltf-binary",
        rightsStatus = "redistribution_allowed",
        rightsEvidenceUrl = "https://assets.example.test/license",
        attributionText = "Test fixture authored for STUDY MASTER AI",
        localRelativePath = null,
        downloadState = "pending",
        verifiedAt = null,
        updatedAt = 1L
    )

    private class FixtureConnection(url: URL, private val body: ByteArray) : HttpURLConnection(url) {
        override fun connect() { connected = true }
        override fun disconnect() { connected = false }
        override fun usingProxy() = false
        override fun getResponseCode() = HTTP_OK
        override fun getContentType() = "model/gltf-binary"
        override fun getContentLengthLong() = body.size.toLong()
        override fun getInputStream() = ByteArrayInputStream(body)
    }

    private fun minimalTriangleGlb(): ByteArray {
        val json = """{"asset":{"version":"2.0","generator":"STUDY MASTER AI integrity test"},"scene":0,"scenes":[{"nodes":[0]}],"nodes":[{"mesh":0}],"meshes":[{"primitives":[{"attributes":{"POSITION":0},"indices":1}]}],"buffers":[{"byteLength":42}],"bufferViews":[{"buffer":0,"byteOffset":0,"byteLength":36},{"buffer":0,"byteOffset":36,"byteLength":6}],"accessors":[{"bufferView":0,"componentType":5126,"count":3,"type":"VEC3","min":[-0.5,-0.5,0],"max":[0.5,0.5,0]},{"bufferView":1,"componentType":5123,"count":3,"type":"SCALAR"}]}"""
        val jsonBytes = json.toByteArray(Charsets.UTF_8)
        val jsonPaddedSize = (jsonBytes.size + 3) and -4
        val jsonChunk = ByteArray(jsonPaddedSize) { 0x20 }
        jsonBytes.copyInto(jsonChunk)
        val binaryChunk = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            putFloat(-0.5f); putFloat(-0.5f); putFloat(0f)
            putFloat(0.5f); putFloat(-0.5f); putFloat(0f)
            putFloat(0f); putFloat(0.5f); putFloat(0f)
            putShort(0); putShort(1); putShort(2)
            putShort(0) // GLB BIN chunk padding; buffer.byteLength remains 42.
        }.array()
        val total = 12 + 8 + jsonChunk.size + 8 + binaryChunk.size
        return ByteBuffer.allocate(total).order(ByteOrder.LITTLE_ENDIAN).apply {
            put(byteArrayOf(0x67, 0x6c, 0x54, 0x46))
            putInt(2)
            putInt(total)
            putInt(jsonChunk.size)
            putInt(0x4E4F534A)
            put(jsonChunk)
            putInt(binaryChunk.size)
            putInt(0x004E4942)
            put(binaryChunk)
        }.array()
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) }
}
