package com.dudlatitat.nextchapter.data

import java.net.URI

/**
 * Pure URL & error-message hygiene (no Android imports, tested in SafeLinksTest).
 * Prevents untrusted remote/pasted strings from firing non-HTTPS Android intents (intent://,
 * file://, tel:, javascript:) and stops API keys from leaking into exported backup logs.
 */
object SafeLinks {
    /**
     * True only for a clean https:// URL with a valid host. If [allowedHosts] is non-empty, the
     * host must match one of them (exact or subdomain).
     */
    fun isSafeExternalUrl(raw: String?, allowedHosts: Set<String> = emptySet()): Boolean {
        val url = raw?.trim().orEmpty()
        if (url.isEmpty() || url.length > 2048) return false
        if (url.any { it.isWhitespace() || it.code < 0x20 }) return false
        val uri = try { URI(url) } catch (_: Exception) { return false }
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        val host = uri.host?.lowercase()?.takeIf { it.isNotBlank() } ?: return false
        if (allowedHosts.isEmpty()) return true
        return allowedHosts.any { allowed ->
            val a = allowed.lowercase()
            host == a || host.endsWith(".$a")
        }
    }

    /** Strips api_key/token query parameters from exception text before writing to AppState logs. */
    fun sanitizeErrorMessage(message: String?): String {
        val raw = message?.trim().orEmpty()
        if (raw.isEmpty()) return "Network error"
        return raw
            .replace(Regex("([?&](?:api_key|key|token|t)=)[^&\\s]+", RegexOption.IGNORE_CASE), "$1[redacted]")
            .replace(Regex("https?://[^\\s]*serpapi\\.com[^\\s]*", RegexOption.IGNORE_CASE), "https://serpapi.com/[redacted]")
            .take(120)
    }
}
