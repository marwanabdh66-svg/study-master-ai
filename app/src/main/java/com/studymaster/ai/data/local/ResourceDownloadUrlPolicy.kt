package com.studymaster.ai.data.local

import java.net.URI
import java.net.Inet4Address
import java.net.InetAddress
import java.util.Locale

/** Validates HTTPS source URLs and public DNS destinations for controlled downloads. */
object ResourceDownloadUrlPolicy {
    fun isAllowed(value: String?): Boolean {
        val uri = runCatching { URI(value?.trim().orEmpty()) }.getOrNull() ?: return false
        val host = uri.host?.lowercase(Locale.ROOT) ?: return false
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


    /**
     * Accept only globally routable unicast addresses. The custom OkHttp DNS
     * resolver applies this check to the exact address list used by the socket,
     * preventing private-network targets and DNS rebinding to local addresses.
     */
    fun isPublicAddress(address: InetAddress): Boolean {
        if (address.isAnyLocalAddress || address.isLoopbackAddress ||
            address.isLinkLocalAddress || address.isSiteLocalAddress ||
            address.isMulticastAddress
        ) return false

        val bytes = address.address
        if (address is Inet4Address) {
            val a = bytes[0].toInt() and 0xff
            val b = bytes[1].toInt() and 0xff
            val c = bytes[2].toInt() and 0xff
            if (a == 0 || a == 10 || a == 127 || a >= 224) return false
            if (a == 100 && b in 64..127) return false
            if (a == 169 && b == 254) return false
            if (a == 172 && b in 16..31) return false
            if (a == 192 && (b == 0 || (b == 88 && c == 99) || b == 168)) return false
            if (a == 198 && (b == 18 || b == 19 || (b == 51 && c == 100))) return false
            if (a == 203 && b == 0 && c == 113) return false
            return true
        }

        // Conservative IPv6 policy: global-unicast 2000::/3 only, excluding
        // documentation, transition, and special-purpose ranges.
        if ((bytes[0].toInt() and 0xe0) != 0x20) return false
        val second = bytes[1].toInt() and 0xff
        val third = bytes[2].toInt() and 0xff
        val fourth = bytes[3].toInt() and 0xff
        if (second == 0x01 && ((third == 0x0d && fourth == 0xb8) || (third == 0x00 && fourth in setOf(0x00, 0x10, 0x20)))) return false
        if (second == 0x02 || ((bytes[0].toInt() and 0xff) == 0x3f && second == 0xff)) return false
        return true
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
