package com.studymaster.ai.data

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.zip.CRC32

@RunWith(AndroidJUnit4::class)
class ActiveCatalogChecksumInstrumentedTest {
    @Test
    fun activeSchoolCatalogChecksumMatchesAndroidRuntimeCanonicalization() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val root = context.assets.open("catalog/yemen-initial-v44.json")
            .bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
        val manifest = root.getJSONObject("manifest")
        val payload = root.getJSONObject("payload")
        val bytes = canonicalJson(payload).toByteArray(Charsets.UTF_8)
        val crc = CRC32().apply { update(bytes) }
        val actual = "crc32:" + crc.value.toString(16).padStart(8, '0')
        assertEquals("Active catalog checksum mismatch; runtime computed $actual", manifest.getString("payloadChecksum"), actual)
    }

    private fun canonicalJson(value: Any?): String = when {
        value == JSONObject.NULL -> "null"
        value is JSONObject -> value.keys().asSequence().toList().sorted().joinToString(
            separator = ",", prefix = "{", postfix = "}"
        ) { key -> JSONObject.quote(key) + ":" + canonicalJson(value.get(key)) }
        value is JSONArray -> (0 until value.length()).joinToString(
            separator = ",", prefix = "[", postfix = "]"
        ) { index -> canonicalJson(value.get(index)) }
        value is String -> JSONObject.quote(value)
        value is Number -> value.toString()
        value is Boolean -> value.toString()
        else -> error("Unsupported catalog JSON value")
    }
}
