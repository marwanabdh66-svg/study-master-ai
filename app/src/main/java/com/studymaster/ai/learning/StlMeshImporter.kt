package com.studymaster.ai.learning

import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Bounded STL importer for educational triangle meshes.
 * Supports binary STL and ASCII STL; materials and per-face colors are ignored.
 */
object StlMeshImporter {
    private const val HEADER_BYTES = 84
    private const val TRIANGLE_BYTES = 50
    private const val MAX_TRIANGLES = 6_666
    private const val MAX_ASCII_BYTES = 8 * 1024 * 1024

    fun parse(bytes: ByteArray): ThreeDMesh? {
        if (bytes.isEmpty() || bytes.size.toLong() > ThreeDAssetPolicy.MAX_ASSET_BYTES) return null
        return parseBinary(bytes) ?: parseAscii(bytes)
    }

    private fun parseBinary(bytes: ByteArray): ThreeDMesh? {
        if (bytes.size < HEADER_BYTES) return null
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val count = buffer.getInt(80).toLong() and 0xffff_ffffL
        if (count !in 1..MAX_TRIANGLES.toLong()) return null
        val expectedSize = HEADER_BYTES.toLong() + count * TRIANGLE_BYTES
        if (expectedSize != bytes.size.toLong()) return null

        val vertices = ArrayList<MeshVertex>((count * 3).toInt())
        val edges = ArrayList<MeshEdge>((count * 3).toInt())
        val triangles = ArrayList<MeshTriangle>(count.toInt())
        var offset = HEADER_BYTES
        repeat(count.toInt()) {
            offset += 12
            val start = vertices.size
            repeat(3) {
                val x = buffer.getFloat(offset)
                val y = buffer.getFloat(offset + 4)
                val z = buffer.getFloat(offset + 8)
                if (!x.isFinite() || !y.isFinite() || !z.isFinite()) return null
                vertices += MeshVertex(x, y, z)
                offset += 12
            }
            edges += MeshEdge(start, start + 1)
            edges += MeshEdge(start + 1, start + 2)
            edges += MeshEdge(start + 2, start)
            triangles += MeshTriangle(start, start + 1, start + 2)
            offset += 2
        }
        return ThreeDMesh(vertices, edges, triangles).takeIf { it.isValid() }
    }

    private fun parseAscii(bytes: ByteArray): ThreeDMesh? {
        if (bytes.size > MAX_ASCII_BYTES) return null
        val source = bytes.toString(Charsets.US_ASCII)
        if (!source.trimStart().startsWith("solid", ignoreCase = true)) return null
        val vertexPattern = Regex(
            """^\s*vertex\s+([^\s]+)\s+([^\s]+)\s+([^\s]+)\s*$""",
            RegexOption.IGNORE_CASE
        )
        val vertices = mutableListOf<MeshVertex>()
        for (line in source.lineSequence()) {
            if (line.length > 512) return null
            val match = vertexPattern.matchEntire(line) ?: continue
            val x = match.groupValues[1].toFloatOrNull() ?: return null
            val y = match.groupValues[2].toFloatOrNull() ?: return null
            val z = match.groupValues[3].toFloatOrNull() ?: return null
            if (!x.isFinite() || !y.isFinite() || !z.isFinite()) return null
            if (vertices.size >= MAX_TRIANGLES * 3) return null
            vertices += MeshVertex(x, y, z)
        }
        if (vertices.size < 12 || vertices.size % 3 != 0) return null
        val edges = ArrayList<MeshEdge>(vertices.size)
        val triangles = ArrayList<MeshTriangle>(vertices.size / 3)
        for (start in vertices.indices step 3) {
            edges += MeshEdge(start, start + 1)
            edges += MeshEdge(start + 1, start + 2)
            edges += MeshEdge(start + 2, start)
            triangles += MeshTriangle(start, start + 1, start + 2)
        }
        return ThreeDMesh(vertices, edges, triangles).takeIf { it.isValid() }
    }
}
