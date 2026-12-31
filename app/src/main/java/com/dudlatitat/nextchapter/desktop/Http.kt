package com.dudlatitat.nextchapter.desktop

import java.net.Inet4Address
import java.net.InetAddress
import java.net.URLDecoder
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Minimal HTTP primitives for the phone-hosted desktop page (no server library): one request per
 * connection, strict LAN/Host/Origin validation, and security headers. Pure, tested in HttpTest.
 */
object Http {
    const val MAX_BODY = 64 * 1024

    /** Strict CSP for the desktop SPA: self-only scripts/styles/fonts, blob audio/workers, no framing. */
    const val HTML_CSP =
        "default-src 'self'; script-src 'self'; style-src 'self' 'unsafe-inline'; " +
            "font-src 'self'; media-src 'self' blob:; worker-src 'self' blob:; img-src 'self' data:; " +
            "connect-src 'self'; object-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'self'"

    /** Parses the request line and headers ("GET /api/queue?x=1 HTTP/1.1" …); null if it isn't HTTP. */
    fun parseHead(head: String): Triple<String, String, Map<String, String>>? {
        val lines = head.split("\r\n")
        val first = lines.firstOrNull()?.split(" ") ?: return null
        if (first.size < 3 || !first[2].startsWith("HTTP/")) return null
        val headers = lines.drop(1).mapNotNull { l -> l.indexOf(':').takeIf { it > 0 }?.let { l.substring(0, it).trim().lowercase() to l.substring(it + 1).trim() } }.toMap()
        return Triple(first[0].uppercase(), first[1], headers)
    }

    /** "/api/cards?deck=games&q=玩" → path and decoded query. */
    fun splitTarget(target: String): Pair<String, Map<String, String>> {
        val q = target.indexOf('?')
        if (q < 0) return target to emptyMap()
        val query = target.substring(q + 1).split('&').filter { it.isNotEmpty() }.associate { p ->
            val e = p.indexOf('=')
            if (e < 0) dec(p) to "" else dec(p.substring(0, e)) to dec(p.substring(e + 1))
        }
        return target.substring(0, q) to query
    }

    private fun dec(s: String) = try { URLDecoder.decode(s, "UTF-8") } catch (_: Exception) { s }

    /** Only devices on the same home network may connect (private IPv4 ranges, or the phone itself). */
    fun isLocal(a: InetAddress): Boolean = a.isLoopbackAddress || (a is Inet4Address && a.isSiteLocalAddress)

    /**
     * Validates the HTTP Host header against localhost / private IPv4 literals on [expectedPort],
     * blocking DNS rebinding attacks where an external hostname resolves to the phone's LAN IP.
     */
    fun isLocalHostHeader(host: String?, expectedPort: Int): Boolean {
        val h = host?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return false
        val parts = h.split(':')
        if (parts.size > 2) return false
        val name = parts[0]
        if (parts.size == 2 && parts[1].toIntOrNull() != expectedPort) return false
        if (name == "localhost" || name == "127.0.0.1") return true
        val octets = name.split('.').map { it.toIntOrNull() ?: return false }
        if (octets.size != 4 || octets.any { it !in 0..255 }) return false
        val (a, b) = octets[0] to octets[1]
        return a == 10 || (a == 192 && b == 168) || (a == 172 && b in 16..31)
    }

    /**
     * Validates the Origin header on state-changing requests (blocks cross-site LAN CSRF).
     * When Origin is absent (non-browser tools), returns true; when present, must match http://<host>.
     */
    fun isSameOrigin(origin: String?, host: String?): Boolean {
        val o = origin?.trim()?.lowercase() ?: return true
        val h = host?.trim()?.lowercase()?.takeIf { it.isNotEmpty() } ?: return false
        return o == "http://$h" || o == "https://$h"
    }

    /** Returns the /24 subnet prefix of an IPv4 address (e.g., "192.168.1.42" → "192.168.1."). */
    fun subnet24(ip: String?): String? {
        val parts = ip?.trim()?.split('.') ?: return null
        if (parts.size != 4 || parts.any { (it.toIntOrNull() ?: -1) !in 0..255 }) return null
        return "${parts[0]}.${parts[1]}.${parts[2]}."
    }

    fun response(status: Int, type: String, body: ByteArray, cacheControl: String = "no-store", extraHeaders: String = ""): ByteArray {
        val reason = when (status) {
            200 -> "OK"
            400 -> "Bad Request"
            401 -> "Unauthorized"
            403 -> "Forbidden"
            404 -> "Not Found"
            413 -> "Too Large"
            429 -> "Too Many Requests"
            else -> "Error"
        }
        val head = "HTTP/1.1 $status $reason\r\n" +
            "Content-Type: $type\r\n" +
            "Content-Length: ${body.size}\r\n" +
            "Cache-Control: $cacheControl\r\n" +
            "X-Content-Type-Options: nosniff\r\n" +
            "X-Frame-Options: DENY\r\n" +
            "Referrer-Policy: no-referrer\r\n" +
            "Cross-Origin-Resource-Policy: same-origin\r\n" +
            "Permissions-Policy: camera=(), geolocation=(), microphone=()\r\n" +
            extraHeaders +
            "Connection: close\r\n\r\n"
        return head.toByteArray(Charsets.UTF_8) + body
    }

    fun htmlResponse(body: ByteArray): ByteArray =
        response(200, "text/html; charset=utf-8", body, extraHeaders = "Content-Security-Policy: $HTML_CSP\r\n")

    /** A fresh 6-digit pairing code, shown on the phone. */
    fun pairingCode(random: SecureRandom = SecureRandom()): String = (random.nextInt(900_000) + 100_000).toString()

    /** A long random token the page keeps after pairing (sent as X-Token). */
    fun token(random: SecureRandom = SecureRandom()): String = ByteArray(24).also(random::nextBytes).joinToString("") { "%02x".format(it) }

    /** Compares secrets in constant time (so timing doesn't leak how much matched). */
    fun same(a: String?, b: String?): Boolean =
        a != null && b != null && MessageDigest.isEqual(a.toByteArray(), b.toByteArray())

    /** "/lab/network.js" → "desktop/lab/network.js" (strict lowercase name only, no ../ traversal). */
    fun labAsset(path: String): String? =
        Regex("^/lab/([a-z0-9-]{1,40})\\.js$").find(path)?.let { "desktop/lab/${it.groupValues[1]}.js" }

    /** "/app/core.js" or "/app/styles.css" → ("desktop/app/<name>.<ext>", mimeType). */
    fun appAsset(path: String): Pair<String, String>? =
        Regex("^/app/([a-z0-9-]{1,40})\\.(js|css)$").find(path)?.let { m ->
            val mime = if (m.groupValues[2] == "css") "text/css; charset=utf-8" else "application/javascript; charset=utf-8"
            "desktop/app/${m.groupValues[1]}.${m.groupValues[2]}" to mime
        }

    /** "/fonts/nunito-regular.ttf" → canonical font key (served from res/font TTF resources with 0 KB extra APK size). */
    fun fontKey(path: String): String? =
        Regex("^/fonts/([a-z0-9-]{1,40})\\.ttf$").find(path)?.groupValues?.get(1)

    /** Asset path for a voice recording request: only "<32 hex>.mp3" is allowed (no ../ tricks). */
    fun voiceAsset(path: String): String? =
        Regex("^/voice/([0-9a-f]{32})\\.mp3$").find(path)?.let { "voice/${it.groupValues[1]}.mp3" }
}
