package com.studymaster.ai.learning

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreeDMeshViewerTest {
    @Test fun educationalCubeHasEightVerticesAndTwelveValidEdges() {
        val cube = educationalCubeMesh()
        assertTrue(cube.isValid())
        assertEquals(8, cube.vertices.size)
        assertEquals(12, cube.edges.size)
    }

    @Test fun meshRejectsInvalidIndicesNonFiniteVerticesAndExcessiveSize() {
        assertFalse(ThreeDMesh(listOf(
            MeshVertex(0f, 0f, 0f), MeshVertex(1f, 0f, 0f),
            MeshVertex(0f, 1f, 0f), MeshVertex(0f, 0f, 1f)
        ), listOf(MeshEdge(0, 9))).isValid())
        assertFalse(ThreeDMesh(
            listOf(MeshVertex(Float.NaN, 0f, 0f), MeshVertex(1f, 0f, 0f),
                MeshVertex(0f, 1f, 0f), MeshVertex(0f, 0f, 1f)),
            listOf(MeshEdge(0, 1))
        ).isValid())
    }

    @Test fun perspectiveProjectionProducesFiniteCenteredCoordinates() {
        val projected = ThreeDMeshProjection.project(
            MeshVertex(0f, 0f, 0f), 0.2f, 0.3f, 400f, 300f
        )
        assertNotNull(projected)
        assertEquals(200f, projected!!.x, 0.001f)
        assertEquals(150f, projected.y, 0.001f)
    }

    @Test fun projectionZoomScalesDistanceFromViewportCenter() {
        val vertex = MeshVertex(1f, 0f, 0f)
        val normal = ThreeDMeshProjection.project(vertex, 0f, 0f, 400f, 300f)
        val zoomed = ThreeDMeshProjection.project(vertex, 0f, 0f, 400f, 300f, 2f)
        assertNotNull(normal)
        assertNotNull(zoomed)
        assertEquals((normal!!.x - 200f) * 2f + 200f, zoomed!!.x, 0.001f)
        assertNull(ThreeDMeshProjection.project(vertex, 0f, 0f, 400f, 300f, 0f))
    }

    @Test fun projectionRejectsInvalidViewportAndNonFiniteRotation() {
        assertNull(ThreeDMeshProjection.project(MeshVertex(0f, 0f, 0f), 0f, 0f, 0f, 300f))
        assertNull(ThreeDMeshProjection.project(MeshVertex(0f, 0f, 0f), Float.NaN, 0f, 300f, 300f))
    }
}
