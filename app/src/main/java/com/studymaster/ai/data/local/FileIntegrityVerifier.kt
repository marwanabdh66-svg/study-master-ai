package com.studymaster.ai.data.local

import java.io.InputStream
import java.security.MessageDigest

/**
 * Verifies downloaded/offline content against a publisher-provided SHA-256.
 * A checksum proves byte integrity only; it does not prove licensing or authenticity.
 */
object FileIntegrityVerifier {
    fun sha256(input: InputStream): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(8192)
        while (true) {
            val count = input.read(buffer)
            if (count < 0) break
            if (count > 0) digest.update(buffer, 0, count)
        }
        return digest.digest().joinToString("") { byte -> "%02x".format(byte) }
    }

    fun matches(input: InputStream, expectedSha256: String): Boolean {
        require(expectedSha256.matches(Regex("[A-Fa-f0-9]{64}"))) {
            "A valid 64-character SHA-256 checksum is required."
        }
        return sha256(input).equals(expectedSha256, ignoreCase = true)
    }
}
