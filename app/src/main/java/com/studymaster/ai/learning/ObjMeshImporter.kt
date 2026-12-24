package com.studymaster.ai.learning

/**
 * Small, dependency-free Wavefront OBJ mesh importer for licensed educational assets.
 * Supports vertex records and polygon faces, using bounded ear clipping for concave polygons and deduplicating boundary edges.
 * Materials, textures, animation, and binary GLB/glTF buffers are intentionally unsupported.
 */
object ObjMeshImporter {
    fun parse(source: String): ThreeDMesh? {
        if (source.isBlank() || source.length > MAX_SOURCE_CHARS) return null
        val vertices = mutableListOf<MeshVertex>()
        val edges = linkedSetOf<Pair<Int, Int>>()
        val triangles = mutableListOf<MeshTriangle>()

        for (rawLine in source.lineSequence()) {
            val line = rawLine.substringBefore('#').trim()
            if (line.isEmpty()) continue
            val parts = line.split(Regex("\\s+"))
            when (parts.firstOrNull()) {
                "v" -> {
                    if (parts.size < 4 || vertices.size >= MAX_VERTICES) return null
                    val x = parts[1].toFloatOrNull() ?: return null
                    val y = parts[2].toFloatOrNull() ?: return null
                    val z = parts[3].toFloatOrNull() ?: return null
                    if (!x.isFinite() || !y.isFinite() || !z.isFinite()) return null
                    vertices += MeshVertex(x, y, z)
                }
                "f" -> {
                    if (parts.size !in 4..(MAX_FACE_VERTICES + 1)) return null
                    val indices = parts.drop(1).map { token ->
                        val rawIndex = token.substringBefore('/').toIntOrNull() ?: return null
                        if (rawIndex == 0) return null
                        val index = if (rawIndex > 0) rawIndex - 1 else vertices.size + rawIndex
                        if (index !in vertices.indices) return null
                        index
                    }
                    if (indices.distinct().size != indices.size) return null
                    for (index in indices.indices) {
                        val a = indices[index]
                        val b = indices[(index + 1) % indices.size]
                        val edge = if (a < b) a to b else b to a
                        edges += edge
                        if (edges.size > MAX_EDGES) return null
                    }
                    val faceTriangles = triangulateFace(indices, vertices) ?: return null
                    triangles += faceTriangles
                    if (triangles.size > MAX_TRIANGLES) return null
                }
            }
        }
        if (vertices.size < 4 || edges.isEmpty()) return null
        return ThreeDMesh(vertices, edges.map { MeshEdge(it.first, it.second) }, triangles)
            .takeIf { it.isValid() }
    }

    private data class Point2(val x: Double, val y: Double)

    /** Ear-clips a simple polygon after projecting it onto its dominant normal plane. */
    private fun triangulateFace(
        indices: List<Int>,
        vertices: List<MeshVertex>
    ): List<MeshTriangle>? {
        if (indices.size == 3) return listOf(MeshTriangle(indices[0], indices[1], indices[2]))
        if (indices.size !in 4..MAX_FACE_VERTICES) return null

        var normalX = 0.0
        var normalY = 0.0
        var normalZ = 0.0
        indices.indices.forEach { index ->
            val current = vertices[indices[index]]
            val next = vertices[indices[(index + 1) % indices.size]]
            normalX += (current.y - next.y) * (current.z + next.z)
            normalY += (current.z - next.z) * (current.x + next.x)
            normalZ += (current.x - next.x) * (current.y + next.y)
        }
        val dominantAxis = when {
            maxOf(kotlin.math.abs(normalX), kotlin.math.abs(normalY), kotlin.math.abs(normalZ)) <= 1e-24 -> return null
            kotlin.math.abs(normalX) >= kotlin.math.abs(normalY) &&
                kotlin.math.abs(normalX) >= kotlin.math.abs(normalZ) -> 0
            kotlin.math.abs(normalY) >= kotlin.math.abs(normalZ) -> 1
            else -> 2
        }
        fun project(index: Int): Point2 {
            val vertex = vertices[index]
            return when (dominantAxis) {
                0 -> Point2(vertex.y.toDouble(), vertex.z.toDouble())
                1 -> Point2(vertex.x.toDouble(), vertex.z.toDouble())
                else -> Point2(vertex.x.toDouble(), vertex.y.toDouble())
            }
        }
        val points = indices.map(::project)
        val scale = points.maxOf { maxOf(kotlin.math.abs(it.x), kotlin.math.abs(it.y)) }.coerceAtLeast(1e-12)
        val epsilon = scale * scale * 1e-10
        var twiceArea = 0.0
        points.indices.forEach { index ->
            val a = points[index]
            val b = points[(index + 1) % points.size]
            twiceArea += a.x * b.y - b.x * a.y
        }
        if (!twiceArea.isFinite() || kotlin.math.abs(twiceArea) <= epsilon) return null
        val orientation = if (twiceArea > 0.0) 1.0 else -1.0

        fun cross(a: Point2, b: Point2, c: Point2): Double =
            (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)

        // Ear clipping is only valid for simple polygons. Reject non-adjacent
        // edge crossings (including collinear overlaps) before triangulation.
        val coordinateEpsilon = scale * 1e-10
        fun onSegment(a: Point2, b: Point2, point: Point2): Boolean =
            point.x >= minOf(a.x, b.x) - coordinateEpsilon &&
                point.x <= maxOf(a.x, b.x) + coordinateEpsilon &&
                point.y >= minOf(a.y, b.y) - coordinateEpsilon &&
                point.y <= maxOf(a.y, b.y) + coordinateEpsilon

        fun segmentsIntersect(a: Point2, b: Point2, c: Point2, d: Point2): Boolean {
            val abC = cross(a, b, c)
            val abD = cross(a, b, d)
            val cdA = cross(c, d, a)
            val cdB = cross(c, d, b)
            val properIntersection =
                ((abC > epsilon && abD < -epsilon) || (abC < -epsilon && abD > epsilon)) &&
                    ((cdA > epsilon && cdB < -epsilon) || (cdA < -epsilon && cdB > epsilon))
            if (properIntersection) return true
            return (kotlin.math.abs(abC) <= epsilon && onSegment(a, b, c)) ||
                (kotlin.math.abs(abD) <= epsilon && onSegment(a, b, d)) ||
                (kotlin.math.abs(cdA) <= epsilon && onSegment(c, d, a)) ||
                (kotlin.math.abs(cdB) <= epsilon && onSegment(c, d, b))
        }

        for (firstEdge in points.indices) {
            val firstNext = (firstEdge + 1) % points.size
            for (secondEdge in firstEdge + 1 until points.size) {
                val secondNext = (secondEdge + 1) % points.size
                val adjacent = firstNext == secondEdge || secondNext == firstEdge
                if (adjacent) continue
                if (segmentsIntersect(
                        points[firstEdge], points[firstNext],
                        points[secondEdge], points[secondNext]
                    )
                ) return null
            }
        }

        fun insideTriangle(point: Point2, a: Point2, b: Point2, c: Point2): Boolean =
            cross(a, b, point) * orientation >= -epsilon &&
                cross(b, c, point) * orientation >= -epsilon &&
                cross(c, a, point) * orientation >= -epsilon

        val remaining = indices.indices.toMutableList()
        val result = ArrayList<MeshTriangle>(indices.size - 2)
        while (remaining.size > 3) {
            var clipped = false
            for (position in remaining.indices) {
                val previous = remaining[(position - 1 + remaining.size) % remaining.size]
                val current = remaining[position]
                val next = remaining[(position + 1) % remaining.size]
                if (cross(points[previous], points[current], points[next]) * orientation <= epsilon) continue
                val containsAnotherVertex = remaining.any { candidate ->
                    candidate != previous && candidate != current && candidate != next &&
                        insideTriangle(points[candidate], points[previous], points[current], points[next])
                }
                if (containsAnotherVertex) continue
                result += MeshTriangle(indices[previous], indices[current], indices[next])
                remaining.removeAt(position)
                clipped = true
                break
            }
            if (!clipped) return null
        }
        val a = remaining[0]
        val b = remaining[1]
        val c = remaining[2]
        if (kotlin.math.abs(cross(points[a], points[b], points[c])) <= epsilon) return null
        result += MeshTriangle(indices[a], indices[b], indices[c])
        return result
    }

    private const val MAX_SOURCE_CHARS = 8_000_000
    private const val MAX_VERTICES = 20_000
    private const val MAX_EDGES = 60_000
    private const val MAX_TRIANGLES = 60_000
    private const val MAX_FACE_VERTICES = 256
}
