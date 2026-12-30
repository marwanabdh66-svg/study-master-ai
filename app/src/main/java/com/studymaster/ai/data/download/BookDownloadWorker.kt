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

/**
 * Resumable, app-private book downloader.
 *
 * A partial file is resumed only when the server returns a valid 206 response
 * for the requested byte offset. If the server ignores Range and returns 200,
 * the partial file is safely replaced instead of appended.
 */
class BookDownloadWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val taskId = inputData.getString(KEY_TASK_ID) ?: return@withContext Result.failure()
        val db = StudyDatabase.getInstance(applicationContext)
        val tasks = db.downloadTaskDao()
        val task = tasks.getTask(taskId)
            ?: return@withContext Result.success()

        try {
            val destination = resolvePrivateDestination(task.destinationPath)
                ?: return@withContext fail(task, db)
            destination.parentFile?.mkdirs()

            val partialLength = if (destination.exists()) destination.length() else 0L
            val hasValidator = !task.etag.isNullOrBlank() || !task.lastModified.isNullOrBlank()
            val requestedOffset = if (partialLength > 0L && hasValidator) partialLength else 0L
            val connection = openConnection(task, requestedOffset)
            try {
                val code = connection.responseCode
                if (connection.url.protocol != "https") {
                    return@withContext fail(task, db)
                }

                if (code == 416) {
                    val total = parseTotal(connection.getHeaderField("Content-Range"))
                    if (total != null && total == partialLength && partialLength > 0L) {
                        complete(task, destination, connection, db)
                        return@withContext Result.success()
                    }
                    return@withContext fail(task, db)
                }

                if (code !in listOf(HttpURLConnection.HTTP_OK, HttpURLConnection.HTTP_PARTIAL)) {
                    val retryable = code == 408 || code == 429 || code >= 500
                    tasks.updateProgress(
                        task.taskId, partialLength, task.totalBytes,
                        task.etag, task.lastModified,
                        if (retryable) "queued" else "failed"
                    )
                    return@withContext if (retryable) Result.retry() else Result.failure()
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

                tasks.updateProgress(
                    task.taskId, startBytes, totalBytes,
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
                                    task.taskId, downloaded, totalBytes,
                                    connection.getHeaderField("ETag") ?: task.etag,
                                    connection.getHeaderField("Last-Modified") ?: task.lastModified,
                                    "paused"
                                )
                                return@withContext Result.success()
                            }
                            val count = input.read(buffer)
                            if (count < 0) break
                            output.write(buffer, 0, count)
                            downloaded += count
                            if (downloaded - lastPersisted >= PROGRESS_STEP_BYTES) {
                                tasks.updateProgress(
                                    task.taskId, downloaded, totalBytes,
                                    connection.getHeaderField("ETag") ?: task.etag,
                                    connection.getHeaderField("Last-Modified") ?: task.lastModified,
                                    "downloading"
                                )
                                lastPersisted = downloaded
                            }
                        }
                        output.fd.sync()
                        if (totalBytes != null && downloaded != totalBytes) {
                            tasks.updateProgress(
                                task.taskId, downloaded, totalBytes,
                                connection.getHeaderField("ETag") ?: task.etag,
                                connection.getHeaderField("Last-Modified") ?: task.lastModified,
                                "queued"
                            )
                            return@withContext Result.retry()
                        }
                    }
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
            val current = destinationFileOrNull(latest.destinationPath)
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
            task.taskId, file.length(), file.length(),
            connection.getHeaderField("ETag") ?: task.etag,
            connection.getHeaderField("Last-Modified") ?: task.lastModified,
            "completed"
        )
    }

    private suspend fun fail(task: DownloadTaskEntity, db: StudyDatabase): Result {
        db.downloadTaskDao().updateProgress(
            task.taskId, task.downloadedBytes, task.totalBytes,
            task.etag, task.lastModified, "failed"
        )
        return Result.failure()
    }

    private fun resolvePrivateDestination(relativePath: String): File? {
        val usesStudentStorage = relativePath.startsWith("student-data/")
        val root = if (usesStudentStorage) applicationContext.filesDir else File(applicationContext.filesDir, "books")
        val target = File(root, relativePath).canonicalFile
        return target.takeIf { it.path.startsWith(root.canonicalPath + File.separator) }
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
    }
}
