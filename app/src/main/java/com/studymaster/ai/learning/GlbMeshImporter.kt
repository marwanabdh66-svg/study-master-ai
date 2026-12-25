package com.studymaster.ai.learning

import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Bounded glTF 2.0 binary (GLB) geometry importer.
 * Supports embedded BIN data, triangle primitives, float VEC3 positions and unsigned scalar indices.
 * Node transforms, skins, morph targets, materials, textures and animation are intentionally not applied.
 */
object GlbMeshImporter {
    private const val HEADER_BYTES = 12
    private const val CHUNK_HEADER_BYTES = 8
    private const val JSON_CHUNK = 0x4E4F534A
    private const val BIN_CHUNK = 0x004E4942
    private const val GLB_MAGIC = 0x46546C67
    private const val GLB_VERSION = 2
    private const val MAX_VERTICES = 20_000
    private const val MAX_TRIANGLES = 60_000

    fun parse(bytes: ByteArray): ThreeDMesh? = runCatching {
        require(bytes.size in (HEADER_BYTES + CHUNK_HEADER_BYTES)..ThreeDAssetPolicy.MAX_ASSET_BYTES.toInt())
        val input = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        require(input.int == GLB_MAGIC)
        require(input.int == GLB_VERSION)
        require(input.int == bytes.size)
        var json: JSONObject? = null
        var binary: ByteBuffer? = null
        var chunkIndex = 0
        while (input.remaining() >= CHUNK_HEADER_BYTES) {
            // Bound chunk count to avoid pathological zero-length chunk streams.
            require(chunkIndex < 16)
            val length = input.int
            val type = input.int
            require(length >= 0 && length <= input.remaining() && length % 4 == 0)
            if (chunkIndex == 0) require(type == JSON_CHUNK)
            chunkIndex++
            val chunk = input.slice().order(ByteOrder.LITTLE_ENDIAN)
            chunk.limit(length)
            when (type) {
                JSON_CHUNK -> {
                    require(json == null && chunkIndex == 1 && length > 0)
                    val data = ByteArray(length)
                    chunk.get(data)
                    json = JSONObject(data.toString(Charsets.UTF_8).trimEnd('\u0000', ' ', '\t', '\r', '\n'))
                }
                BIN_CHUNK -> {
                    require(binary == null && json != null && length > 0)
                    binary = chunk
                }
                else -> require(json != null) // Ignore extension chunks after the JSON chunk.
            }
            input.position(input.position() + length)
        }
        require(input.remaining() == 0 && json != null)
        val root = requireNotNull(json)
        val asset = root.getJSONObject("asset")
        require(asset.getString("version") == "2.0")
        require(asset.optString("minVersion", "2.0") == "2.0")
        val bin = requireNotNull(binary)
        val buffers = root.getJSONArray("buffers")
        require(buffers.length() == 1)
        require(!buffers.getJSONObject(0).has("uri"))
        require(buffers.getJSONObject(0).optInt("byteLength", -1) in 1..bin.limit())
        val views = root.getJSONArray("bufferViews")
        val accessors = root.getJSONArray("accessors")
        val meshes = root.getJSONArray("meshes")
        val vertices = mutableListOf<MeshVertex>()
        val triangles = mutableListOf<MeshTriangle>()
        val edges = linkedSetOf<Pair<Int, Int>>()

        fun viewRange(viewIndex: Int, accessorIndex: Int): Pair<Int, Int> {
            require(viewIndex in 0 until views.length())
            require(accessorIndex in 0 until accessors.length())
            val view = views.getJSONObject(viewIndex)
            val accessor = accessors.getJSONObject(accessorIndex)
            require(view.optInt("buffer", 0) == 0)
            val viewOffset = view.optInt("byteOffset", 0)
            val viewLength = view.getInt("byteLength")
            val accessorOffset = accessor.optInt("byteOffset", 0)
            val start = viewOffset.toLong() + accessorOffset
            val end = viewOffset.toLong() + viewLength
            require(start >= 0 && end <= bin.limit() && start <= end.toLong())
            return start.toInt() to end.toInt()
        }

        for (meshIndex in 0 until meshes.length()) {
            val primitives = meshes.getJSONObject(meshIndex).getJSONArray("primitives")
            for (primitiveIndex in 0 until primitives.length()) {
                val primitive = primitives.getJSONObject(primitiveIndex)
                require(primitive.optInt("mode", 4) == 4)
                val attributes = primitive.getJSONObject("attributes")
                val positionAccessorIndex = attributes.getInt("POSITION")
                val positionAccessor = accessors.getJSONObject(positionAccessorIndex)
                require(positionAccessor.getString("type") == "VEC3")
                require(positionAccessor.getInt("componentType") == 5126)
                require(!positionAccessor.optBoolean("normalized", false))
                require(!positionAccessor.has("sparse"))
                val vertexCount = positionAccessor.getInt("count")
                require(vertexCount in 3..MAX_VERTICES && vertices.size + vertexCount <= MAX_VERTICES)
                val positionViewIndex = positionAccessor.getInt("bufferView")
                val (positionStart, positionEnd) = viewRange(positionViewIndex, positionAccessorIndex)
                val positionView = views.getJSONObject(positionViewIndex)
                val stride = positionView.optInt("byteStride", 12)
                require(positionStart % 4 == 0 && stride in 12..252 && stride % 4 == 0 &&
                    positionStart.toLong() + (vertexCount - 1L) * stride + 12 <= positionEnd.toLong())
                val baseVertex = vertices.size
                repeat(vertexCount) { index ->
                    val offset = positionStart + index * stride
                    val x = bin.getFloat(offset)
                    val y = bin.getFloat(offset + 4)
                    val z = bin.getFloat(offset + 8)
                    require(x.isFinite() && y.isFinite() && z.isFinite())
                    vertices += MeshVertex(x, y, z)
                }

                val indices = mutableListOf<Int>()
                if (primitive.has("indices")) {
                    val accessorIndex = primitive.getInt("indices")
                    val accessor = accessors.getJSONObject(accessorIndex)
                    require(accessor.getString("type") == "SCALAR" &&
                        !accessor.optBoolean("normalized", false) && !accessor.has("sparse"))
                    val componentType = accessor.getInt("componentType")
                    val count = accessor.getInt("count")
                    val bytesPerIndex = when (componentType) { 5121 -> 1; 5123 -> 2; 5125 -> 4; else -> error("unsupported index type") }
                    require(count >= 3 && count % 3 == 0 && count / 3 <= MAX_TRIANGLES)
                    val viewIndex = accessor.getInt("bufferView")
                    val (start, end) = viewRange(viewIndex, accessorIndex)
                    val view = views.getJSONObject(viewIndex)
                    val strideBytes = view.optInt("byteStride", bytesPerIndex)
                    val validIndexStride = if (view.has("byteStride")) {
                        strideBytes in 4..252 && strideBytes % 4 == 0 &&
                            strideBytes % bytesPerIndex == 0
                    } else {
                        strideBytes == bytesPerIndex
                    }
                    require(start % bytesPerIndex == 0 && validIndexStride &&
                        start.toLong() + (count - 1L) * strideBytes + bytesPerIndex <= end)
                    repeat(count) { i ->
                        val offset = start + i * strideBytes
                        val value = when (componentType) {
                            5121 -> bin.get(offset).toInt() and 0xff
                            5123 -> bin.getShort(offset).toInt() and 0xffff
                            else -> bin.getInt(offset)
                        }
                        require(value in 0 until vertexCount)
                        indices += value
                    }
                } else {
                    require(vertexCount % 3 == 0)
                    indices.addAll(0 until vertexCount)
                }
                require(indices.size % 3 == 0 && triangles.size + indices.size / 3 <= MAX_TRIANGLES)
                for (i in indices.indices step 3) {
                    val a = baseVertex + indices[i]
                    val b = baseVertex + indices[i + 1]
                    val c = baseVertex + indices[i + 2]
                    require(a != b && b != c && a != c)
                    triangles += MeshTriangle(a, b, c)
                    listOf(a to b, b to c, c to a).forEach { (from, to) ->
                        edges += if (from < to) from to to else to to from
                    }
                }
                require(edges.size <= MAX_TRIANGLES * 3)
            }
        }
        require(vertices.size >= 4 && triangles.isNotEmpty() && edges.isNotEmpty())
        ThreeDMesh(vertices, edges.map { MeshEdge(it.first, it.second) }, triangles).takeIf { it.isValid() }
    }.getOrNull()
}
