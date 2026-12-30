package com.studymaster.ai.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.zip.CRC32

@RunWith(AndroidJUnit4::class)
class YemenSchoolCatalogInstrumentedTest {
    @Test
    fun versionThreeSchoolRecordsHaveUniqueIdsAndDirectSourceProvenance() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val json = context.assets.open("catalog/yemen-initial-v3.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(json)
        val manifest = root.getJSONObject("manifest")
        val payload = root.getJSONObject("payload")
        assertEquals(3, manifest.getInt("datasetVersion"))

        val sources = manifest.getJSONArray("sources")
        val sourceUrls = (0 until sources.length()).map {
            sources.getJSONObject(it).getString("url")
        }.toSet()

        val institutions = payload.getJSONArray("institutions")
        val ids = mutableSetOf<String>()
        val schools = (0 until institutions.length()).map { institutions.getJSONObject(it) }
            .filter { it.getString("institutionType") == "school" }

        assertEquals(17, schools.size)
        schools.forEach { school ->
            assertTrue(ids.add(school.getString("institutionId")))
            assertEquals(3, school.getInt("catalogVersion"))
            assertEquals("YE", school.getString("countryCode"))
            assertTrue(school.getBoolean("isActive"))
            val source = school.getString("sourceReference")
            assertTrue(source.startsWith("https://"))
            assertTrue(sourceUrls.contains(source))
            assertTrue(school.getString("name").isNotBlank())
            assertTrue(school.getString("governorate").isNotBlank())
            assertTrue(school.getString("district").isNotBlank())
        }

        assertEquals(4, schools.count { it.getString("governorate") == "صنعاء" })
        assertEquals(7, schools.count { it.getString("governorate") == "أمانة العاصمة" })
        assertEquals(6, schools.count { it.getString("governorate") == "عدن" })

        val crc = CRC32().apply {
            update(payload.toString().toByteArray(Charsets.UTF_8))
        }
        val expected = "crc32:" + crc.value.toString(16).padStart(8, '0')
        assertEquals(expected, manifest.getString("payloadChecksum"))
    }
}
