package com.studymaster.ai.data.download

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.studymaster.ai.data.local.DownloadTaskEntity
import com.studymaster.ai.data.local.StudyDatabase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Resumable, app-private downloader. A file is made available offline only
 * after its actual byte count, response MIME type and SHA-256 match catalog data.
 */
class BookDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val taskId = inputData.getString(KEY_TASK_ID) ?: return@withContext Result.failure()
        val db = StudyDatabase.getInstance(applicationContext)
        val tasks = db.downloadTaskDao()
        val task = tasks.getTask(taskId) ?: return@withContext Result.success()
        var destination: File? = null

        try {
            val catalogBook = db.educationCatalogDao().getCatalogBook(task.bookId)
                ?: return@withContext fail(task, db)
            if (catalogBook.downloadUrl != task.sourceUrl ||
                catalogBook.downloadVerifiedAt.isNullOrBlank() ||
                catalogBook.expectedSha256?.matches(SHA256_PATTERN) != true ||
                (catalogBook.expectedSizeBytes ?: 0L) <= 0L ||
                catalogBook.downloadMimeType
                    ?.substringBefore(';')
                    ?.trim()
                    ?.lowercase()
                    ?.let { it in ALLOWED_MIME_TYPES } != true
            ) return@withContext fail(task, db)

            destination = resolvePrivateDestination(task.destinationPath)
                ?: return@withContext fail(task, db)
            destination.parentFile?.mkdirs()

            val partialLength = if (destination.exists()) destination.length() else 0L
            if (partialLength > catalogBook.expectedSizeBytes!!) {
                destination.delete()
            }
            val usablePartial = if (destination.exists()) destination.length() else 0L
            val hasValidator = !task.etag.isNullOrBlank() || !task.lastModified.isNullOrBlank()
            val requestedOffset = if (usablePartial > 0L && hasValidator) usablePartial else 0L
            val connection = openConnection(task, requestedOffset)
            try {
                val code = connection.responseCode
                if (connection.url.protocol != "https") return@withContext fail(task, db)

                if (code == 416) {
                    val total = parseTotal(connection.getHeaderField("Content-Range"))
                    if (total == usablePartial && usablePartial > 0L &&
                        verifyDownloadedFile(destination, catalogBook.expectedSizeBytes, catalogBook.expectedSha256, catalogBook.downloadMimeType)
                    ) {
                        complete(task, destination, connection, db)
                        return@withContext Result.success()
                    }
                    return@withContext fail(task, db)
                }

                if (code !in listOf(HttpURLConnection.HTTP_OK, HttpURLConnection.HTTP_PARTIAL)) {
                    val retryable = code == 408 || code == 429 || code >= 500
                    tasks.updateProgress(
                        task.taskId, usablePartial, task.totalBytes,
                        task.etag, task.lastModified,
                        if (retryable) "queued" else "failed"
                    )
                    return@withContext if (retryable) Result.retry() else Result.failure()
                }

                val responseMime = connection.contentType?.substringBefore(';')?.trim()?.lowercase()
                val catalogMime = catalogBook.downloadMimeType
                    ?.substringBefore(';')
                    ?.trim()
                    ?.lowercase()
                if (responseMime != catalogMime) {
                    return@withContext fail(task, db)
                }

                val append = code == HttpURLConnection.HTTP_PARTIAL && requestedOffset > 0L
                if (append) {
                    val range = connection.getHeaderField("Content-Range")
                    if (!range.orEmpty().startsWith("bytes $requestedOffset-")) {
                        return@withContext fail(task, db)
                    }
                }

                val startBytes = if (append) requestedOffset else 0L
                val responseLength = connection.getHeaderFieldLong("Content-Length", -1L)
                val totalBytes = if (code == HttpURLConnection.HTTP_PARTIAL) {
                    parseTotal(connection.getHeaderField("Content-Range"))
                } else if (responseLength >= 0L) responseLength else null

                if (totalBytes != null && totalBytes != catalogBook.expectedSizeBytes) {
                    return@withContext fail(task, db)
                }
                if (responseLength >= 0L && startBytes + responseLength > catalogBook.expectedSizeBytes) {
                    return@withContext fail(task, db)
                }

                tasks.updateProgress(
                    task.taskId, startBytes, catalogBook.expectedSizeBytes,
                    connection.getHeaderField("ETag") ?: task.etag,
                    connection.getHeaderField("Last-Modified") ?: task.lastModified,
                    "downloading"
                )

                connection.inputStream.use { input ->
                    RandomAccessFile(destination, "rw").use { output ->
                        if (!append) output.setLength(0L) else output.seek(startBytes)
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var downloaded = startBytes
                        var lastPersisted = downloaded
                        while (true) {
                            if (isStopped) {
                                tasks.updateProgress(
                                    task.taskId, downloaded, catalogBook.expectedSizeBytes,
                                    connection.getHeaderField("ETag") ?: task.etag,
                                    connection.getHeaderField("Last-Modified") ?: task.lastModified,
                                    "paused"
                                )
                                return@withContext Result.success()
                            }
                            val count = input.read(buffer)
                            if (count < 0) break
                            if (downloaded + count > catalogBook.expectedSizeBytes) {
                                output.setLength(0L)
                                return@withContext fail(task, db)
                            }
                            output.write(buffer, 0, count)
                            downloaded += count
                            if (downloaded - lastPersisted >= PROGRESS_STEP_BYTES) {
                                tasks.updateProgress(
                                    task.taskId, downloaded, catalogBook.expectedSizeBytes,
                                    connection.getHeaderField("ETag") ?: task.etag,
                                    connection.getHeaderField("Last-Modified") ?: task.lastModified,
                                    "downloading"
                                )
                                lastPersisted = downloaded
                            }
                        }
                        output.fd.sync()
                        if (downloaded != catalogBook.expectedSizeBytes) {
                            tasks.updateProgress(
                                task.taskId, downloaded, catalogBook.expectedSizeBytes,
                                connection.getHeaderField("ETag") ?: task.etag,
                                connection.getHeaderField("Last-Modified") ?: task.lastModified,
                                "queued"
                            )
                            return@withContext Result.retry()
                        }
                    }
                }

                if (!verifyDownloadedFile(destination, catalogBook.expectedSizeBytes, catalogBook.expectedSha256, catalogBook.downloadMimeType)) {
                    destination.delete()
                    return@withContext fail(task, db)
                }

                complete(task, destination, connection, db)
                Result.success()
            } finally {
                connection.disconnect()
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            val latest = tasks.getTask(taskId) ?: task
            val current = destination ?: destinationFileOrNull(latest.destinationPath)
            val bytes = current?.takeIf { it.exists() }?.length() ?: 0L
            tasks.updateProgress(
                task.taskId, bytes, latest.totalBytes, latest.etag, latest.lastModified, "queued"
            )
            if (runAttemptCount < MAX_RETRIES) Result.retry() else Result.failure()
        }
    }

    private fun openConnection(task: DownloadTaskEntity, offset: Long): HttpURLConnection {
        require(task.sourceUrl.startsWith("https://", ignoreCase = true)) {
            "Book sources must use HTTPS"
        }
        var url = URL(task.sourceUrl)
        var redirects = 0
        while (redirects <= MAX_REDIRECTS) {
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = CONNECT_TIMEOUT_MS
                readTimeout = READ_TIMEOUT_MS
                instanceFollowRedirects = false
                setRequestProperty("Accept-Encoding", "identity")
                if (offset > 0L) {
                    setRequestProperty("Range", "bytes=$offset-")
                    (task.etag ?: task.lastModified)?.takeIf { it.isNotBlank() }
                        ?.let { setRequestProperty("If-Range", it) }
                }
                connect()
            }
            val code = connection.responseCode
            if (code !in 300..399) return connection
            val location = connection.getHeaderField("Location")
                ?: run {
                    connection.disconnect()
                    throw IOException("Redirect without a Location header")
                }
            val nextUrl = URL(url, location)
            connection.disconnect()
            if (!nextUrl.protocol.equals("https", ignoreCase = true)) {
                throw IOException("Insecure redirect rejected")
            }
            url = nextUrl
            redirects++
        }
        throw IOException("Too many redirects")
    }

    private suspend fun complete(
        task: DownloadTaskEntity,
        file: File,
        connection: HttpURLConnection,
        db: StudyDatabase
    ) {
        val catalogBook = db.educationCatalogDao().getCatalogBook(task.bookId)
            ?: throw IOException("Catalog record disappeared before completion")
        if (!verifyDownloadedFile(file, catalogBook.expectedSizeBytes, catalogBook.expectedSha256, catalogBook.downloadMimeType)) {
            file.delete()
            throw IOException("Downloaded book failed size or SHA-256 verification")
        }
        val existing = db.studyBookDao().getBook(task.profileId, task.bookId)
        if (existing != null) {
            db.studyBookDao().upsert(
                existing.copy(
                    localFilePath = file.absolutePath,
                    isAvailableOffline = true,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
        db.downloadTaskDao().updateProgress(
            task.taskId, file.length(), catalogBook.expectedSizeBytes,
            connection.getHeaderField("ETag") ?: task.etag,
            connection.getHeaderField("Last-Modified") ?: task.lastModified,
            "completed"
        )
    }

    private fun verifyDownloadedFile(
        file: File,
        expectedSize: Long?,
        expectedSha256: String?,
        expectedMimeType: String?
    ): Boolean {
        if (!file.isFile || expectedSize == null || expectedSize <= 0L ||
            expectedSha256?.matches(SHA256_PATTERN) != true || file.length() != expectedSize
        ) return false
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().buffered().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val count = input.read(buffer)
                if (count < 0) break
                digest.update(buffer, 0, count)
            }
        }
        val actual = digest.digest().joinToString("") { "%02x".format(it.toInt() and 0xff) }
        return actual.equals(expectedSha256, ignoreCase = true) &&
            DownloadFilePolicy.matchesSignature(file, expectedMimeType)
    }

    private suspend fun fail(task: DownloadTaskEntity, db: StudyDatabase): Result {
        db.downloadTaskDao().updateProgress(
            task.taskId, task.downloadedBytes, task.totalBytes,
            task.etag, task.lastModified, "failed"
        )
        return Result.failure()
    }

    private fun resolvePrivateDestination(relativePath: String): File? {
        return DownloadFilePolicy.resolveDestination(applicationContext.filesDir, relativePath)
    }

    private fun destinationFileOrNull(relativePath: String): File? =
        runCatching { resolvePrivateDestination(relativePath) }.getOrNull()

    private fun parseTotal(contentRange: String?): Long? =
        Regex("/(\\d+)$").find(contentRange.orEmpty())?.groupValues?.getOrNull(1)?.toLongOrNull()

    companion object {
        const val KEY_TASK_ID = "download_task_id"
        private const val CONNECT_TIMEOUT_MS = 20_000
        private const val READ_TIMEOUT_MS = 30_000
        private const val PROGRESS_STEP_BYTES = 512L * 1024L
        private const val MAX_RETRIES = 5
        private const val MAX_REDIRECTS = 5
        private val SHA256_PATTERN = Regex("(?i)^[0-9a-f]{64}$")
        private val ALLOWED_MIME_TYPES = setOf("application/pdf", "application/epub+zip")
    }
}
