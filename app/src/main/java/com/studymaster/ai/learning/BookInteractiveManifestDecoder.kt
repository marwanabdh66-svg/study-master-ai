package com.studymaster.ai.learning

import org.json.JSONArray
import org.json.JSONObject

/**
 * Strict decoder for a downloaded, rights-checked interactive-book manifest.
 * The caller must still verify the manifest signature/source and resolve local
 * asset URIs from the app's private download store before passing data to the reader.
 */
data class BookInteractiveManifest(
    val bookId: String,
    val pageObjects: Map<Int, List<BookLearningObject>>,
    val pageLabBindings: Map<Int, Map<String, BookLabBinding>>,
    val pageAssets: Map<Int, List<ThreeDAssetDescriptor>>,
    val pageTranslations: Map<Int, List<PdfPageTextTranslation>> = emptyMap(),
    val title: String = "",
    val academicStage: String = "",
    val grade: String = "",
    val specialization: String = "",
    val version: String = "1",
    val declaredPageNumbers: Set<Int> = emptySet()
) {
    fun isValidFor(pageCount: Int): Boolean {
        if (title.length > 240 || academicStage.length > 120 || grade.length > 120 ||
            specialization.length > 160 || version.isBlank() || version.length > 80 ||
            declaredPageNumbers.any { it !in 1..pageCount } ||
            pageTranslations.any { (pageIndex, regions) ->
                pageIndex !in 0 until pageCount || regions.size > 1_000 || regions.any { !it.isValid() }
            }
        ) return false
        if (!BookPageManifestPolicy.isValid(
                bookId = bookId,
                pageCount = pageCount,
                pageObjects = pageObjects,
                pageModels = emptyMap(),
                pageAssets = pageAssets
            )
        ) return false
        for ((page, bindings) in pageLabBindings) {
            if (page !in 0 until pageCount) return false
            val objects = pageObjects[page].orEmpty().associateBy { it.objectId }
            if (bindings.any { (id, binding) ->
                    id != binding.objectId || !binding.isValid() || id !in objects
                }
            ) return false
        }
        return true
    }
}

object BookInteractiveManifestDecoder {
    private const val MAX_MANIFEST_CHARS = 2_000_000
    private const val MAX_PAGES = 100_000
    private const val MAX_ITEMS_PER_PAGE = 2_000

    fun decode(source: String, expectedBookId: String): BookInteractiveManifest? = runCatching {
        require(source.length in 2..MAX_MANIFEST_CHARS)
        val root = JSONObject(source)
        val schemaVersion = root.optInt("schemaVersion", -1)
        if (schemaVersion == 2) return BookInteractiveManifestV2Decoder.decode(source, expectedBookId)
        require(schemaVersion == 1)
        val bookId = root.getString("bookId")
        require(bookId == expectedBookId && bookId.isNotBlank() && bookId.length <= 160)

        fun pages(name: String): JSONArray = root.optJSONArray(name) ?: JSONArray()
        val objects = linkedMapOf<Int, MutableList<BookLearningObject>>()
        val bindings = linkedMapOf<Int, MutableMap<String, BookLabBinding>>()
        val assets = linkedMapOf<Int, MutableList<ThreeDAssetDescriptor>>()

        val objectPages = pages("learningObjects")
        require(objectPages.length() <= BookPageManifestPolicy.MAX_PAGE_OBJECTS)
        for (i in 0 until objectPages.length()) {
            val value = objectPages.getJSONObject(i)
            val page = value.getInt("pageIndex")
            require(page in 0 until MAX_PAGES)
            val hotspotKeys = listOf("hotspotLeft", "hotspotTop", "hotspotWidth", "hotspotHeight")
            val hotspotFieldCount = hotspotKeys.count(value::has)
            require(hotspotFieldCount == 0 || hotspotFieldCount == hotspotKeys.size)
            val item = BookLearningObject(
                objectId = value.getString("objectId"),
                bookId = bookId,
                pageId = value.getString("pageId"),
                domain = LabDomain.valueOf(value.getString("domain")),
                displayName = value.getString("displayName"),
                sourceReference = value.getString("sourceReference"),
                modelId = value.optString("modelId").takeIf { it.isNotBlank() },
                hotspotLeft = if (hotspotFieldCount == 4) value.getDouble("hotspotLeft").toFloat() else null,
                hotspotTop = if (hotspotFieldCount == 4) value.getDouble("hotspotTop").toFloat() else null,
                hotspotWidth = if (hotspotFieldCount == 4) value.getDouble("hotspotWidth").toFloat() else null,
                hotspotHeight = if (hotspotFieldCount == 4) value.getDouble("hotspotHeight").toFloat() else null
            )
            require(item.isValid())
            val list = objects.getOrPut(page) { mutableListOf() }
            require(list.size < MAX_ITEMS_PER_PAGE)
            list += item
        }

        val bindingPages = pages("labBindings")
        require(bindingPages.length() <= BookPageManifestPolicy.MAX_PAGE_OBJECTS)
        for (i in 0 until bindingPages.length()) {
            val value = bindingPages.getJSONObject(i)
            val page = value.getInt("pageIndex")
            require(page in 0 until MAX_PAGES)
            val modes = value.getJSONArray("interactionModes").toStringSet()
            val binding = BookLabBinding(
                objectId = value.getString("objectId"),
                experimentId = value.getString("experimentId"),
                interactionModes = modes.map { BookLabInteractionMode.valueOf(it) }.toSet(),
                safetyClass = BookLabSafetyClass.valueOf(value.getString("safetyClass"))
            )
            require(binding.isValid())
            val pageBindings = bindings.getOrPut(page) { linkedMapOf() }
            require(pageBindings.put(binding.objectId, binding) == null)
        }

        val assetPages = pages("threeDAssets")
        require(assetPages.length() <= BookPageManifestPolicy.MAX_PAGE_ASSETS)
        for (i in 0 until assetPages.length()) {
            val value = assetPages.getJSONObject(i)
            val page = value.getInt("pageIndex")
            require(page in 0 until MAX_PAGES)
            val asset = ThreeDAssetDescriptor(
                assetId = value.getString("assetId"),
                title = value.getString("title"),
                sourceUrl = value.getString("sourceUrl"),
                publisher = value.getString("publisher"),
                format = ThreeDAssetFormat.valueOf(value.getString("format")),
                fileSizeBytes = value.getLong("fileSizeBytes"),
                sha256 = value.optString("sha256").takeIf { it.isNotBlank() },
                rights = ThreeDAssetRights.valueOf(value.getString("rights")),
                verification = ThreeDAssetVerification.valueOf(value.getString("verification")),
                attribution = value.optString("attribution").takeIf { it.isNotBlank() }
            )
            require(asset.isWellFormed() && ThreeDAssetPolicy.canDownload(asset))
            val list = assets.getOrPut(page) { mutableListOf() }
            require(list.size < MAX_ITEMS_PER_PAGE)
            list += asset
        }

        BookInteractiveManifest(
            bookId = bookId,
            pageObjects = objects.mapValues { it.value.toList() },
            pageLabBindings = bindings.mapValues { it.value.toMap() },
            pageAssets = assets.mapValues { it.value.toList() }
        )
    }.getOrNull()

    private fun JSONArray.toStringSet(): Set<String> {
        require(length() in 1..BookLabInteractionMode.values().size)
        return (0 until length()).map { getString(it) }.toSet().also {
            require(it.size == length())
        }
    }
}

/**
 * Decodes a manifest only when its bytes match a digest obtained from trusted
 * catalogue metadata. A digest supplied by the manifest itself is not trusted.
 */
object VerifiedBookInteractiveManifestDecoder {
    fun decode(
        source: String,
        expectedBookId: String,
        trustedSha256: String
    ): BookInteractiveManifest? {
        if (!trustedSha256.matches(Regex("[A-Fa-f0-9]{64}"))) return null
        val actual = ThreeDAssetPolicy.sha256Hex(source.toByteArray(Charsets.UTF_8))
        if (!actual.equals(trustedSha256, ignoreCase = true)) return null
        return BookInteractiveManifestDecoder.decode(source, expectedBookId)
    }
}
