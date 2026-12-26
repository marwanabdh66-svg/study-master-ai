package com.studymaster.ai.learning

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ThreeDMeshViewerTest {
    @Test fun validThreeVertexTriangleMeshPassesMeshValidation() {
        val mesh = ThreeDMesh(
            vertices = listOf(
                MeshVertex(0f, 0f, 0f),
                MeshVertex(1f, 0f, 0f),
                MeshVertex(0f, 1f, 0f)
            ),
            edges = listOf(MeshEdge(0, 1), MeshEdge(1, 2), MeshEdge(2, 0)),
            triangles = listOf(MeshTriangle(0, 1, 2))
        )
        assertTrue(mesh.isValid())
        assertNotNull(mesh.normalizedForDisplay())
    }

    @Test fun hidingAMeshPartRemovesItsFacesAndOnlyUnusedEdges() {
        val mesh = educationalCubeMesh().copy(
            parts = listOf(
                MeshPart("front", "الأمام", "الوجه الأمامي", listOf(0, 1)),
                MeshPart("back", "الخلف", "الوجه الخلفي", listOf(2, 3))
            )
        )
        val hidden = ThreeDMeshVisibility.hiddenTriangleIndices(mesh, setOf("front"))
        val visible = ThreeDMeshVisibility.visibleTriangleIndices(mesh, hidden)
        assertEquals((2 until mesh.triangles.size).toList(), visible)
        val edges = ThreeDMeshVisibility.visibleEdges(mesh, visible)
        assertTrue(edges.isNotEmpty())
        assertFalse(edges.contains(0 to 2))
        assertEquals(
            setOf(0, 1),
            ThreeDMeshVisibility.visibleTriangleIndices(mesh, emptySet()).take(2).toSet()
        )
    }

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

    @Test fun meshPartsRequireUniqueIdsValidTriangleReferencesAndExplanations() {
        val base = educationalCubeMesh().copy(
            triangles = listOf(MeshTriangle(0, 1, 2), MeshTriangle(0, 2, 3)),
            parts = listOf(
                MeshPart(
                    partId = "front-panel",
                    displayName = "اللوحة الأمامية",
                    explanation = "سطح المجسم الأمامي.",
                    triangleIndices = listOf(0, 1)
                )
            )
        )
        assertTrue(base.isValid())
        assertFalse(base.copy(parts = base.parts + base.parts).isValid())
        assertFalse(
            base.copy(parts = listOf(base.parts.single().copy(triangleIndices = listOf(8)))).isValid()
        )
        assertFalse(
            base.copy(parts = listOf(base.parts.single().copy(explanation = " "))).isValid()
        )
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

    @Test fun normalizedMeshIsCenteredAndFitsUnitDisplayBounds() {
        val normalized = educationalCubeMesh().copy(
            vertices = educationalCubeMesh().vertices.map {
                MeshVertex(it.x * 12f + 40f, it.y * 6f - 8f, it.z * 3f + 100f)
            }
        ).normalizedForDisplay()
        assertNotNull(normalized)
        val mesh = normalized!!
        assertTrue(mesh.isValid())
        assertEquals(0f, mesh.vertices.map { it.x }.average().toFloat(), 0.0001f)
        assertEquals(0f, mesh.vertices.map { it.y }.average().toFloat(), 0.0001f)
        assertEquals(0f, mesh.vertices.map { it.z }.average().toFloat(), 0.0001f)
        val extent = maxOf(
            mesh.vertices.maxOf { it.x } - mesh.vertices.minOf { it.x },
            mesh.vertices.maxOf { it.y } - mesh.vertices.minOf { it.y },
            mesh.vertices.maxOf { it.z } - mesh.vertices.minOf { it.z }
        )
        assertEquals(2f, extent, 0.0001f)
    }

    @Test fun overlappingFacesSelectTheNearestVisibleTriangle() {
        val points = listOf(
            ProjectedMeshPoint(0f, 0f, 2f),
            ProjectedMeshPoint(10f, 0f, 2f),
            ProjectedMeshPoint(0f, 10f, 2f),
            ProjectedMeshPoint(0f, 0f, -1f),
            ProjectedMeshPoint(10f, 0f, -1f),
            ProjectedMeshPoint(0f, 10f, -1f)
        )
        val triangles = listOf(MeshTriangle(0, 1, 2), MeshTriangle(3, 4, 5))

        val selected = ThreeDMeshHitTesting.findFrontmostTriangleAt(
            projectedPoints = points,
            triangles = triangles,
            tap = Offset(2f, 2f)
        )

        assertEquals(1, selected)
    }

    @Test fun hitTestingUsesDepthAtTapInsteadOfTriangleAverageDepth() {
        val points = listOf(
            ProjectedMeshPoint(0f, 0f, 0f),
            ProjectedMeshPoint(10f, 0f, 10f),
            ProjectedMeshPoint(0f, 10f, 10f),
            ProjectedMeshPoint(0f, 0f, 3f),
            ProjectedMeshPoint(10f, 0f, 3f),
            ProjectedMeshPoint(0f, 10f, 3f)
        )
        val selected = ThreeDMeshHitTesting.findFrontmostTriangleAt(
            projectedPoints = points,
            triangles = listOf(MeshTriangle(0, 1, 2), MeshTriangle(3, 4, 5)),
            tap = Offset(1f, 1f)
        )
        // The first triangle averages to depth 6.67, but is nearer at this tap (depth 2).
        assertEquals(0, selected)
    }

    @Test fun projectionRejectsInvalidViewportAndNonFiniteRotation() {
        assertNull(ThreeDMeshProjection.project(MeshVertex(0f, 0f, 0f), 0f, 0f, 0f, 300f))
        assertNull(ThreeDMeshProjection.project(MeshVertex(0f, 0f, 0f), Float.NaN, 0f, 300f, 300f))
    }

    @Test fun projectionRejectsFiniteInputsThatOverflowScreenCoordinates() {
        assertNull(
            ThreeDMeshProjection.project(
                MeshVertex(Float.MAX_VALUE, 0f, 0f),
                rotationX = 0f,
                rotationY = 0f,
                viewportWidth = 400f,
                viewportHeight = 300f
            )
        )
    }

    @Test fun tappingSharedTriangleCyclesThroughAllAssignedParts() {
        val parts = listOf(
            MeshPart("object", "المجسم", "وصف", listOf(2, 3)),
            MeshPart("front", "الأمام", "وصف", listOf(2)),
            MeshPart("left", "الجانب", "وصف", listOf(2))
        )
        assertEquals("object", ThreeDMeshPartSelection.nextPartId(parts, 2, null))
        assertEquals("front", ThreeDMeshPartSelection.nextPartId(parts, 2, "object"))
        assertEquals("left", ThreeDMeshPartSelection.nextPartId(parts, 2, "front"))
        assertEquals("object", ThreeDMeshPartSelection.nextPartId(parts, 2, "left"))
        // A stale selection (for example after changing the loaded book page) restarts
        // deterministically at the first part assigned to the tapped triangle.
        assertEquals("object", ThreeDMeshPartSelection.nextPartId(parts, 2, "removed-part"))
        assertNull(ThreeDMeshPartSelection.nextPartId(parts, 99, "object"))
        assertNull(ThreeDMeshPartSelection.nextPartId(emptyList(), 2, null))
    }


    @Test fun meshRejectsGeometricallyDegenerateTriangles() {
        val vertices = listOf(
            MeshVertex(0f, 0f, 0f),
            MeshVertex(1f, 0f, 0f),
            MeshVertex(2f, 0f, 0f),
            MeshVertex(0f, 1f, 0f)
        )
        val mesh = ThreeDMesh(
            vertices = vertices,
            edges = listOf(MeshEdge(0, 1), MeshEdge(1, 2), MeshEdge(2, 3), MeshEdge(3, 0)),
            triangles = listOf(MeshTriangle(0, 1, 2))
        )
        assertFalse(mesh.isValid())
        assertNull(mesh.normalizedForDisplay())
    }


    @Test fun hitTestingIgnoresNonFiniteProjectedPointsAndTapCoordinates() {
        val triangles = listOf(MeshTriangle(0, 1, 2), MeshTriangle(3, 4, 5))
        val points = listOf(
            ProjectedMeshPoint(0f, 0f, 1f),
            ProjectedMeshPoint(10f, 0f, 1f),
            ProjectedMeshPoint(0f, 10f, 1f),
            ProjectedMeshPoint(0f, 0f, Float.NaN),
            ProjectedMeshPoint(10f, 0f, 0f),
            ProjectedMeshPoint(0f, 10f, 0f)
        )
        assertEquals(
            0,
            ThreeDMeshHitTesting.findFrontmostTriangleAt(points, triangles, Offset(2f, 2f))
        )
        assertNull(
            ThreeDMeshHitTesting.findFrontmostTriangleAt(
                points, triangles, Offset(Float.NaN, 2f)
            )
        )
    }


    @Test fun hitTestingCanSelectSmallVisibleTriangles() {
        val points = listOf(
            ProjectedMeshPoint(0f, 0f, 0f),
            ProjectedMeshPoint(0.005f, 0f, 0f),
            ProjectedMeshPoint(0f, 0.005f, 0f)
        )
        assertEquals(
            0,
            ThreeDMeshHitTesting.findFrontmostTriangleAt(
                points, listOf(MeshTriangle(0, 1, 2)), Offset(0.001f, 0.001f)
            )
        )
    }

    @Test fun hitTestingRejectsExactlyDegenerateProjectedTriangles() {
        val points = listOf(
            ProjectedMeshPoint(0f, 0f, 0f),
            ProjectedMeshPoint(1f, 1f, 0f),
            ProjectedMeshPoint(2f, 2f, 0f)
        )
        assertNull(
            ThreeDMeshHitTesting.findFrontmostTriangleAt(
                points, listOf(MeshTriangle(0, 1, 2)), Offset(1f, 1f)
            )
        )
    }

}
