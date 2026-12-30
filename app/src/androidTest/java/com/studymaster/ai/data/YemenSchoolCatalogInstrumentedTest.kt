package com.studymaster.ai.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.zip.CRC32

@RunWith(AndroidJUnit4::class)
class YemenSchoolCatalogInstrumentedTest {
    @Test
    fun versionNineSchoolRecordsHaveUniqueIdsAndDatedSourceProvenance() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val json = context.assets.open("catalog/yemen-initial-v9.json")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val root = JSONObject(json)
        val manifest = root.getJSONObject("manifest")
        val payload = root.getJSONObject("payload")
        assertEquals(9, manifest.getInt("datasetVersion"))
        assertEquals(9, manifest.getInt("minSchemaVersion"))
        assertEquals(9, manifest.getInt("maxSchemaVersion"))

        val sources = manifest.getJSONArray("sources")
        val sourceById = (0 until sources.length()).associate {
            val source = sources.getJSONObject(it)
            source.getString("id") to source
        }

        val institutions = payload.getJSONArray("institutions")
        val ids = mutableSetOf<String>()
        val schools = (0 until institutions.length()).map { institutions.getJSONObject(it) }
            .filter { it.getString("institutionType") == "school" }

        assertEquals(106, schools.size)
        schools.forEach { school ->
            assertTrue(ids.add(school.getString("institutionId")))
            assertEquals(9, school.getInt("catalogVersion"))
            assertEquals("YE", school.getString("countryCode"))
            assertTrue(school.getBoolean("isActive"))
            val sourceId = school.getString("sourceId")
            val source = sourceById[sourceId]
            assertTrue(source != null)
            assertEquals(school.getString("sourceReference"), source!!.getString("url"))
            assertEquals(school.getString("sourcePublishedAt"), source.getString("publishedAt"))
            assertTrue(school.getString("sourcePublishedAt").matches(Regex("\\d{4}-\\d{2}(-\\d{2})?")))
            assertTrue(school.getString("sourceReference").startsWith("https://"))
            assertTrue(school.getString("name").isNotBlank())
            assertTrue(school.getString("governorate").isNotBlank())
            assertTrue(school.getString("district").isNotBlank())
        }

        assertEquals(4, schools.count { it.getString("governorate") == "صنعاء" })
        assertEquals(14, schools.count { it.getString("governorate") == "أمانة العاصمة" })
        assertEquals(9, schools.count { it.getString("governorate") == "عدن" })
        assertEquals(4, schools.count { it.getString("governorate") == "الضالع" })
        assertEquals(1, schools.count { it.getString("governorate") == "لحج" })
        assertEquals(7, schools.count { it.getString("governorate") == "حضرموت" })
        assertEquals(8, schools.count { it.getString("governorate") == "تعز" })
        assertEquals(7, schools.count { it.getString("governorate") == "ذمار" })
        assertEquals(5, schools.count { it.getString("governorate") == "الحديدة" })
        assertEquals(6, schools.count { it.getString("governorate") == "إب" })
        assertEquals(2, schools.count { it.getString("governorate") == "شبوة" })
        assertEquals(11, schools.count { it.getString("governorate") == "أبين" })
        assertEquals(8, schools.count { it.getString("governorate") == "المهرة" })
        assertEquals(5, schools.count { it.getString("governorate") == "مأرب" })
        assertEquals(3, schools.count { it.getString("governorate") == "المحويت" })
        assertEquals(2, schools.count { it.getString("governorate") == "ريمة" })
        assertEquals(2, schools.count { it.getString("governorate") == "صعدة" })
        assertEquals(13, schools.count { it.getString("governorate") == "مأرب" })

        val crc = CRC32().apply {
            update(payload.toString().toByteArray(Charsets.UTF_8))
        }
        val expected = "crc32:" + crc.value.toString(16).padStart(8, '0')
        assertEquals(expected, manifest.getString("payloadChecksum"))
    }
}
