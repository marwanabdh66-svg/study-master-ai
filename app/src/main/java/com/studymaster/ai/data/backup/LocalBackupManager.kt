package com.studymaster.ai.data.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** User-controlled offline backup using Storage Access Framework; no network service. */
class LocalBackupManager(
    private val context: Context,
    private val closeDatabase: () -> Unit = { StudyDatabase.closeForMaintenance(context) }
) {
    companion object {
        private const val DATABASE_NAME = "study_master_local.db"
        private const val FORMAT_VERSION = 1
        private const val DATABASE_SCHEMA_VERSION = 9
        private const val MAX_ENTRIES = 20_000
        private const val MAX_TOTAL_BYTES = 8L * 1024 * 1024 * 1024
        private const val MANIFEST_NAME = "manifest.json"
    }

    suspend fun exportBackup(destination: Uri): BackupResult = withContext(Dispatchers.IO) {
        val database = context.getDatabasePath(DATABASE_NAME)
        require(database.exists()) { "Student database does not exist yet" }
        closeDatabase()

        val managedRoots = listOf(
            File(context.filesDir, "student-data"),
            File(context.filesDir, "books")
        )
        val sources = mutableListOf<Pair<String, File>>()
        sources += "database/$DATABASE_NAME" to database
        managedRoots.filter { it.exists() }.forEach { root ->
            root.walkTopDown().filter { it.isFile }.forEach { file ->
                sources += file.relativeTo(context.filesDir).invariantSeparatorsPath to file
            }
        }
        require(sources.size <= MAX_ENTRIES) { "Too many files for backup" }

        var totalBytes = 0L
        val entries = sources.map { (path, file) ->
            totalBytes += file.length()
            require(totalBytes <= MAX_TOTAL_BYTES) { "Backup exceeds supported size" }
            FileEntry(path, file.length(), sha256(file))
        }
        val manifest = JSONObject()
            .put("formatVersion", FORMAT_VERSION)
            .put("databaseSchemaVersion", DATABASE_SCHEMA_VERSION)
            .put("createdAtEpochMillis", System.currentTimeMillis())
            .put("entries", JSONArray().also { array ->
                entries.forEach { item ->
                    array.put(JSONObject().put("path", item.path)
                        .put("sizeBytes", item.sizeBytes).put("sha256", item.sha256))
                }
            })

        val temp = File(context.cacheDir, "study-master-backup-" + System.currentTimeMillis() + ".zip")
        try {
            ZipOutputStream(FileOutputStream(temp).buffered()).use { zip ->
                sources.forEach { (path, file) ->
                    zip.putNextEntry(ZipEntry(path))
                    FileInputStream(file).buffered().use { it.copyTo(zip) }
                    zip.closeEntry()
                }
                zip.putNextEntry(ZipEntry(MANIFEST_NAME))
                zip.write(manifest.toString().toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
            context.contentResolver.openOutputStream(destination, "wt")?.use { output ->
                temp.inputStream().buffered().use { it.copyTo(output) }
            } ?: error("Could not open backup destination")
            BackupResult(entries.size, totalBytes)
        } finally {
            temp.delete()
        }
    }

    suspend fun restoreBackup(source: Uri): BackupResult = withContext(Dispatchers.IO) {
        val restoreRoot = File(context.cacheDir, "restore-" + System.currentTimeMillis())
        check(restoreRoot.mkdirs()) { "Could not create restore staging directory" }
        val extracted = linkedMapOf<String, File>()
        var manifest: JSONObject? = null
        var totalBytes = 0L
        try {
            val input = context.contentResolver.openInputStream(source) ?: error("Could not open backup")
            ZipInputStream(input.buffered()).use { zip ->
                var count = 0
                while (true) {
                    val entry = zip.nextEntry ?: break
                    count++
                    require(count <= MAX_ENTRIES + 1) { "Backup contains too many entries" }
                    require(!entry.isDirectory) { "Directory entries are not supported" }
                    val name = entry.name
                    require(isAllowedArchivePath(name)) { "Backup contains an unsafe path" }
                    require(name !in extracted && (name != MANIFEST_NAME || manifest == null)) {
                        "Backup contains duplicate entries"
                    }
                    if (name == MANIFEST_NAME) {
                        manifest = JSONObject(String(zip.readBytesBounded(2 * 1024 * 1024), Charsets.UTF_8))
                    } else {
                        val output = File(restoreRoot, name)
                        check(output.parentFile?.mkdirs() != false)
                        output.outputStream().buffered().use { stream ->
                            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                            while (true) {
                                val read = zip.read(buffer)
                                if (read < 0) break
                                totalBytes += read
                                require(totalBytes <= MAX_TOTAL_BYTES) { "Backup exceeds supported size" }
                                stream.write(buffer, 0, read)
                            }
                        }
                        extracted[name] = output
                    }
                    zip.closeEntry()
                }
            }

            val parsed = requireNotNull(manifest) { "Backup manifest is missing" }
            require(parsed.getInt("formatVersion") == FORMAT_VERSION) { "Unsupported backup format" }
            require(parsed.getInt("databaseSchemaVersion") <= DATABASE_SCHEMA_VERSION) {
                "Backup was created by a newer app version"
            }
            require("database/$DATABASE_NAME" in extracted) { "Student database is missing" }
            val expected = parsed.getJSONArray("entries")
            require(expected.length() == extracted.size) { "Backup file list does not match manifest" }
            for (index in 0 until expected.length()) {
                val item = expected.getJSONObject(index)
                val path = item.getString("path")
                val file = extracted[path] ?: error("Backup file is missing: $path")
                require(file.length() == item.getLong("sizeBytes")) { "Backup file size mismatch" }
                require(sha256(file).equals(item.getString("sha256"), ignoreCase = true)) {
                    "Backup checksum mismatch: $path"
                }
            }

            val databaseSource = extracted.getValue("database/$DATABASE_NAME")
            val declaredSchemaVersion = parsed.getInt("databaseSchemaVersion")
            SQLiteDatabase.openDatabase(
                databaseSource.absolutePath,
                null,
                SQLiteDatabase.OPEN_READONLY
            ).use { candidate ->
                require(candidate.version == declaredSchemaVersion) {
                    "Backup database schema version does not match its manifest"
                }
                candidate.rawQuery("PRAGMA integrity_check", null).use { cursor ->
                    require(cursor.moveToFirst() && cursor.getString(0) == "ok") {
                        "Backup database failed integrity validation"
                    }
                }
            }
            val managedFiles = extracted.filterKeys {
                it.startsWith("student-data/") || it.startsWith("books/")
            }
            val liveDatabase = context.getDatabasePath(DATABASE_NAME)
            val liveStudentFiles = File(context.filesDir, "student-data")
            val liveBooks = File(context.filesDir, "books")
            val rollback = File(context.cacheDir, "restore-rollback-" + System.currentTimeMillis())
            check(rollback.mkdirs())
            closeDatabase()
            val oldDatabase = File(rollback, DATABASE_NAME)
            val oldStudentFiles = File(rollback, "student-data")
            val oldBooks = File(rollback, "books")
            var databaseMoved = false
            var studentFilesMoved = false
            var booksMoved = false
            try {
                if (liveDatabase.exists()) {
                    check(liveDatabase.renameTo(oldDatabase)) { "Could not preserve current database" }
                    databaseMoved = true
                }
                File(liveDatabase.parentFile, "$DATABASE_NAME-wal").delete()
                File(liveDatabase.parentFile, "$DATABASE_NAME-shm").delete()
                if (liveStudentFiles.exists()) {
                    check(liveStudentFiles.renameTo(oldStudentFiles)) { "Could not preserve student files" }
                    studentFilesMoved = true
                }
                if (liveBooks.exists()) {
                    check(liveBooks.renameTo(oldBooks)) { "Could not preserve downloaded books" }
                    booksMoved = true
                }
                check(liveDatabase.parentFile?.mkdirs() != false)
                databaseSource.copyTo(liveDatabase, overwrite = true)
                managedFiles.forEach { (path, file) ->
                    val root = if (path.startsWith("student-data/")) liveStudentFiles else liveBooks
                    val relative = if (path.startsWith("student-data/")) {
                        path.removePrefix("student-data/")
                    } else {
                        path.removePrefix("books/")
                    }
                    val target = safeChild(root, relative)
                    check(target.parentFile?.mkdirs() != false)
                    file.copyTo(target, overwrite = true)
                }
                BackupResult(extracted.size, totalBytes)
            } catch (failure: Throwable) {
                liveDatabase.delete()
                if (databaseMoved) oldDatabase.renameTo(liveDatabase)
                liveStudentFiles.deleteRecursively()
                liveBooks.deleteRecursively()
                if (studentFilesMoved) oldStudentFiles.renameTo(liveStudentFiles)
                if (booksMoved) oldBooks.renameTo(liveBooks)
                throw failure
            } finally {
                rollback.deleteRecursively()
            }
        } finally {
            restoreRoot.deleteRecursively()
        }
    }

    private fun isAllowedArchivePath(path: String): Boolean =
        BackupArchivePathPolicy.isAllowed(path, DATABASE_NAME, MANIFEST_NAME)

    private fun safeChild(root: File, relative: String): File =
        BackupArchivePathPolicy.resolveChild(root, relative)

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun ZipInputStream.readBytesBounded(maxBytes: Int): ByteArray {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        while (true) {
            val read = read(buffer)
            if (read < 0) break
            require(output.size() + read <= maxBytes) { "Backup manifest is too large" }
            output.write(buffer, 0, read)
        }
        return output.toByteArray()
    }

    private data class FileEntry(val path: String, val sizeBytes: Long, val sha256: String)
}

data class BackupResult(val fileCount: Int, val totalBytes: Long)


/** Centralized archive path policy so traversal protection can be unit-tested without Android. */
internal object BackupArchivePathPolicy {
    fun isAllowed(path: String, databaseName: String, manifestName: String): Boolean {
        if (path.isBlank() || path.startsWith("/") || '\\' in path) return false
        val parts = path.split('/')
        if (parts.any { it.isBlank() || it == "." || it == ".." }) return false
        return path == manifestName ||
            path == "database/$databaseName" ||
            path.startsWith("student-data/") ||
            path.startsWith("books/")
    }

    fun resolveChild(root: File, relative: String): File {
        require(relative.isNotBlank() && '\\' !in relative)
        val canonicalRoot = root.canonicalFile
        val child = File(canonicalRoot, relative).canonicalFile
        require(child.path.startsWith(canonicalRoot.path + File.separator)) { "Unsafe restore path" }
        return child
    }
}
