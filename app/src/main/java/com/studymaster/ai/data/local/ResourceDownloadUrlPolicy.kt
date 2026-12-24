package com.studymaster.ai.data.local

import java.net.URI

/** Validates downloadable source URLs before handing them to Android DownloadManager. */
object ResourceDownloadUrlPolicy {
    fun isAllowed(value: String?): Boolean {
        val uri = runCatching { URI(value?.trim().orEmpty()) }.getOrNull() ?: return false
        return uri.scheme.equals("https", ignoreCase = true) &&
            !uri.host.isNullOrBlank() &&
            uri.userInfo == null &&
            uri.fragment == null &&
            uri.port in listOf(-1, 443)
    }

    fun canDownload(record: StudyRecord): Boolean =
        record.usageRights in setOf("PUBLIC_DOMAIN", "OPEN_LICENSE", "PERMISSION_GRANTED") &&
            record.verificationStatus in setOf("SOURCE_CHECKED", "OFFICIALLY_VERIFIED") &&
            isAllowed(record.sourceUrl)

    fun safeFileToken(value: String, fallback: String): String {
        fun normalize(candidate: String): String = candidate.trim()
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .trim('.', '_', '-')
            .take(80)
        return normalize(value).ifBlank { normalize(fallback).ifBlank { "download" } }
    }
}
