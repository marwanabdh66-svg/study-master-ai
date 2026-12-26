package com.studymaster.ai.learning

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlbMeshImporterTest {
    private fun fixture(
        minVersion: String? = null,
        normalizedPosition: Boolean = false,
        normalizedIndices: Boolean = false,
        stridedIndices: Boolean = false,
        vertexCount: Int = 4
    ): ByteArray {
        require(vertexCount in 3..4)
        val positionBytes = vertexCount * 12
        val indexOffset = positionBytes
        val binLength = (positionBytes + 6 + 3) and -4
        val binary = ByteBuffer.allocate(binLength).order(ByteOrder.LITTLE_ENDIAN)
        listOf(
            0f, 0f, 0f, 1f, 0f, 0f,
            1f, 1f, 0f, 0f, 1f, 0f
        ).take(vertexCount * 3).forEach(binary::putFloat)
        binary.putShort(0).putShort(1).putShort(2)
        val assetJson = if (minVersion == null) """{"version":"2.0"}"""
            else """{"version":"2.0","minVersion":"$minVersion"}"""
        val positionAccessor = if (normalizedPosition) {
            """{"bufferView":0,"componentType":5126,"count":4,"type":"VEC3","normalized":true}"""
        } else {
            """{"bufferView":0,"componentType":5126,"count":4,"type":"VEC3"}"""
        }
        val indexAccessor = if (normalizedIndices) {
            """{"bufferView":1,"componentType":5123,"count":3,"type":"SCALAR","normalized":true}"""
        } else {
            """{"bufferView":1,"componentType":5123,"count":3,"type":"SCALAR"}"""
        }
        val positions = if (vertexCount == 3) positionAccessor.replace("\"count\":4", "\"count\":3") else positionAccessor
        val indexView = if (stridedIndices) {
            """{"buffer":0,"byteOffset":$indexOffset,"byteLength":6,"byteStride":2}"""
        } else {
            """{"buffer":0,"byteOffset":$indexOffset,"byteLength":6}"""
        }
        val json = """{"asset":$assetJson,"buffers":[{"byteLength":$binLength}],"bufferViews":[{"buffer":0,"byteOffset":0,"byteLength":$positionBytes},$indexView],"accessors":[$positions,$indexAccessor],"meshes":[{"primitives":[{"attributes":{"POSITION":0},"indices":1}]}]}"""
        val jsonBytesRaw = json.toByteArray(Charsets.UTF_8)
        val jsonLength = (jsonBytesRaw.size + 3) and -4
        val total = 12 + 8 + jsonLength + 8 + binLength
        val output = ByteBuffer.allocate(total).order(ByteOrder.LITTLE_ENDIAN)
        output.putInt(0x46546C67).putInt(2).putInt(total)
        output.putInt(jsonLength).putInt(0x4E4F534A).put(jsonBytesRaw)
        repeat(jsonLength - jsonBytesRaw.size) { output.put(0x20) }
        output.putInt(binLength).putInt(0x004E4942).put(binary.array())
        return output.array()
    }

    @Test
    fun importsMinimalThreeVertexGlbTriangle() {
        val mesh = GlbMeshImporter.parse(fixture(vertexCount = 3))
        assertNotNull(mesh)
        assertEquals(3, mesh!!.vertices.size)
        assertEquals(1, mesh.triangles.size)
        assertEquals(3, mesh.edges.size)
    }

    @Test
    fun importsVerifiedGlbTriangleGeometry() {
        val mesh = GlbMeshImporter.parse(fixture())
        assertNotNull(mesh)
        assertTrue(mesh!!.isValid())
        assertEquals(4, mesh.vertices.size)
        assertEquals(1, mesh.triangles.size)
        assertEquals(3, mesh.edges.size)
    }

    private fun replaceAscii(source: ByteArray, before: String, after: String): ByteArray {
        require(before.length == after.length)
        val copy = source.copyOf()
        val text = copy.toString(Charsets.ISO_8859_1)
        val index = text.indexOf(before)
        require(index >= 0)
        after.toByteArray(Charsets.ISO_8859_1).copyInto(copy, index)
        return copy
    }

    @Test
    fun rejectsUnsupportedAssetVersionAndMisalignedPositionView() {
        val unsupportedVersion = replaceAscii(fixture(), "\"version\":\"2.0\"", "\"version\":\"1.0\"")
        assertNull(GlbMeshImporter.parse(unsupportedVersion))
        assertNull(GlbMeshImporter.parse(fixture(minVersion = "2.1")))
        assertNull(GlbMeshImporter.parse(fixture(normalizedPosition = true)))
        assertNull(GlbMeshImporter.parse(fixture(normalizedIndices = true)))

        val misalignedView = replaceAscii(
            fixture(),
            "\"byteOffset\":0,\"byteLength\":48",
            "\"byteOffset\":1,\"byteLength\":47"
        )
        assertNull(GlbMeshImporter.parse(misalignedView))

        val misalignedIndices = replaceAscii(
            fixture(),
            "\"byteOffset\":48,\"byteLength\":6",
            "\"byteOffset\":49,\"byteLength\":5"
        )
        assertNull(GlbMeshImporter.parse(misalignedIndices))

        // glTF byteStride is reserved for vertex attributes; index views must be tightly packed.
        assertNull(GlbMeshImporter.parse(fixture(stridedIndices = true)))
    }

    @Test
    fun rejectsInvalidHeaderAndTruncatedChunks() {
        val bytes = fixture()
        assertNull(GlbMeshImporter.parse(bytes.copyOf(20)))
        val invalid = bytes.copyOf()
        invalid[0] = 0
        assertNull(GlbMeshImporter.parse(invalid))

        val misalignedChunk = bytes.copyOf()
        val jsonChunkLength = ByteBuffer.wrap(misalignedChunk).order(ByteOrder.LITTLE_ENDIAN).getInt(12)
        ByteBuffer.wrap(misalignedChunk).order(ByteOrder.LITTLE_ENDIAN).putInt(12, jsonChunkLength - 1)
        assertNull(GlbMeshImporter.parse(misalignedChunk))

        val wrongChunkOrder = bytes.copyOf()
        ByteBuffer.wrap(wrongChunkOrder).order(ByteOrder.LITTLE_ENDIAN).putInt(16, 0x004E4942)
        assertNull(GlbMeshImporter.parse(wrongChunkOrder))
    }
}
