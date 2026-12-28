package com.studymaster.ai.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.File

class ResourceDownloadIntegrityTest {
    @Test
    fun computesStandardSha256ForDownloadedFile() {
        val file = File.createTempFile("study-master", ".bin")
        try {
            file.writeText("abc")
            assertEquals(
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                DownloadedResourceValidation.sha256Hex(file)
            )
        } finally {
            file.delete()
        }
    }

    @Test
    fun rejectsContentThatDoesNotMatchTrustedCatalogueDigest() {
        val file = File.createTempFile("study-master", ".bin")
        try {
            file.writeText("actual content")
            assertThrows(IllegalArgumentException::class.java) {
                DownloadedResourceValidation.requireValid(file, "bin", "0".repeat(64))
            }
        } finally {
            file.delete()
        }
    }

    @Test
    fun rejectsMalformedTrustedDigest() {
        val file = File.createTempFile("study-master", ".bin")
        try {
            file.writeText("abc")
            assertThrows(IllegalArgumentException::class.java) {
                DownloadedResourceValidation.requireValid(file, "bin", "not-a-sha256")
            }
        } finally {
            file.delete()
        }
    }
}
