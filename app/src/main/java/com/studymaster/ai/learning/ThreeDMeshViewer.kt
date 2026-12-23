package com.studymaster.ai.learning

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntSize
import kotlin.math.cos
import kotlin.math.sin

data class MeshVertex(val x: Float, val y: Float, val z: Float)
data class MeshEdge(val start: Int, val end: Int)

data class ThreeDMesh(
    val vertices: List<MeshVertex>,
    val edges: List<MeshEdge>
) {
    fun isValid(): Boolean =
        vertices.size in 4..20_000 &&
            vertices.all { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() } &&
            edges.isNotEmpty() && edges.size <= 60_000 &&
            edges.all { it.start in vertices.indices && it.end in vertices.indices && it.start != it.end }
}

data class ProjectedMeshPoint(val x: Float, val y: Float, val depth: Float)

object ThreeDMeshProjection {
    fun project(
        vertex: MeshVertex,
        rotationX: Float,
        rotationY: Float,
        viewportWidth: Float,
        viewportHeight: Float
    ): ProjectedMeshPoint? {
        if (!rotationX.isFinite() || !rotationY.isFinite() ||
            !viewportWidth.isFinite() || !viewportHeight.isFinite() ||
            viewportWidth <= 0f || viewportHeight <= 0f ||
            !vertex.x.isFinite() || !vertex.y.isFinite() || !vertex.z.isFinite()
        ) return null

        val cosX = cos(rotationX)
        val sinX = sin(rotationX)
        val cosY = cos(rotationY)
        val sinY = sin(rotationY)
        val y1 = vertex.y * cosX - vertex.z * sinX
        val z1 = vertex.y * sinX + vertex.z * cosX
        val x2 = vertex.x * cosY + z1 * sinY
        val z2 = -vertex.x * sinY + z1 * cosY
        val cameraDistance = 4.5f
        val denominator = cameraDistance + z2
        if (denominator <= 0.1f) return null
        val scale = minOf(viewportWidth, viewportHeight) * 0.34f * cameraDistance / denominator
        return ProjectedMeshPoint(
            x = viewportWidth / 2f + x2 * scale,
            y = viewportHeight / 2f - y1 * scale,
            depth = z2
        )
    }
}

/** Interactive perspective wireframe renderer for validated in-app learning meshes. */
@Composable
fun ThreeDMeshViewer(
    mesh: ThreeDMesh,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF68D8FF),
    backgroundColor: Color = Color(0xFF101A2B)
) {
    var rotationX by remember(mesh) { mutableFloatStateOf(-0.35f) }
    var rotationY by remember(mesh) { mutableFloatStateOf(0.55f) }

    Canvas(
        modifier = modifier
            .pointerInput(mesh) {
                detectDragGestures { change, drag ->
                    change.consume()
                    rotationY += drag.x * 0.012f
                    rotationX = (rotationX + drag.y * 0.012f).coerceIn(-1.5f, 1.5f)
                }
            }
    ) {
        drawRect(backgroundColor)
        if (!mesh.isValid()) return@Canvas
        val points = mesh.vertices.map {
            ThreeDMeshProjection.project(it, rotationX, rotationY, size.width, size.height)
        }
        mesh.edges.forEach { edge ->
            val start = points[edge.start] ?: return@forEach
            val end = points[edge.end] ?: return@forEach
            drawLine(
                color = lineColor.copy(alpha = (0.55f + ((start.depth + end.depth) / 12f)).coerceIn(0.35f, 1f)),
                start = Offset(start.x, start.y),
                end = Offset(end.x, end.y),
                strokeWidth = 2.2f
            )
        }
    }
}

/** Small local geometry used to demonstrate the renderer without downloading assets. */
fun educationalCubeMesh(): ThreeDMesh {
    val vertices = listOf(
        MeshVertex(-1f, -1f, -1f), MeshVertex(1f, -1f, -1f),
        MeshVertex(1f, 1f, -1f), MeshVertex(-1f, 1f, -1f),
        MeshVertex(-1f, -1f, 1f), MeshVertex(1f, -1f, 1f),
        MeshVertex(1f, 1f, 1f), MeshVertex(-1f, 1f, 1f)
    )
    val edges = listOf(
        MeshEdge(0, 1), MeshEdge(1, 2), MeshEdge(2, 3), MeshEdge(3, 0),
        MeshEdge(4, 5), MeshEdge(5, 6), MeshEdge(6, 7), MeshEdge(7, 4),
        MeshEdge(0, 4), MeshEdge(1, 5), MeshEdge(2, 6), MeshEdge(3, 7)
    )
    return ThreeDMesh(vertices, edges)
}
