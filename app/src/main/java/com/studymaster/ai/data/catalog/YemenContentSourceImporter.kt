package com.studymaster.ai.data.catalog

import android.content.Context
import com.studymaster.ai.data.local.ContentSourceEntity
import com.studymaster.ai.data.repository.EducationCatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

/** Installs reviewed source provenance without downloading or rehosting source files. */
class YemenContentSourceImporter(context: Context) {
    private val appContext = context.applicationContext
    private val repository = EducationCatalogRepository(appContext)

    suspend fun installBundledSources(): Int = withContext(Dispatchers.IO) {
        val sources = appContext.assets.open("catalog/yemen-content-sources-v2.json").use { input ->
            val text = input.bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(text)
            require(root.getString("catalogId") == "yemen-content-sources")
            require(root.getLong("version") == 2L)
            val array = root.getJSONArray("sources")
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                val url = item.getString("url")
                require(url.startsWith("https://")) { "Source URL must use HTTPS" }
                ContentSourceEntity(
                    sourceId = item.getString("id"),
                    title = item.getString("title"),
                    canonicalUrl = url,
                    sourceType = item.getString("sourceType"),
                    countryCode = root.getString("countryCode"),
                    accessedAt = item.getString("accessedAt"),
                    rightsStatus = item.optString("rightsStatus", "link_only"),
                    notes = item.optString("notes").takeIf { it.isNotBlank() },
                    catalogVersion = root.getLong("version")
                )
            }
        }
        require(sources.map { it.sourceId }.distinct().size == sources.size) {
            "Duplicate content source identifiers"
        }
        repository.installContentSources(sources)
        sources.size
    }
}
