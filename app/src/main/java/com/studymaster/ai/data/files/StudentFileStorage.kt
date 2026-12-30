package com.studymaster.ai.data.files

import android.content.Context
import java.io.File
import java.io.IOException
import java.security.MessageDigest

/**
 * Owns app-private student files. Callers use relative paths, never raw absolute paths.
 * Files are written to staging and moved into place only after validation.
 */
class StudentFileStorage(context: Context) {
    private val root = File(context.applicationContext.filesDir, "student-data")
    private val staging = File(context.applicationContext.filesDir, "staging")

    init {
        check(root.mkdirs() || root.isDirectory) { "Cannot create student data directory" }
        check(staging.mkdirs() || staging.isDirectory) { "Cannot create staging directory" }
    }

    fun studentDirectory(studentId: String): File =
        safeChild(root, validateId(studentId))

    fun createStudentDirectories(studentId: String) {
        val base = studentDirectory(studentId)
        listOf("profile", "attachments", "books").forEach { name ->
            val directory = safeChild(base, name)
            check(directory.mkdirs() || directory.isDirectory) {
                "Cannot create student directory"
            }
        }
    }

    fun createStagedFile(studentId: String, logicalName: String): Pair<File, String> {
        validateId(studentId)
        val safeName = validateId(logicalName)
        val directory = safeChild(staging, studentId)
        check(directory.mkdirs() || directory.isDirectory)
        val file = File(directory, "$safeName.part")
        return file to "student-data/$studentId/attachments/$safeName"
    }

    fun commitStagedFile(stagedFile: File, relativePath: String, expectedSha256: String? = null): File {
        require(stagedFile.isFile && stagedFile.canonicalPath.startsWith(staging.canonicalPath + File.separator)) {
            "Staged file is outside the staging directory"
        }
        val destination = resolve(relativePath)
        if (expectedSha256 != null) {
            require(sha256(stagedFile).equals(expectedSha256, ignoreCase = true)) {
                "File checksum mismatch"
            }
        }
        check(destination.parentFile?.mkdirs() != false)
        val temporary = File(destination.parentFile, destination.name + ".installing")
        stagedFile.copyTo(temporary, overwrite = true)
        if (!temporary.renameTo(destination)) {
            temporary.delete()
            throw IOException("Could not atomically install managed file")
        }
        stagedFile.delete()
        return destination
    }

    fun resolve(relativePath: String): File {
        require(relativePath.isNotBlank() && !relativePath.startsWith("/") && '\\' !in relativePath)
        val segments = relativePath.split('/')
        require(segments.none { it.isBlank() || it == "." || it == ".." })
        val file = segments.fold(root.parentFile!!) { current, segment -> File(current, segment) }
        val canonical = file.canonicalFile
        val allowedRoot = root.canonicalFile
        require(canonical.path == allowedRoot.path || canonical.path.startsWith(allowedRoot.path + File.separator)) {
            "Managed path escapes student storage"
        }
        return canonical
    }

    fun deleteStudent(studentId: String): Boolean {
        val directory = studentDirectory(studentId)
        return !directory.exists() || directory.deleteRecursively()
    }

    fun rootDirectory(): File = root

    fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun safeChild(parent: File, child: String): File {
        val result = File(parent, child).canonicalFile
        val base = parent.canonicalFile
        require(result.path.startsWith(base.path + File.separator))
        return result
    }

    private fun validateId(value: String): String {
        require(value.matches(Regex("[A-Za-z0-9_-]{1,100}"))) { "Invalid storage identifier" }
        return value
    }
}
