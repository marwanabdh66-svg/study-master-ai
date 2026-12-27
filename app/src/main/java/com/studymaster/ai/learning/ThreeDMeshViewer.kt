package com.studymaster.ai.learning

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class MeshVertex(val x: Float, val y: Float, val z: Float)
data class MeshEdge(val start: Int, val end: Int)
data class MeshTriangle(val a: Int, val b: Int, val c: Int)
data class MeshPart(
    val partId: String,
    val displayName: String,
    val explanation: String,
    val triangleIndices: List<Int>
)

data class ThreeDMesh(
    val vertices: List<MeshVertex>,
    val edges: List<MeshEdge>,
    val triangles: List<MeshTriangle> = emptyList(),
    val parts: List<MeshPart> = emptyList()
) {
    fun isValid(): Boolean =
        vertices.size in 3..20_000 &&
            vertices.all { it.x.isFinite() && it.y.isFinite() && it.z.isFinite() } &&
            edges.isNotEmpty() && edges.size <= 60_000 &&
            edges.all { it.start in vertices.indices && it.end in vertices.indices && it.start != it.end } &&
            triangles.size <= 60_000 &&
            triangles.all { triangle ->
                triangle.a in vertices.indices && triangle.b in vertices.indices &&
                    triangle.c in vertices.indices && triangle.a != triangle.b &&
                    triangle.b != triangle.c && triangle.a != triangle.c &&
                    triangleHasArea(vertices, triangle)
            } &&
            parts.size <= 500 &&
            parts.map { it.partId }.distinct().size == parts.size &&
            parts.all { part ->
                part.partId.matches(Regex("[a-zA-Z0-9_-]{1,100}")) &&
                    part.displayName.isNotBlank() && part.displayName.length <= 120 &&
                    part.explanation.isNotBlank() && part.explanation.length <= 2_000 &&
                    part.triangleIndices.isNotEmpty() &&
                    part.triangleIndices.distinct().size == part.triangleIndices.size &&
                    part.triangleIndices.all { it in triangles.indices }
            }

    /** Centers and uniformly scales imported geometry so small/large source units fit the viewer. */
    fun normalizedForDisplay(): ThreeDMesh? {
        if (!isValid()) return null
        val minX = vertices.minOf { it.x }
        val maxX = vertices.maxOf { it.x }
        val minY = vertices.minOf { it.y }
        val maxY = vertices.maxOf { it.y }
        val minZ = vertices.minOf { it.z }
        val maxZ = vertices.maxOf { it.z }
        val extent = maxOf(maxX - minX, maxY - minY, maxZ - minZ)
        if (!extent.isFinite() || extent <= 0f) return null
        val centerX = minX / 2f + maxX / 2f
        val centerY = minY / 2f + maxY / 2f
        val centerZ = minZ / 2f + maxZ / 2f
        val scale = 2f / extent
        if (!scale.isFinite()) return null
        val centered = vertices.map { vertex ->
            MeshVertex(
                (vertex.x - centerX) * scale,
                (vertex.y - centerY) * scale,
                (vertex.z - centerZ) * scale
            )
        }
        return copy(vertices = centered).takeIf { it.isValid() }
    }
}

private fun triangleHasArea(vertices: List<MeshVertex>, triangle: MeshTriangle): Boolean {
    val a = vertices[triangle.a]
    val b = vertices[triangle.b]
    val c = vertices[triangle.c]
    val abX = b.x.toDouble() - a.x.toDouble()
    val abY = b.y.toDouble() - a.y.toDouble()
    val abZ = b.z.toDouble() - a.z.toDouble()
    val acX = c.x.toDouble() - a.x.toDouble()
    val acY = c.y.toDouble() - a.y.toDouble()
    val acZ = c.z.toDouble() - a.z.toDouble()
    val crossX = abY * acZ - abZ * acY
    val crossY = abZ * acX - abX * acZ
    val crossZ = abX * acY - abY * acX
    val areaSquared = crossX * crossX + crossY * crossY + crossZ * crossZ
    return areaSquared.isFinite() && areaSquared > 0.0
}

data class ProjectedMeshPoint(val x: Float, val y: Float, val depth: Float)

/** Returns barycentric weights for a point inside a projected triangle. */
private fun triangleWeightsAt(point: Offset, a: Offset, b: Offset, c: Offset): Triple<Double, Double, Double>? {
    // Double precision keeps tiny projected faces selectable when zoomed out.
    val px = point.x.toDouble()
    val py = point.y.toDouble()
    val ax = a.x.toDouble()
    val ay = a.y.toDouble()
    val bx = b.x.toDouble()
    val by = b.y.toDouble()
    val cx = c.x.toDouble()
    val cy = c.y.toDouble()
    val denominator = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
    if (!denominator.isFinite() || denominator == 0.0) return null
    val alpha = ((by - cy) * (px - cx) + (cx - bx) * (py - cy)) / denominator
    val beta = ((cy - ay) * (px - cx) + (ax - cx) * (py - cy)) / denominator
    val gamma = 1.0 - alpha - beta
    if (!alpha.isFinite() || !beta.isFinite() || !gamma.isFinite() ||
        alpha < -0.015 || beta < -0.015 || gamma < -0.015
    ) return null
    return Triple(alpha, beta, gamma)
}


/** Chooses the nearest visible face when projected triangles overlap on screen. */
internal object ThreeDMeshHitTesting {
    fun findFrontmostTriangleAt(
        projectedPoints: List<ProjectedMeshPoint?>,
        triangles: List<MeshTriangle>,
        tap: Offset
    ): Int? {
        if (!tap.x.isFinite() || !tap.y.isFinite()) return null
        return triangles.mapIndexedNotNull { index, triangle ->
            val a = projectedPoints.getOrNull(triangle.a) ?: return@mapIndexedNotNull null
            val b = projectedPoints.getOrNull(triangle.b) ?: return@mapIndexedNotNull null
            val c = projectedPoints.getOrNull(triangle.c) ?: return@mapIndexedNotNull null
            if (listOf(a, b, c).any { point ->
                    !point.x.isFinite() || !point.y.isFinite() || !point.depth.isFinite()
                }) return@mapIndexedNotNull null
            val weights = triangleWeightsAt(tap, Offset(a.x, a.y), Offset(b.x, b.y), Offset(c.x, c.y))
                ?: return@mapIndexedNotNull null
            // Interpolate depth at the actual tap location; a triangle's average depth can
            // incorrectly hide its nearer corner behind another overlapping face.
            val tapDepth = weights.first * a.depth.toDouble() +
                weights.second * b.depth.toDouble() +
                weights.third * c.depth.toDouble()
            if (tapDepth.isFinite()) index to tapDepth else null
        }.minByOrNull { it.second }?.first
    }
}

/** Cycles through every named part sharing a tapped triangle. */
internal object ThreeDMeshVisibility {
    fun hiddenTriangleIndices(mesh: ThreeDMesh, hiddenPartIds: Set<String>): Set<Int> =
        mesh.parts.asSequence()
            .filter { it.partId in hiddenPartIds }
            .flatMap { it.triangleIndices.asSequence() }
            .toSet()

    fun visibleTriangleIndices(mesh: ThreeDMesh, hiddenTriangleIndices: Set<Int>): List<Int> =
        mesh.triangles.indices.filterNot { it in hiddenTriangleIndices }

    fun visibleEdges(mesh: ThreeDMesh, visibleTriangleIndices: List<Int>): Set<Pair<Int, Int>> {
        if (mesh.triangles.isEmpty()) {
            return mesh.edges.map { edge ->
                if (edge.start < edge.end) edge.start to edge.end else edge.end to edge.start
            }.toSet()
        }
        return visibleTriangleIndices.flatMap { index ->
            val triangle = mesh.triangles[index]
            listOf(triangle.a to triangle.b, triangle.b to triangle.c, triangle.c to triangle.a)
        }.map { (start, end) ->
            if (start < end) start to end else end to start
        }.toSet()
    }
}

internal object ThreeDMeshPartSelection {
    fun nextPartId(
        parts: List<MeshPart>,
        triangleIndex: Int,
        currentPartId: String?
    ): String? {
        val matches = parts.filter { triangleIndex in it.triangleIndices }
        if (matches.isEmpty()) return null
        val currentIndex = matches.indexOfFirst { it.partId == currentPartId }
        return matches[(currentIndex + 1) % matches.size].partId
    }
}

object ThreeDMeshProjection {
    fun project(
        vertex: MeshVertex,
        rotationX: Float,
        rotationY: Float,
        viewportWidth: Float,
        viewportHeight: Float,
        zoom: Float = 1f,
        rotationZ: Float = 0f
    ): ProjectedMeshPoint? {
        if (!rotationX.isFinite() || !rotationY.isFinite() || !rotationZ.isFinite() || !zoom.isFinite() || zoom !in 0.25f..6f ||
            !viewportWidth.isFinite() || !viewportHeight.isFinite() ||
            viewportWidth <= 0f || viewportHeight <= 0f ||
            !vertex.x.isFinite() || !vertex.y.isFinite() || !vertex.z.isFinite()
        ) return null

        val cosZ = cos(rotationZ)
        val sinZ = sin(rotationZ)
        val x0 = vertex.x * cosZ - vertex.y * sinZ
        val y0 = vertex.x * sinZ + vertex.y * cosZ
        val cosX = cos(rotationX)
        val sinX = sin(rotationX)
        val cosY = cos(rotationY)
        val sinY = sin(rotationY)
        val y1 = y0 * cosX - vertex.z * sinX
        val z1 = y0 * sinX + vertex.z * cosX
        val x2 = x0 * cosY + z1 * sinY
        val z2 = -vertex.x * sinY + z1 * cosY
        val cameraDistance = 4.5f
        val denominator = cameraDistance + z2
        if (denominator <= 0.1f) return null
        val scale = minOf(viewportWidth, viewportHeight) * 0.34f * cameraDistance * zoom / denominator
        if (!scale.isFinite() || !x2.isFinite() || !y1.isFinite() || !z2.isFinite()) return null
        val projected = ProjectedMeshPoint(
            x = viewportWidth / 2f + x2 * scale,
            y = viewportHeight / 2f - y1 * scale,
            depth = z2
        )
        return projected.takeIf { it.x.isFinite() && it.y.isFinite() && it.depth.isFinite() }
    }
}

/** Interactive shaded triangle-mesh renderer with drag rotation, pinch zoom, and double-tap reset. */
@Composable
fun ThreeDMeshViewer(
    mesh: ThreeDMesh,
    modifier: Modifier = Modifier,
    lineColor: Color = Color(0xFF68D8FF),
    backgroundColor: Color = Color(0xFF101A2B),
    highlightedTriangleIndices: Set<Int> = emptySet(),
    hiddenTriangleIndices: Set<Int> = emptySet(),
    initialRotationX: Float = -0.35f,
    initialRotationY: Float = 0.55f,
    initialRotationZ: Float = 0f,
    initialZoom: Float = 1f,
    onTriangleTap: (Int) -> Unit = {}
) {
    val safeInitialX = initialRotationX.takeIf { it.isFinite() }?.coerceIn(-1.5f, 1.5f) ?: -0.35f
    val safeInitialY = initialRotationY.takeIf { it.isFinite() }?.coerceIn(-6.3f, 6.3f) ?: 0.55f
    val safeInitialZ = initialRotationZ.takeIf { it.isFinite() }?.coerceIn(-6.3f, 6.3f) ?: 0f
    val safeInitialZoom = initialZoom.takeIf { it.isFinite() }?.coerceIn(0.5f, 5f) ?: 1f
    val displayMesh = remember(mesh) { mesh.normalizedForDisplay() }
    var rotationX by remember(mesh, safeInitialX) { mutableFloatStateOf(safeInitialX) }
    var rotationY by remember(mesh, safeInitialY) { mutableFloatStateOf(safeInitialY) }
    var rotationZ by remember(mesh, safeInitialZ) { mutableFloatStateOf(safeInitialZ) }
    var zoom by remember(mesh, safeInitialZoom) { mutableFloatStateOf(safeInitialZoom) }

    Box(modifier = modifier) {
        Canvas(
            modifier = Modifier.fillMaxSize()
            .pointerInput(mesh) {
                detectTransformGestures { _, pan, zoomChange, rotationChange ->
                    rotationY += pan.x * 0.012f + rotationChange * 0.01f
                    rotationX = (rotationX + pan.y * 0.012f).coerceIn(-1.5f, 1.5f)
                    zoom = (zoom * zoomChange).coerceIn(0.5f, 5f)
                }
            }
            .pointerInput(mesh, rotationX, rotationY, rotationZ, zoom, hiddenTriangleIndices) {
                detectTapGestures(
                    onTap = { tap ->
                        val renderMesh = displayMesh
                        if (renderMesh != null) {
                            val points = renderMesh.vertices.map {
                                ThreeDMeshProjection.project(
                                    it, rotationX, rotationY, size.width.toFloat(), size.height.toFloat(), zoom, rotationZ
                                )
                            }
                            val visibleIndices = ThreeDMeshVisibility.visibleTriangleIndices(
                                renderMesh, hiddenTriangleIndices
                            )
                            val visibleTriangles = visibleIndices.map { renderMesh.triangles[it] }
                            ThreeDMeshHitTesting.findFrontmostTriangleAt(
                                projectedPoints = points,
                                triangles = visibleTriangles,
                                tap = tap
                            )?.let { visiblePosition -> onTriangleTap(visibleIndices[visiblePosition]) }
                        }
                    },
                    onDoubleTap = {
                        rotationX = safeInitialX
                        rotationY = safeInitialY
                        rotationZ = safeInitialZ
                        zoom = safeInitialZoom
                    }
                )
            }
    ) {
        drawRect(backgroundColor)
        val renderMesh = displayMesh ?: return@Canvas
        if (!renderMesh.isValid()) return@Canvas
        val points = renderMesh.vertices.map {
            ThreeDMeshProjection.project(it, rotationX, rotationY, size.width, size.height, zoom, rotationZ)
        }

        val visibleIndices = ThreeDMeshVisibility.visibleTriangleIndices(
            renderMesh, hiddenTriangleIndices
        )
        val visibleEdgeKeys = ThreeDMeshVisibility.visibleEdges(renderMesh, visibleIndices)
        // Painter's order: distant faces first, then nearer faces.
        visibleIndices.mapNotNull { triangleIndex ->
            val triangle = renderMesh.triangles[triangleIndex]
            val a = points[triangle.a] ?: return@mapNotNull null
            val b = points[triangle.b] ?: return@mapNotNull null
            val c = points[triangle.c] ?: return@mapNotNull null
            triangleIndex to Triple(triangle, listOf(a, b, c), (a.depth + b.depth + c.depth) / 3f)
        }.sortedByDescending { it.second.third }.forEach { (triangleIndex, renderData) ->
            val (triangle, projected, _) = renderData
            val va = renderMesh.vertices[triangle.a]
            val vb = renderMesh.vertices[triangle.b]
            val vc = renderMesh.vertices[triangle.c]
            val abx = vb.x - va.x
            val aby = vb.y - va.y
            val abz = vb.z - va.z
            val acx = vc.x - va.x
            val acy = vc.y - va.y
            val acz = vc.z - va.z
            val nx = aby * acz - abz * acy
            val ny = abz * acx - abx * acz
            val nz = abx * acy - aby * acx
            val normalLength = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f)
            val lightLength = sqrt(0.16f + 0.49f + 0.36f)
            val diffuse = abs((nx * -0.4f + ny * 0.7f + nz * -0.6f) / (normalLength * lightLength))
            val shade = (0.24f + diffuse * 0.76f).coerceIn(0.24f, 1f)
            val faceColor = if (triangleIndex in highlightedTriangleIndices) {
                Color(0xFFFFC857).copy(alpha = 0.96f)
            } else {
                Color(
                    red = (lineColor.red * shade).coerceIn(0f, 1f),
                    green = (lineColor.green * shade).coerceIn(0f, 1f),
                    blue = (lineColor.blue * shade).coerceIn(0f, 1f),
                    alpha = 0.82f
                )
            }
            val path = Path().apply {
                moveTo(projected[0].x, projected[0].y)
                lineTo(projected[1].x, projected[1].y)
                lineTo(projected[2].x, projected[2].y)
                close()
            }
            drawPath(path, faceColor)
        }

        renderMesh.edges.forEach { edge ->
            val edgeKey = if (edge.start < edge.end) edge.start to edge.end else edge.end to edge.start
            if (edgeKey !in visibleEdgeKeys) return@forEach
            val start = points[edge.start] ?: return@forEach
            val end = points[edge.end] ?: return@forEach
            drawLine(
                color = lineColor.copy(alpha = (0.62f + ((start.depth + end.depth) / 12f)).coerceIn(0.4f, 1f)),
                start = Offset(start.x, start.y),
                end = Offset(end.x, end.y),
                strokeWidth = 1.8f
            )
        }
    }
        Text(
            text = "اسحب لتدوير المجسم • قرّب بإصبعين • انقر مرتين لإعادة العرض",
            color = Color.White,
            modifier = Modifier.align(Alignment.TopCenter).padding(8.dp)
        )
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Button(
                enabled = zoom > 0.5f,
                onClick = { zoom = (zoom / 1.2f).coerceAtLeast(0.5f) }
            ) { Text("−") }
            Button(
                enabled = zoom < 5f,
                onClick = { zoom = (zoom * 1.2f).coerceAtMost(5f) }
            ) { Text("+") }
            Button(onClick = { rotationY -= 0.25f }) { Text("↶") }
            Button(onClick = { rotationY += 0.25f }) { Text("↷") }
            Button(
                onClick = {
                    rotationX = -0.35f
                    rotationY = 0.55f
                    zoom = 1f
                }
            ) { Text("إعادة") }
        }
    }
}

/** Small local solid used to demonstrate the renderer without downloading assets. */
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
    val triangles = listOf(
        MeshTriangle(0, 1, 2), MeshTriangle(0, 2, 3),
        MeshTriangle(4, 6, 5), MeshTriangle(4, 7, 6),
        MeshTriangle(0, 4, 5), MeshTriangle(0, 5, 1),
        MeshTriangle(1, 5, 6), MeshTriangle(1, 6, 2),
        MeshTriangle(2, 6, 7), MeshTriangle(2, 7, 3),
        MeshTriangle(3, 7, 4), MeshTriangle(3, 4, 0)
    )
    return ThreeDMesh(vertices, edges, triangles)
}
