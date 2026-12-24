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

/** App-owned downloads are tagged with the exact academic student scope. */
class ResourceDownloadManager(context: Context) {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager

    fun enqueue(record: StudyRecord, policy: StudentExperiencePolicy): Long {
        require(policy.isConfigured && policy.allows(record)) {
            "resource is outside the active student's academic scope"
        }
        require(record.institutionId.isNotBlank()) { "institution identity is missing" }
        require(ResourceDownloadUrlPolicy.canDownload(record)) {
            "download requires verified source provenance, permitted usage rights and a valid HTTPS URL"
        }
        val url = record.sourceUrl?.trim().orEmpty()

        val safeInstitution = ResourceDownloadUrlPolicy.safeFileToken(record.institutionId, "institution")
        val safeCode = ResourceDownloadUrlPolicy.safeFileToken(record.courseCode, "resource")
        val sourceName = Uri.parse(url).lastPathSegment.orEmpty()
        val extension = sourceName.substringAfterLast('.', "").takeIf {
            it.matches(Regex("[A-Za-z0-9]{2,5}"))
        } ?: "bin"
        val request = DownloadManager.Request(Uri.parse(url))
            .setTitle(record.courseName)
            .setDescription(scopeTag(policy.studentScopeId) + "تنزيل مورد تعليمي — " + record.institutionName)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalFilesDir(
                appContext,
                Environment.DIRECTORY_DOWNLOADS,
                "${safeInstitution}_${safeCode}.${extension}"
            )
        return manager.enqueue(request)
    }

    /** Removes only app-owned downloads outside the configured active scope. */
    fun cancelDownloadsOutsideScope(policy: StudentExperiencePolicy): Int {
        require(policy.isConfigured && policy.ownsStudentScope(policy.studentScopeId)) {
            "a configured student policy is required"
        }
        val cursor = manager.query(DownloadManager.Query()) ?: return 0
        var cancelled = 0
        cursor.use { c ->
            val idColumn = c.getColumnIndexOrThrow(DownloadManager.COLUMN_ID)
            val descriptionColumn = c.getColumnIndexOrThrow(DownloadManager.COLUMN_DESCRIPTION)
            while (c.moveToNext()) {
                val description = c.getString(descriptionColumn).orEmpty()
                if (description.startsWith(APP_DOWNLOAD_PREFIX) &&\n                    !description.startsWith(scopeTag(policy.studentScopeId))\n                ) {
                    cancelled += manager.remove(c.getLong(idColumn))
                }
            }
        }
        return cancelled
    }

    /** A download is visible only to the student scope that created it. */
    fun query(downloadId: Long, policy: StudentExperiencePolicy): DownloadSnapshot? {
        if (downloadId <= 0 || !policy.isConfigured ||
            !policy.ownsStudentScope(policy.studentScopeId)
        ) return null
        val cursor = manager.query(DownloadManager.Query().setFilterById(downloadId)) ?: return null
        return cursor.use { c ->
            if (!c.moveToFirst()) null
            else if (c.getString(c.getColumnIndexOrThrow(DownloadManager.COLUMN_DESCRIPTION))
                    .orEmpty().let { description ->\n                        description.startsWith(scopeTag(policy.studentScopeId)) ||\n                            description.startsWith(legacyScopeTag(policy.studentScopeId))\n                    }
            ) c.toSnapshot(downloadId) else null
        }
    }

    /** Returns a local content URI only after a completed download owned by this student. */
    fun completedUri(downloadId: Long, policy: StudentExperiencePolicy): Uri? {
        val snapshot = query(downloadId, policy) ?: return null
        if (!snapshot.isComplete) return null
        return runCatching { manager.getUriForDownloadedFile(downloadId) }.getOrNull()
    }

    /** Prevents one student from cancelling another student's download. */
    fun cancel(downloadId: Long, policy: StudentExperiencePolicy): Boolean {
        if (query(downloadId, policy) == null) return false
        return manager.remove(downloadId) > 0
    }

    private fun scopeTag(studentScopeId: String) = "$APP_DOWNLOAD_PREFIX$studentScopeId::"\n\n    private fun legacyScopeTag(studentScopeId: String) = "student-scope:$studentScopeId::"\n\n    private companion object {\n        const val APP_DOWNLOAD_PREFIX = "study-master-ai:download:"\n    }

    private fun Cursor.toSnapshot(downloadId: Long): DownloadSnapshot =
        DownloadSnapshot(
            downloadId = downloadId,
            status = getInt(getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
            bytesDownloaded = getLong(getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
            totalBytes = getLong(getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
            reason = getInt(getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
        )
}
