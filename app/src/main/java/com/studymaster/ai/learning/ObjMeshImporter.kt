package com.studymaster.ai.learning

/**
 * Small, dependency-free Wavefront OBJ mesh importer for licensed educational assets.
 * Supports vertex records and polygon faces, triangulating each polygon as a fan while deduplicating boundary edges.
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
                    if (parts.size < 4) return null
                    val indices = parts.drop(1).map { token ->
                        val rawIndex = token.substringBefore('/').toIntOrNull() ?: return null
                        if (rawIndex == 0) return null
                        val index = if (rawIndex > 0) rawIndex - 1 else vertices.size + rawIndex
                        if (index !in vertices.indices) return null
                        index
                    }
                    for (index in indices.indices) {
                        val a = indices[index]
                        val b = indices[(index + 1) % indices.size]
                        val edge = if (a < b) a to b else b to a
                        edges += edge
                        if (edges.size > MAX_EDGES) return null
                    }
                    for (index in 1 until indices.lastIndex) {
                        triangles += MeshTriangle(indices[0], indices[index], indices[index + 1])
                        if (triangles.size > MAX_TRIANGLES) return null
                    }
                }
            }
        }
        if (vertices.size < 4 || edges.isEmpty()) return null
        return ThreeDMesh(vertices, edges.map { MeshEdge(it.first, it.second) }, triangles)
            .takeIf { it.isValid() }
    }

    private const val MAX_SOURCE_CHARS = 8_000_000
    private const val MAX_VERTICES = 20_000
    private const val MAX_EDGES = 60_000
    private const val MAX_TRIANGLES = 60_000
}
