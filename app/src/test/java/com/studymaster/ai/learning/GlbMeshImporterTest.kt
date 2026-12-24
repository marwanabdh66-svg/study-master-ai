package com.studymaster.ai.learning

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GlbMeshImporterTest {
    private fun fixture(): ByteArray {
        val binary = ByteBuffer.allocate(60).order(ByteOrder.LITTLE_ENDIAN)
        listOf(
            0f, 0f, 0f, 1f, 0f, 0f,
            1f, 1f, 0f, 0f, 1f, 0f
        ).forEach(binary::putFloat)
        binary.putShort(0).putShort(1).putShort(2)
        val json = """{"asset":{"version":"2.0"},"buffers":[{"byteLength":60}],"bufferViews":[{"buffer":0,"byteOffset":0,"byteLength":48},{"buffer":0,"byteOffset":48,"byteLength":6}],"accessors":[{"bufferView":0,"componentType":5126,"count":4,"type":"VEC3"},{"bufferView":1,"componentType":5123,"count":3,"type":"SCALAR"}],"meshes":[{"primitives":[{"attributes":{"POSITION":0},"indices":1}]}]}"""
        val jsonBytesRaw = json.toByteArray(Charsets.UTF_8)
        val jsonLength = (jsonBytesRaw.size + 3) and -4
        val binLength = 60
        val total = 12 + 8 + jsonLength + 8 + binLength
        val output = ByteBuffer.allocate(total).order(ByteOrder.LITTLE_ENDIAN)
        output.putInt(0x46546C67).putInt(2).putInt(total)
        output.putInt(jsonLength).putInt(0x4E4F534A).put(jsonBytesRaw)
        repeat(jsonLength - jsonBytesRaw.size) { output.put(0x20) }
        output.putInt(binLength).putInt(0x004E4942).put(binary.array())
        return output.array()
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

    @Test
    fun rejectsInvalidHeaderAndTruncatedChunks() {
        val bytes = fixture()
        assertNull(GlbMeshImporter.parse(bytes.copyOf(20)))
        val invalid = bytes.copyOf()
        invalid[0] = 0
        assertNull(GlbMeshImporter.parse(invalid))
    }
}
