package com.studymaster.ai.data.local

import java.io.ByteArrayInputStream
import java.security.MessageDigest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileIntegrityVerifierTest {
    private fun digest(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray())
            .joinToString("") { "%02x".format(it) }

    @Test fun acceptsMatchingChecksum() {
        val bytes = "licensed study material".toByteArray()
        assertTrue(FileIntegrityVerifier.matches(ByteArrayInputStream(bytes), digest("licensed study material")))
    }

    @Test fun rejectsDifferentChecksum() {
        assertFalse(FileIntegrityVerifier.matches(ByteArrayInputStream("actual".toByteArray()), digest("expected")))
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsMalformedChecksum() {
        FileIntegrityVerifier.matches(ByteArrayInputStream(byteArrayOf(1)), "not-a-checksum")
    }
}
