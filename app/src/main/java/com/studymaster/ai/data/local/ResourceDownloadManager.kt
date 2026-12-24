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

/** App-owned download IDs are recorded privately and bound to the exact academic student scope. */
class ResourceDownloadManager(context: Context) {
    private val appContext = context.applicationContext
    private val manager = appContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    private val ownership = appContext.getSharedPreferences("resource_download_ownership", Context.MODE_PRIVATE)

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
            .setDescription("STUDY MASTER AI — تنزيل مورد تعليمي — " + record.institutionName)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setAllowedOverRoaming(false)
            .setDestinationInExternalFilesDir(
                appContext,
                Environment.DIRECTORY_DOWNLOADS,
                "${safeInstitution}_${safeCode}.${extension}"
            )
        val downloadId = manager.enqueue(request)
        // Persist ownership synchronously before exposing the ID to the rest of the app.
        // If the private registry cannot be written, remove the just-created download.
        val ownershipSaved = ownership.edit()
            .putString(downloadId.toString(), policy.studentScopeId)
            .commit()
        if (!ownershipSaved) {
            manager.remove(downloadId)
            throw IllegalStateException("تعذر حفظ ملكية التنزيل؛ تم إلغاء العملية.")
        }
        return downloadId
    }

    /**
     * Removes only downloads whose IDs this app recorded in its private ownership store.
     * DownloadManager is shared by the device; descriptions are user-controlled metadata
     * and are not sufficient proof that a row belongs to this application.
     */
    fun cancelDownloadsOutsideScope(policy: StudentExperiencePolicy): Int {
        require(policy.isConfigured && policy.ownsStudentScope(policy.studentScopeId)) {
            "a configured student policy is required"
        }
        val editor = ownership.edit()
        var cancelled = 0
        ownership.all.forEach { (rawId, rawScope) ->
            val downloadId = rawId.toLongOrNull()
            if (downloadId == null || rawScope !is String || rawScope.isBlank()) {
                editor.remove(rawId)
            } else if (rawScope != policy.studentScopeId) {
                try {
                    cancelled += manager.remove(downloadId)
                    editor.remove(rawId)
                } catch (_: Exception) {
                    // Keep ownership metadata if the system service cannot remove this row.
                }
            }
        }
        editor.apply()
        return cancelled
    }

    /**
     * Removes only app-owned downloads when no configured student scope is active.
     * Unrelated DownloadManager entries are never touched.
     */
    fun cancelAllOwnedDownloads(): Int {
        val editor = ownership.edit()
        var cancelled = 0
        ownership.all.forEach { (rawId, _) ->
            val downloadId = rawId.toLongOrNull()
            if (downloadId == null) {
                editor.remove(rawId)
            } else {
                try {
                    cancelled += manager.remove(downloadId)
                    editor.remove(rawId)
                } catch (_: Exception) {
                    // Retain the ownership record so a later cleanup can retry.
                }
            }
        }
        check(editor.commit()) { "تعذر تحديث سجل ملكية التنزيلات." }
        return cancelled
    }

    /** A download is visible only to the student scope that created it. */
    fun query(downloadId: Long, policy: StudentExperiencePolicy): DownloadSnapshot? {
        if (downloadId <= 0 || !policy.isConfigured ||
            !policy.ownsStudentScope(policy.studentScopeId) ||
            ownership.getString(downloadId.toString(), null) != policy.studentScopeId
        ) return null
        val cursor = manager.query(DownloadManager.Query().setFilterById(downloadId)) ?: return null
        return cursor.use { c ->
            if (!c.moveToFirst()) null else c.toSnapshot(downloadId)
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
        val removed = manager.remove(downloadId) > 0
        if (removed) ownership.edit().remove(downloadId.toString()).apply()
        return removed
    }

    private fun Cursor.toSnapshot(downloadId: Long): DownloadSnapshot =
        DownloadSnapshot(
            downloadId = downloadId,
            status = getInt(getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)),
            bytesDownloaded = getLong(getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)),
            totalBytes = getLong(getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)),
            reason = getInt(getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
        )
}
