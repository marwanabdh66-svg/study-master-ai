package com.studymaster.ai.data.download

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files

class DownloadFilePolicyTest {
    @Test
    fun studentDataDestinationResolvesUnderPrivateFilesDirectory() {
        val root = Files.createTempDirectory("study-master-download").toFile()
        try {
            val destination = DownloadFilePolicy.resolveDestination(
                root,
                "student-data/profile/books/book/book.pdf"
            )
            assertNotNull(destination)
            assertEquals(
                File(root, "student-data/profile/books/book/book.pdf").canonicalPath,
                destination!!.canonicalPath
            )
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun legacyDestinationResolvesUnderBooksDirectory() {
        val root = Files.createTempDirectory("study-master-download").toFile()
        try {
            val destination = DownloadFilePolicy.resolveDestination(root, "legacy/book.pdf")
            assertNotNull(destination)
            assertEquals(File(root, "books/legacy/book.pdf").canonicalPath, destination!!.canonicalPath)
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun destinationRejectsTraversalAndAbsolutePaths() {
        val root = Files.createTempDirectory("study-master-download").toFile()
        try {
            assertNull(DownloadFilePolicy.resolveDestination(root, "student-data/../../outside.pdf"))
            assertNull(DownloadFilePolicy.resolveDestination(root, "/tmp/outside.pdf"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun recognizesPdfSignatureAndRejectsWrongMimeOrContent() {
        val root = Files.createTempDirectory("study-master-download").toFile()
        val file = File(root, "book.bin")
        try {
            file.writeBytes("%PDF-1.7".toByteArray(Charsets.US_ASCII))
            assertTrue(DownloadFilePolicy.matchesSignature(file, "application/pdf; charset=binary"))
            assertFalse(DownloadFilePolicy.matchesSignature(file, "application/epub+zip"))
            file.writeBytes("not a pdf".toByteArray(Charsets.US_ASCII))
            assertFalse(DownloadFilePolicy.matchesSignature(file, "application/pdf"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun recognizesEpubZipLocalFileHeader() {
        val root = Files.createTempDirectory("study-master-download").toFile()
        val file = File(root, "book.bin")
        try {
            file.writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x14, 0x00))
            assertTrue(DownloadFilePolicy.matchesSignature(file, "application/epub+zip"))
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun rejectsUnknownMimeTypesAndShortFiles() {
        val root = Files.createTempDirectory("study-master-download").toFile()
        val file = File(root, "book.bin")
        try {
            file.writeBytes(byteArrayOf(0x25, 0x50))
            assertFalse(DownloadFilePolicy.matchesSignature(file, "application/pdf"))
            assertFalse(DownloadFilePolicy.matchesSignature(file, "application/octet-stream"))
        } finally {
            root.deleteRecursively()
        }
    }
}
