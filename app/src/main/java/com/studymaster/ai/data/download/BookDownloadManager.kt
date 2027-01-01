package com.studymaster.ai.data.download

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.studymaster.ai.data.local.DownloadTaskEntity
import com.studymaster.ai.data.local.StudyDatabase
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Persists a task before scheduling it, so the queue survives process death.
 * Pause keeps the partial file; resume reuses the same task and byte offset.
 */
class BookDownloadManager(context: Context) {
    private val appContext = context.applicationContext
    private val database = StudyDatabase.getInstance(appContext)
    private val workManager = WorkManager.getInstance(appContext)

    /**
     * Enqueue is idempotent for each student/book pair. Existing task IDs and
     * resume validators are retained; completed downloads are never restarted.
     */
    suspend fun enqueue(
        profileId: String,
        bookId: String,
        sourceUrl: String,
        fileName: String
    ): String {
        require(profileId.isNotBlank() && bookId.isNotBlank()) {
            "يجب تحديد ملف الطالب والكتاب قبل التنزيل"
        }
        require(sourceUrl.startsWith("https://", ignoreCase = true)) {
            "يجب أن يكون مصدر الكتاب رابط HTTPS آمنًا"
        }
        val safeProfile = profileId.safeSegment()
        val safeBook = bookId.safeSegment()
        val safeName = fileName.substringAfterLast('/').substringAfterLast('\\')
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .ifBlank { "book.bin" }
        val relativePath = "student-data/$safeProfile/books/$safeBook/$safeName"
        val candidate = DownloadTaskEntity(
            taskId = UUID.randomUUID().toString(),
            profileId = profileId,
            bookId = bookId,
            sourceUrl = sourceUrl,
            destinationPath = relativePath
        )
        val task = database.downloadTaskDao().getOrInsertTask(candidate)
        if (task.status != "completed") schedule(task.taskId)
        return task.taskId
    }

    suspend fun pause(taskId: String) {
        workManager.cancelUniqueWork(taskId)
        val task = database.downloadTaskDao().getTask(taskId) ?: return
        val file = resolveTaskFile(task.destinationPath)
        val bytes = file.takeIf { it.exists() }?.length() ?: 0L
        database.downloadTaskDao().updateProgress(
            taskId, bytes, task.totalBytes, task.etag, task.lastModified, "paused"
        )
    }

    fun resume(taskId: String) {
        schedule(taskId)
    }

    suspend fun cancel(taskId: String, deletePartialFile: Boolean = false) {
        workManager.cancelUniqueWork(taskId)
        val task = database.downloadTaskDao().getTask(taskId) ?: return
        val file = File(appContext.filesDir, "books/${task.destinationPath}")
        if (deletePartialFile) file.delete()
        val bytes = if (deletePartialFile) 0L else file.takeIf { it.exists() }?.length() ?: 0L
        database.downloadTaskDao().updateProgress(
            taskId, bytes, task.totalBytes, task.etag, task.lastModified, "cancelled"
        )
    }

    private fun resolveTaskFile(destinationPath: String): File {
        val usesStudentStorage = destinationPath.startsWith("student-data/")
        val root = if (usesStudentStorage) appContext.filesDir else File(appContext.filesDir, "books")
        val target = File(root, destinationPath).canonicalFile
        require(target.path.startsWith(root.canonicalPath + File.separator)) {
            "Invalid private download destination"
        }
        return target
    }

    private fun schedule(taskId: String) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = OneTimeWorkRequestBuilder<BookDownloadWorker>()
            .setInputData(Data.Builder().putString(BookDownloadWorker.KEY_TASK_ID, taskId).build())
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 20, TimeUnit.SECONDS)
            .build()
        workManager.enqueueUniqueWork(taskId, ExistingWorkPolicy.KEEP, request)
    }

    private fun String.safeSegment(): String =
        replace(Regex("[^A-Za-z0-9_-]"), "_").take(80).ifBlank { "item" }
}
