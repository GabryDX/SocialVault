package com.heronikostudios.socialvault

import java.net.URI

enum class PlatformCategory(val displayName: String) {
    SOCIAL("Social"),
    MEDIA("Video & Media"),
    SHOPPING("Shopping"),
    CUSTOM("Custom");

    companion object {
        fun fromName(value: String?): PlatformCategory {
            if (value.isNullOrBlank()) return CUSTOM
            return entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: CUSTOM
        }
    }
}

data class Platform(
    val id: String,
    val name: String,
    val url: String,
    val iconType: String = "globe",
    val accentColor: String = "#0284C7",
    val allowedDomains: List<String> = emptyList(),
    val isCustom: Boolean = false,
    val category: PlatformCategory = PlatformCategory.CUSTOM
) {
    val iconResId: Int
        get() = when (iconType) {
            "facebook" -> R.drawable.ic_platform_facebook
            "youtube" -> R.drawable.ic_platform_youtube
            "instagram" -> R.drawable.ic_platform_instagram
            "tiktok" -> R.drawable.ic_platform_tiktok
            "reddit" -> R.drawable.ic_platform_reddit
            "x" -> R.drawable.ic_platform_x
            "pinterest" -> R.drawable.ic_platform_pinterest
            "linkedin" -> R.drawable.ic_platform_linkedin
            "threads" -> R.drawable.ic_platform_threads
            "twitch" -> R.drawable.ic_platform_twitch
            "bluesky" -> R.drawable.ic_platform_bluesky
            "mastodon" -> R.drawable.ic_platform_mastodon
            "amazon" -> R.drawable.ic_platform_amazon
            "vinted" -> R.drawable.ic_platform_vinted
            "wallapop" -> R.drawable.ic_platform_wallapop
            "aliexpress" -> R.drawable.ic_platform_aliexpress
            "ebay" -> R.drawable.ic_platform_ebay
            "zalando" -> R.drawable.ic_platform_zalando
            "asos" -> R.drawable.ic_platform_asos
            "shopping" -> R.drawable.ic_shopping_bag
            else -> R.drawable.ic_globe
        }

    val host: String by lazy { extractHost(url) ?: url }

    val normalizedDomains: List<String> by lazy {
        if (allowedDomains.isNotEmpty()) {
            allowedDomains.map { it.lowercase() }
        } else {
            val h = host.lowercase()
            if (h.isNotEmpty()) listOf(h) else emptyList()
        }
    }

    fun isHostAllowed(host: String): Boolean {
        val lower = host.lowercase()
        val domains = normalizedDomains
        for (i in domains.indices) {
            val domain = domains[i]
            if (lower == domain || lower.endsWith(".$domain")) {
                return true
            }
        }
        return false
    }

    fun isDomainAllowed(targetUrl: String): Boolean {
        val targetHost = extractHost(targetUrl) ?: return false
        return isHostAllowed(targetHost)
    }

    companion object {
        private val hostCache = android.util.LruCache<String, String>(256)

        fun extractHost(urlString: String): String? {
            val cached = hostCache.get(urlString)
            if (cached != null) {
                return cached.ifEmpty { null }
            }
            val parsed = parseHostInternal(urlString)
            hostCache.put(urlString, parsed ?: "")
            return parsed
        }

        private fun parseHostInternal(urlString: String): String? {
            return try {
                val uri = URI(urlString)
                val scheme = uri.scheme?.lowercase()
                if (scheme != null && scheme != "http" && scheme != "https") {
                    return null
                }
                uri.host?.lowercase()
            } catch (_: Exception) {
                try {
                    val base = urlString.substringBefore('?').substringBefore('#')
                    val uri = URI(base)
                    val scheme = uri.scheme?.lowercase()
                    if (scheme != null && scheme != "http" && scheme != "https") {
                        return null
                    }
                    uri.host?.lowercase()
                } catch (_: Exception) {
                    null
                }
            }
        }
    }
}
