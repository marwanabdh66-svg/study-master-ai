package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreeDMeshNormalizationTest {
    @Test
    fun centersAndScalesLargeCoordinatesWithoutChangingTopology() {
        val source = ThreeDMesh(
            vertices = listOf(
                MeshVertex(100f, 200f, 300f),
                MeshVertex(104f, 200f, 300f),
                MeshVertex(104f, 208f, 300f),
                MeshVertex(100f, 208f, 304f)
            ),
            edges = listOf(MeshEdge(0, 1), MeshEdge(1, 2), MeshEdge(2, 3), MeshEdge(3, 0)),
            triangles = listOf(MeshTriangle(0, 1, 2), MeshTriangle(0, 2, 3))
        )

        val normalized = source.normalizedForDisplay()
        assertNotNull(normalized)
        assertEquals(0f, (normalized!!.vertices.minOf { it.x } + normalized.vertices.maxOf { it.x }) / 2f, 0.0001f)
        assertEquals(0f, (normalized.vertices.minOf { it.y } + normalized.vertices.maxOf { it.y }) / 2f, 0.0001f)
        assertEquals(0f, (normalized.vertices.minOf { it.z } + normalized.vertices.maxOf { it.z }) / 2f, 0.0001f)
        assertEquals(2f, normalized.vertices.maxOf { it.y } - normalized.vertices.minOf { it.y }, 0.0001f)
        assertEquals(source.edges, normalized.edges)
        assertEquals(source.triangles, normalized.triangles)
    }

    @Test
    fun rejectsDegenerateOrInvalidMeshes() {
        val degenerate = ThreeDMesh(
            vertices = List(4) { MeshVertex(1f, 1f, 1f) },
            edges = listOf(MeshEdge(0, 1))
        )
        assertNull(degenerate.normalizedForDisplay())
        assertNull(educationalCubeMesh().copy(edges = listOf(MeshEdge(0, 99))).normalizedForDisplay())
    }
}
