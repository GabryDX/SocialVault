package com.heronikostudios.socialvault

import android.net.Uri
import java.net.URLDecoder

/**
 * Helper to intercept and extract embedded HTTP/HTTPS web URLs from custom app deep links
 * (e.g. aliexpress://goto?url=https%3A%2F%2F... or intent://...#Intent;S.browser_fallback_url=...;end).
 * Prevents net::ERR_UNKNOWN_URL_SCHEME errors in WebViews and enables seamless in-sandbox navigation.
 */
object DeepLinkHelper {

    private val TARGET_PARAM_KEYS = setOf(
        "url",
        "target_url",
        "target",
        "dest",
        "destination",
        "redirect",
        "redirect_url",
        "link",
        "return_url",
        "back_url"
    )

    fun extractEmbeddedWebUrl(uri: Uri): String? {
        return extractEmbeddedWebUrl(uri.toString())
    }

    /**
     * Extracts an embedded web (HTTP/HTTPS) URL from a custom app URI string.
     * Examples:
     * - aliexpress://goto?url=https%3A%2F%2Fwww.aliexpress.com%2Fitem%2F123.html -> https://www.aliexpress.com/item/123.html
     * - aliexpress://item/100500123.html -> https://www.aliexpress.com/item/100500123.html
     */
    fun extractEmbeddedWebUrl(rawUrl: String): String? {
        if (rawUrl.isBlank()) return null

        // 1. Check known query parameters
        val query = rawUrl.substringAfter('?', "")
        if (query.isNotEmpty()) {
            val pairs = query.split('&')
            for (pair in pairs) {
                val idx = pair.indexOf('=')
                if (idx != -1) {
                    val key = pair.substring(0, idx).trim().lowercase()
                    if (key in TARGET_PARAM_KEYS) {
                        val encodedValue = pair.substring(idx + 1).trim()
                        val decoded = try {
                            URLDecoder.decode(encodedValue, "UTF-8")
                        } catch (_: Exception) {
                            encodedValue
                        }
                        if (isValidHttpUrl(decoded)) {
                            return decoded
                        }
                    }
                }
            }
        }

        // 2. Platform-specific conversion (e.g. aliexpress://item/123 -> https://www.aliexpress.com/item/123)
        if (rawUrl.startsWith("aliexpress://", ignoreCase = true)) {
            val pathAndQuery = rawUrl.substring(13)
            val hostOrPath = pathAndQuery.substringBefore('?')
            if (hostOrPath.startsWith("item/", ignoreCase = true) || hostOrPath.startsWith("product/", ignoreCase = true)) {
                val queryPart = if (pathAndQuery.contains('?')) "?" + pathAndQuery.substringAfter('?') else ""
                return "https://www.aliexpress.com/$hostOrPath$queryPart"
            }
        }

        // 3. Fallback scan for embedded http:// or https:// anywhere in raw URI
        val httpIdx = rawUrl.indexOf("http://", ignoreCase = true)
        val httpsIdx = rawUrl.indexOf("https://", ignoreCase = true)
        val startIdx = when {
            httpIdx != -1 && httpsIdx != -1 -> minOf(httpIdx, httpsIdx)
            httpIdx != -1 -> httpIdx
            httpsIdx != -1 -> httpsIdx
            else -> -1
        }
        if (startIdx != -1) {
            val sub = rawUrl.substring(startIdx)
            val decoded = try {
                URLDecoder.decode(sub, "UTF-8")
            } catch (_: Exception) {
                sub
            }
            val clean = decoded.takeWhile { it != '&' && it != '#' && !it.isWhitespace() }
            if (isValidHttpUrl(clean)) {
                return clean
            }
        }

        return null
    }

    private fun isValidHttpUrl(url: String?): Boolean {
        if (url.isNullOrBlank()) return false
        val lower = url.lowercase()
        return lower.startsWith("http://") || lower.startsWith("https://")
    }
}
