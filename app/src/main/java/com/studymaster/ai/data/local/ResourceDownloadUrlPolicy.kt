package com.studymaster.ai.data.local

import java.net.URI
import java.util.Locale

/** Validates downloadable source URLs before handing them to Android DownloadManager. */
object ResourceDownloadUrlPolicy {
    fun isAllowed(value: String?): Boolean {
        val uri = runCatching { URI(value?.trim().orEmpty()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return false
        val isDnsHostname = host.matches(
            Regex("(?i)([a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z]{2,63}")
        )
        val isLocalOrLiteralAddress = host == "localhost" || host.endsWith(".localhost") ||
            host.endsWith(".local") || host.endsWith(".internal") ||
            host.matches(Regex("[0-9]{1,3}(\\.[0-9]{1,3}){3}")) || host.contains(':')
        return uri.scheme.equals("https", ignoreCase = true) &&
            isDnsHostname &&
            !isLocalOrLiteralAddress &&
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


/** Ownership tags prevent this app from changing downloads created by other apps. */
object ResourceDownloadOwnershipPolicy {
    private const val APP_PREFIX = "study-master-ai::student-scope:"

    fun scopeTag(studentScopeId: String): String {
        require(studentScopeId.isNotBlank())
        return APP_PREFIX + studentScopeId + "::"
    }

    fun isOwnedByApp(description: String?): Boolean =
        description?.startsWith(APP_PREFIX) == true

    fun belongsToStudent(description: String?, studentScopeId: String): Boolean =
        studentScopeId.isNotBlank() && description?.startsWith(scopeTag(studentScopeId)) == true
}
