package com.studymaster.ai.data.local

import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DownloadedResourceValidationTest {
    @Test
    fun acceptsPdfWithValidSignature() {
        withTempFile(byteArrayOf(0x25, 0x50, 0x44, 0x46, 0x2D, 0x31)) { file ->
            DownloadedResourceValidation.requireValid(file, "pdf")
            assertTrue(file.length() > 0L)
        }
    }

    @Test
    fun rejectsHtmlErrorPageNamedPdf() {
        withTempFile("<!doctype html><title>Not found</title>".toByteArray()) { file ->
            assertThrows(IllegalArgumentException::class.java) {
                DownloadedResourceValidation.requireValid(file, "pdf")
            }
        }
    }

    @Test
    fun rejectsTransferShorterThanDeclaredContentLength() {
        assertThrows(IllegalArgumentException::class.java) {
            DownloadedResourceValidation.requireExpectedLength(1024L, 768L)
        }
    }

    @Test
    fun acceptsUnknownContentLengthWhenBytesWereReceived() {
        DownloadedResourceValidation.requireExpectedLength(-1L, 12L)
    }

    @Test
    fun acceptsTransferMatchingDeclaredContentLength() {
        DownloadedResourceValidation.requireExpectedLength(12L, 12L)
    }

    @Test
    fun rejectsEmptyFilesForEveryExtension() {
        withTempFile(byteArrayOf()) { file ->
            assertThrows(IllegalArgumentException::class.java) {
                DownloadedResourceValidation.requireValid(file, "bin")
            }
        }
    }

    @Test
    fun permitsNonEmptyNonPdfResourcesWithoutPdfHeader() {
        withTempFile("model-data".toByteArray()) { file ->
            DownloadedResourceValidation.requireValid(file, "obj")
        }
    }

    private fun withTempFile(bytes: ByteArray, block: (File) -> Unit) {
        val file = File.createTempFile("study-resource-validation", ".tmp")
        try {
            file.writeBytes(bytes)
            block(file)
        } finally {
            file.delete()
        }
    }
}
