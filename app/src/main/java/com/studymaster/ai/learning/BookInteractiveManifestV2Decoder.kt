package com.studymaster.ai.learning

import org.json.JSONArray
import org.json.JSONObject

/**
 * Decoder for the authoring schema used by book_manifest.json.
 *
 * Page numbers in this external format are 1-based. The reader's internal
 * page maps remain 0-based so existing PDF navigation and saved progress stay
 * backward compatible.
 */
object BookInteractiveManifestV2Decoder {
    private const val MAX_SOURCE_CHARS = 2_000_000
    private const val MAX_PAGES = 100_000
    private const val MAX_HOTSPOTS = 20_000
    private const val MAX_HOTSPOTS_PER_PAGE = 2_000

    fun decode(source: String, expectedBookId: String): BookInteractiveManifest? = runCatching {
        require(source.length in 2..MAX_SOURCE_CHARS)
        require(expectedBookId.isNotBlank() && expectedBookId.length <= 160)
        val root = JSONObject(source)
        require(root.optInt("schemaVersion", -1) == 2)
        val book = root.getJSONObject("book")
        val bookId = book.getString("id")
        require(bookId == expectedBookId && bookId.matches(Regex("[A-Za-z0-9_-]{2,160}")))

        val title = book.getString("title").trim()
        val stage = book.optString("stage").trim()
        val grade = book.optString("grade").trim()
        val specialization = book.optString("specialization").trim()
        val version = book.getString("version").trim()
        require(title.isNotBlank() && title.length <= 240)
        require(stage.length <= 120 && grade.length <= 120)
        require(specialization.length <= 160 && version.isNotBlank() && version.length <= 80)

        val pages = root.getJSONArray("pages")
        require(pages.length() in 1..MAX_PAGES)
        val pageObjects = linkedMapOf<Int, MutableList<BookLearningObject>>()
        val pageAssets = linkedMapOf<Int, MutableList<ThreeDAssetDescriptor>>()
        val pageTranslations = linkedMapOf<Int, MutableList<PdfPageTextTranslation>>()
        var translationRegionCount = 0
        val seenPageNumbers = mutableSetOf<Int>()
        var hotspotCount = 0
        val seenAssetIds = mutableSetOf<String>()

        for (pageIndexInManifest in 0 until pages.length()) {
            val page = pages.getJSONObject(pageIndexInManifest)
            val pageNumber = page.getInt("page_number")
            require(pageNumber in 1..MAX_PAGES && seenPageNumbers.add(pageNumber))
            val pageIndex = pageNumber - 1
            val translations = page.optJSONArray("translations") ?: JSONArray()
            require(translations.length() <= 1_000)
            translationRegionCount += translations.length()
            require(translationRegionCount <= 20_000)
            for (translationIndex in 0 until translations.length()) {
                val translation = translations.getJSONObject(translationIndex)
                val bbox = translation.getJSONObject("bbox")
                val region = PdfPageTextTranslation(
                    sourceText = translation.getString("source_text"),
                    translatedText = translation.getString("translated_text"),
                    left = bbox.getDouble("x").toFloat(),
                    top = bbox.getDouble("y").toFloat(),
                    width = bbox.getDouble("width").toFloat(),
                    height = bbox.getDouble("height").toFloat()
                )
                require(region.isValid())
                val regions = pageTranslations.getOrPut(pageIndex) { mutableListOf() }
                require(regions.none { it.sourceText == region.sourceText })
                regions += region
            }

            val hotspots = page.optJSONArray("hotspots") ?: JSONArray()
            require(hotspots.length() <= MAX_HOTSPOTS_PER_PAGE)
            hotspotCount += hotspots.length()
            require(hotspotCount <= MAX_HOTSPOTS)

            for (hotspotIndex in 0 until hotspots.length()) {
                val hotspot = hotspots.getJSONObject(hotspotIndex)
                val id = hotspot.getString("id")
                val label = hotspot.getString("label_ar").trim()
                val description = hotspot.optString("description_ar").trim()
                val sourceReference = hotspot.optString("source_reference")
                    .takeIf { it.isNotBlank() }
                    ?: root.optString("source_reference")
                require(sourceReference.length <= 2_048)
                require(isHttpsReference(sourceReference))

                val bbox = hotspot.getJSONObject("bbox")
                val x = bbox.getDouble("x").toFloat()
                val y = bbox.getDouble("y").toFloat()
                val width = bbox.getDouble("width").toFloat()
                val height = bbox.getDouble("height").toFloat()
                require(listOf(x, y, width, height).all(Float::isFinite))
                require(x >= 0f && y >= 0f && width > 0f && height > 0f)
                require(x + width <= 1f && y + height <= 1f)

                val model = hotspot.optJSONObject("model")
                val transform = hotspot.optJSONObject("default_transform")
                val rotation = transform?.optJSONObject("rotation")
                val rotationX = rotation?.optDouble("x", -20.0)?.toFloat()?.let { Math.toRadians(it.toDouble()).toFloat() } ?: -0.35f
                val rotationY = rotation?.optDouble("y", 32.0)?.toFloat()?.let { Math.toRadians(it.toDouble()).toFloat() } ?: 0.55f
                val rotationZ = rotation?.optDouble("z", 0.0)?.toFloat()?.let { Math.toRadians(it.toDouble()).toFloat() } ?: 0f
                val zoom = transform?.optDouble("zoom", 1.0)?.toFloat() ?: 1f

                val assetId = model?.optString("asset_id")?.takeIf { it.isNotBlank() }
                if (model != null) {
                    val modelUrl = model.optString("model_url").takeIf { it.isNotBlank() }.orEmpty()
                    val localAsset = model.optString("local_asset").takeIf { it.isNotBlank() }
                    require(modelUrl.isNotBlank() || localAsset != null)
                    // local_asset is resolved only inside the current student's private
                    // package directory; the downloader verifies its size and digest.
                    if (localAsset != null) {
                        require(!localAsset.startsWith("/") && !localAsset.contains('\\') &&
                            localAsset.split('/').none { it == ".." || it.isBlank() })
                    }
                    val descriptor = ThreeDAssetDescriptor(
                        assetId = assetId ?: error("model.asset_id is required"),
                        title = model.optString("title").ifBlank { label },
                        sourceUrl = modelUrl,
                        publisher = model.getString("publisher"),
                        format = ThreeDAssetFormat.valueOf(model.getString("format").uppercase()),
                        fileSizeBytes = model.getLong("file_size_bytes"),
                        sha256 = model.getString("sha256"),
                        rights = ThreeDAssetRights.valueOf(model.getString("rights").uppercase()),
                        verification = ThreeDAssetVerification.valueOf(model.getString("verification").uppercase()),
                        attribution = model.optString("attribution").takeIf { it.isNotBlank() },
                        localAssetPath = localAsset
                    )
                    require(descriptor.isWellFormed() && ThreeDAssetPolicy.canDownload(descriptor))
                    require(seenAssetIds.add(descriptor.assetId))
                    val assets = pageAssets.getOrPut(pageIndex) { mutableListOf() }
                    require(assets.none { it.assetId == descriptor.assetId })
                    assets += descriptor
                }

                val domain = hotspot.optString("domain", "GENERAL_SCIENCE")
                    .ifBlank { "GENERAL_SCIENCE" }.uppercase()
                val item = BookLearningObject(
                    objectId = id,
                    bookId = bookId,
                    pageId = "page-$pageNumber",
                    domain = LabDomain.valueOf(domain),
                    displayName = label,
                    sourceReference = sourceReference,
                    modelId = assetId,
                    hotspotLeft = x,
                    hotspotTop = y,
                    hotspotWidth = width,
                    hotspotHeight = height,
                    descriptionAr = description,
                    initialRotationX = rotationX,
                    initialRotationY = rotationY,
                    initialRotationZ = rotationZ,
                    initialZoom = zoom
                )
                require(item.isValid())
                val objects = pageObjects.getOrPut(pageIndex) { mutableListOf() }
                require(objects.none { it.objectId == item.objectId })
                objects += item
            }
        }

        BookInteractiveManifest(
            bookId = bookId,
            pageObjects = pageObjects.mapValues { it.value.toList() },
            pageLabBindings = emptyMap(),
            pageAssets = pageAssets.mapValues { it.value.toList() },
            pageTranslations = pageTranslations.mapValues { it.value.toList() },
            title = title,
            academicStage = stage,
            grade = grade,
            specialization = specialization,
            version = version,
            declaredPageNumbers = seenPageNumbers.toSet()
        )
    }.getOrNull()

    private fun isHttpsReference(value: String): Boolean = runCatching {
        val uri = java.net.URI(value)
        uri.scheme.equals("https", true) && !uri.host.isNullOrBlank() &&
            uri.userInfo == null && uri.fragment == null && uri.port in listOf(-1, 443)
    }.getOrDefault(false)
}
