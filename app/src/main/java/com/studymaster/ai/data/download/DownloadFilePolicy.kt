package com.studymaster.ai.data.download

import java.io.File

/**
 * Shared, platform-light validation for private download destinations and
 * the container signatures of supported offline book formats.
 */
internal object DownloadFilePolicy {
    fun resolveDestination(filesDir: File, relativePath: String): File? {
        if (relativePath.isBlank() || File(relativePath).isAbsolute ||
            relativePath.contains('\\\\') ||
            relativePath.split('/').any { it == ".." || it.isBlank() }
        ) return null

        val usesStudentStorage = relativePath.startsWith("student-data/")
        val root = if (usesStudentStorage) filesDir else File(filesDir, "books")
        val target = File(root, relativePath).canonicalFile
        val canonicalRoot = root.canonicalFile
        return target.takeIf {
            it.path.startsWith(canonicalRoot.path + File.separator)
        }
    }

    fun matchesSignature(file: File, mimeType: String?): Boolean {
        if (!file.isFile) return false
        val normalizedMime = mimeType
            ?.substringBefore(';')
            ?.trim()
            ?.lowercase()
            ?: return false

        val expected = when (normalizedMime) {
            "application/pdf" -> byteArrayOf(0x25, 0x50, 0x44, 0x46, 0x2D)
            "application/epub+zip" -> byteArrayOf(0x50, 0x4B, 0x03, 0x04)
            else -> return false
        }

        return file.inputStream().buffered().use { input ->
            val actual = ByteArray(expected.size)
            var offset = 0
            while (offset < actual.size) {
                val count = input.read(actual, offset, actual.size - offset)
                if (count < 0) return@use false
                offset += count
            }
            actual.contentEquals(expected)
        }
    }
}
