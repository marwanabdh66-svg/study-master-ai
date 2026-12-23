package com.studymaster.ai.data.local

import android.app.DownloadManager
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Environment

data class DownloadSnapshot(
    val downloadId: Long,
    val status: Int,
    val bytesDownloaded: Long,
    val totalBytes: Long,
    val reason: Int
) {
    val progress: Float?
        get() = totalBytes.takeIf { it > 0 }?.let {
            (bytesDownloaded.toFloat() / it.toFloat()).coerceIn(0f, 1f)
        }

    val isComplete: Boolean get() = status == DownloadManager.STATUS_SUCCESSFUL
    val isActive: Boolean get() = status == DownloadManager.STATUS_PENDING || status == DownloadManager.STATUS_RUNNING
}

/**
 * Uses Android's system download service. DownloadManager handles background
 * transfer and notifications; explicit pause/resume controls are not exposed
 * by Android's public DownloadManager API and remain a later enhancement.
 */
class ResourceDownloadManager(context: Context) {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    fun enqueue(record: StudyRecord, policy: StudentExperiencePolicy): Long {
        require(policy.isConfigured && policy.allows(record)) {
            "resource is outside the active student's academic scope"
        }
        require(record.institutionId.isNotBlank()) { "institution identity is missing" }
        require(record.usageRights in setOf("PUBLIC_DOMAIN", "OPEN_LICENSE", "PERMISSION_GRANTED")) {
            "download is not allowed by the recorded usage rights"
        }
        require(record.verificationStatus != "REJECTED") { "rejected resources cannot be downloaded" }
        val url = record.sourceUrl?.trim().orEmpty()
        require(url.startsWith("https://", ignoreCase = true)) {
            "only secure HTTPS resource URLs are accepted"
        }

        val safeCode = record.courseCode.replace(Regex("[^A-Za-z0-9._-]"), "_").ifBlank { "resource" }
        val sourceName = Uri.parse(url).lastPathSegment.orEmpty()
        val extension = sourceName.substringAfterLast('.', "").takeIf { it.matches(Regex("[A-Za-z0-9]{2,5}")) } ?: "bin"
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(record.courseName)
            .setDescription("student-scope:${policy.studentScopeId}:: تنزيل مورد تعليمي — ${record.institutionName}")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalFilesDir(
                appContext,
                Environment.DIRECTORY_DOWNLOADS,
                "${record.institutionId}_${safeCode}.${extension}"
            )
        return manager.enqueue(request)
    }

    /**
     * Cancel app-owned downloads that belong to a previous or unknown student scope.
     * Downloads are tagged at enqueue time; legacy untagged downloads fail closed.
     */
    fun cancelDownloadsOutsideScope(studentScopeId: String): Int {
        val cursor = manager.query(DownloadManager.Query()) ?: return 0
        var cancelled = 0
        cursor.use { c ->
            val idColumn = c.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)
            val descriptionColumn = c.getColumnIndexOrThrow(DownloadManager.COLUMN_DESCRIPTION)
            while (c.moveToNext()) {
                val description = c.getString(descriptionColumn).orEmpty()
                val belongsToCurrent = studentScopeId.isNotBlank() &&
                    description.startsWith("student-scope:$studentScopeId::")
                if (!belongsToCurrent) {
                    cancelled += manager.remove(c.getLong(idColumn))
                }
            }
        }
        return cancelled
    }

    fun query(downloadId: Long): DownloadSnapshot? {
        val cursor = manager.query(DownloadManager.Query().setFilterById(downloadId)) ?: return null
        return cursor.use { c ->
            if (!c.moveToFirst()) null else c.toSnapshot(downloadId)
        }
    }

    fun cancel(downloadId: Long): Boolean = manager.remove(downloadId) > 0

    private fun Cursor.toSnapshot(downloadId: Long): DownloadSnapshot =
        DownloadSnapshot(
            downloadId = downloadId,
            status = getInt(getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
            bytesDownloaded = getLong(getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
            totalBytes = getLong(getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
            reason = getInt(getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
        )
}
