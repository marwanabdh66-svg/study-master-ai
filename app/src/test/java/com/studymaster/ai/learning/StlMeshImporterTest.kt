package com.studymaster.ai.learning

import java.nio.ByteBuffer
import java.nio.ByteOrder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StlMeshImporterTest {
    @Test
    fun importsAsciiTetrahedron() {
        val source = """
            solid tetra
            facet normal 0 0 1
              outer loop
                vertex 0 0 0
                vertex 1 0 0
                vertex 0 1 0
              endloop
            endfacet
            facet normal 0 0 1
              outer loop
                vertex 0 0 0
                vertex 0 1 0
                vertex 0 0 1
              endloop
            endfacet
            facet normal 0 1 0
              outer loop
                vertex 0 0 0
                vertex 0 0 1
                vertex 1 0 0
              endloop
            endfacet
            facet normal 1 0 0
              outer loop
                vertex 1 0 0
                vertex 0 0 1
                vertex 0 1 0
              endloop
            endfacet
            endsolid tetra
        """.trimIndent().toByteArray(Charsets.US_ASCII)

        val mesh = StlMeshImporter.parse(source)
        assertNotNull(mesh)
        assertTrue(mesh!!.isValid())
        assertEquals(12, mesh.vertices.size)
        assertEquals(12, mesh.edges.size)
        assertEquals(4, mesh.triangles.size)
    }

    @Test
    fun importsBinaryTetrahedron() {
        val triangles = listOf(
            floatArrayOf(0f,0f,0f, 1f,0f,0f, 0f,1f,0f),
            floatArrayOf(0f,0f,0f, 0f,1f,0f, 0f,0f,1f),
            floatArrayOf(0f,0f,0f, 0f,0f,1f, 1f,0f,0f),
            floatArrayOf(1f,0f,0f, 0f,0f,1f, 0f,1f,0f)
        )
        val buffer = ByteBuffer.allocate(84 + triangles.size * 50).order(ByteOrder.LITTLE_ENDIAN)
        buffer.position(80)
        buffer.putInt(triangles.size)
        triangles.forEach { values ->
            repeat(3) { buffer.putFloat(0f) } // normal
            values.forEach { value -> buffer.putFloat(value) }
            buffer.putShort(0)
        }
        val mesh = StlMeshImporter.parse(buffer.array())
        assertNotNull(mesh)
        assertTrue(mesh!!.isValid())
        assertEquals(12, mesh.vertices.size)
        assertEquals(4, mesh.triangles.size)
    }

    @Test
    fun educationalCubeContainsClosedTriangleSurface() {
        val mesh = educationalCubeMesh()
        assertTrue(mesh.isValid())
        assertEquals(12, mesh.triangles.size)
    }

    @Test
    fun rejectsTriangleIndicesOutsideVertexBuffer() {
        val mesh = educationalCubeMesh().copy(
            triangles = listOf(MeshTriangle(0, 1, 99))
        )
        assertTrue(!mesh.isValid())
    }

    @Test
    fun rejectsMalformedAndOversizedAsciiFiles() {
        assertNull(StlMeshImporter.parse("solid bad\nvertex NaN 0 0".toByteArray()))
        assertNull(StlMeshImporter.parse("solid bad\nvertex 0 0 0".toByteArray()))
        assertNull(StlMeshImporter.parse(ByteArray(8 * 1024 * 1024 + 1)))
    }
}
