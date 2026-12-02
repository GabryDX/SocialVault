package com.heronikostudios.vaultbrowse

import android.content.Context
import androidx.core.content.edit
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.Collections
import java.util.UUID

class PlatformManager(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val currentPlatforms = mutableListOf<Platform>()

    @Volatile private var cachedPlatformList: List<Platform>? = null
    @Volatile private var cachedPlatformMap: Map<String, Platform>? = null

    @Volatile private var cachedStripMetadata: Boolean = true
    @Volatile private var cachedPolishUrls: Boolean = true
    @Volatile private var cachedFullScreen: Boolean = false
    @Volatile private var cachedBlockTrackers: Boolean = true
    @Volatile private var cachedSecureScreen: Boolean = false
    @Volatile private var cachedThirdPartyCookies: Boolean = false
    @Volatile private var cachedWebDarkMode: Boolean = true
    @Volatile private var cachedDesktopDefault: Boolean = false
    @Volatile private var cachedTabSleeping: Boolean = true
    @Volatile private var cachedPrewarmEngine: Boolean = true
    @Volatile private var cachedCacheHygiene: Boolean = true
    @Volatile private var cachedBiometricLock: Boolean = false
    @Volatile private var cachedWipeOnTabClose: Boolean = false
    @Volatile private var cachedConfirmExternalLinks: Boolean = true
    @Volatile private var cachedExternalBrowserMode: String = "ask"
    @Volatile private var cachedBackgroundAudio: Boolean = false
    @Volatile private var cachedDynamicColor: Boolean = true
    @Volatile private var cachedTextZoom: Int = 100
    @Volatile private var cachedAutoDismissCookieBanners: Boolean = false
    @Volatile private var cachedWebRtcBlock: Boolean = true
    @Volatile private var cachedClipboardProtection: Boolean = false
    @Volatile private var cachedCustomTrackers: Set<String> = emptySet()
    @Volatile private var cachedCobaltUrl: String = DEFAULT_COBALT_INSTANCE

    init {
        loadPlatforms()
        cachedStripMetadata = prefs.getBoolean(KEY_STRIP_METADATA, true)
        cachedPolishUrls = prefs.getBoolean(KEY_POLISH_URLS, true)
        cachedFullScreen = prefs.getBoolean(KEY_FULL_SCREEN, false)
        cachedBlockTrackers = prefs.getBoolean(KEY_BLOCK_TRACKERS, true)
        cachedSecureScreen = prefs.getBoolean(KEY_SECURE_SCREEN, false)
        cachedThirdPartyCookies = prefs.getBoolean(KEY_THIRD_PARTY_COOKIES, false)
        cachedWebDarkMode = prefs.getBoolean(KEY_WEB_DARK_MODE, true)
        cachedDesktopDefault = prefs.getBoolean(KEY_DESKTOP_DEFAULT, false)
        cachedTabSleeping = prefs.getBoolean(KEY_TAB_SLEEPING, true)
        cachedPrewarmEngine = prefs.getBoolean(KEY_PREWARM_ENGINE, true)
        cachedCacheHygiene = prefs.getBoolean(KEY_CACHE_HYGIENE, true)
        cachedBiometricLock = prefs.getBoolean(KEY_BIOMETRIC_LOCK, false)
        cachedWipeOnTabClose = prefs.getBoolean(KEY_WIPE_ON_TAB_CLOSE, false)
        cachedConfirmExternalLinks = prefs.getBoolean(KEY_CONFIRM_EXTERNAL_LINKS, true)
        cachedExternalBrowserMode = prefs.getString(KEY_EXTERNAL_BROWSER_MODE, "ask") ?: "ask"
        cachedBackgroundAudio = prefs.getBoolean(KEY_BACKGROUND_AUDIO, false)
        cachedDynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)
        cachedTextZoom = prefs.getInt(KEY_TEXT_ZOOM, 100).coerceIn(50, 200)
        cachedAutoDismissCookieBanners = prefs.getBoolean(KEY_AUTO_DISMISS_COOKIE_BANNERS, false)
        cachedWebRtcBlock = prefs.getBoolean(KEY_WEBRTC_BLOCK, true)
        cachedClipboardProtection = prefs.getBoolean(KEY_CLIPBOARD_PROTECTION, false)
        cachedCustomTrackers = prefs.getStringSet(KEY_CUSTOM_TRACKERS, emptySet())?.toSet() ?: emptySet()
        TrackerBlocker.setCustomTrackerDomains(cachedCustomTrackers)
        cachedCobaltUrl = prefs.getString(KEY_COBALT_INSTANCE, DEFAULT_COBALT_INSTANCE)
            ?.takeIf { it.isNotBlank() }?.trim()?.trimEnd('/') ?: DEFAULT_COBALT_INSTANCE
    }

    companion object {
        private const val PREFS_NAME = "vault_browse_platforms"
        private const val KEY_PLATFORMS = "saved_platforms_list_v4"
        private const val KEY_STRIP_METADATA = "pref_strip_metadata"
        private const val KEY_POLISH_URLS = "pref_polish_urls"
        private const val KEY_FULL_SCREEN = "pref_full_screen_mode"
        private const val KEY_BLOCK_TRACKERS = "pref_block_trackers"
        private const val KEY_SECURE_SCREEN = "pref_secure_screen"
        private const val KEY_THIRD_PARTY_COOKIES = "pref_third_party_cookies"
        private const val KEY_WEB_DARK_MODE = "pref_web_dark_mode"
        private const val KEY_DESKTOP_DEFAULT = "pref_desktop_default"
        private const val KEY_TAB_SLEEPING = "pref_tab_sleeping"
        private const val KEY_PREWARM_ENGINE = "pref_prewarm_engine"
        private const val KEY_CACHE_HYGIENE = "pref_cache_hygiene"
        private const val KEY_BIOMETRIC_LOCK = "pref_biometric_lock"
        private const val KEY_WIPE_ON_TAB_CLOSE = "pref_wipe_on_tab_close"
        private const val KEY_CONFIRM_EXTERNAL_LINKS = "pref_confirm_external_links"
        private const val KEY_EXTERNAL_BROWSER_MODE = "pref_external_browser_mode"
        private const val KEY_BACKGROUND_AUDIO = "pref_background_audio"
        private const val KEY_DYNAMIC_COLOR = "pref_dynamic_color"
        private const val KEY_TEXT_ZOOM = "pref_text_zoom"
        private const val KEY_AUTO_DISMISS_COOKIE_BANNERS = "pref_auto_dismiss_cookie_banners"
        private const val KEY_WEBRTC_BLOCK = "pref_webrtc_block"
        private const val KEY_CLIPBOARD_PROTECTION = "pref_clipboard_protection"
        private const val KEY_CUSTOM_TRACKERS = "pref_custom_trackers"
        private const val KEY_COBALT_INSTANCE = "pref_cobalt_instance"
        const val DEFAULT_COBALT_INSTANCE = "https://cobalt.tools"

        val PRESET_PLATFORMS = listOf(
            // Social Networks
            Platform(
                id = "facebook",
                name = "Facebook",
                url = "https://m.facebook.com",
                iconType = "facebook",
                accentColor = "#1877F2",
                allowedDomains = listOf("facebook.com", "fbcdn.net", "m.facebook.com", "fb.watch", "fb.me"),
                category = PlatformCategory.SOCIAL
            ),
            Platform(
                id = "instagram",
                name = "Instagram",
                url = "https://www.instagram.com",
                iconType = "instagram",
                accentColor = "#E1306C",
                allowedDomains = listOf("instagram.com", "cdninstagram.com", "instagr.am"),
                category = PlatformCategory.SOCIAL
            ),
            Platform(
                id = "tiktok",
                name = "TikTok",
                url = "https://www.tiktok.com",
                iconType = "tiktok",
                accentColor = "#00F2FE",
                allowedDomains = listOf("tiktok.com", "tiktokcdn.com", "vm.tiktok.com", "vt.tiktok.com"),
                category = PlatformCategory.SOCIAL
            ),
            Platform(
                id = "reddit",
                name = "Reddit",
                url = "https://www.reddit.com",
                iconType = "reddit",
                accentColor = "#FF4500",
                allowedDomains = listOf("reddit.com", "redd.it", "redditmedia.com"),
                category = PlatformCategory.SOCIAL
            ),
            Platform(
                id = "x",
                name = "X",
                url = "https://x.com",
                iconType = "x",
                accentColor = "#F8FAFC",
                allowedDomains = listOf("x.com", "twitter.com", "twimg.com", "t.co"),
                category = PlatformCategory.SOCIAL
            ),
            Platform(
                id = "pinterest",
                name = "Pinterest",
                url = "https://www.pinterest.com",
                iconType = "pinterest",
                accentColor = "#E60023",
                allowedDomains = listOf("pinterest.com", "pinimg.com", "pin.it"),
                category = PlatformCategory.SOCIAL
            ),
            Platform(
                id = "linkedin",
                name = "LinkedIn",
                url = "https://www.linkedin.com",
                iconType = "linkedin",
                accentColor = "#0A66C2",
                allowedDomains = listOf("linkedin.com", "licdn.com", "lnkd.in"),
                category = PlatformCategory.SOCIAL
            ),
            Platform(
                id = "threads",
                name = "Threads",
                url = "https://www.threads.net",
                iconType = "threads",
                accentColor = "#FFFFFF",
                allowedDomains = listOf("threads.net"),
                category = PlatformCategory.SOCIAL
            ),
            Platform(
                id = "bluesky",
                name = "Bluesky",
                url = "https://bsky.app",
                iconType = "bluesky",
                accentColor = "#0085FF",
                allowedDomains = listOf("bsky.app", "bsky.social"),
                category = PlatformCategory.SOCIAL
            ),
            Platform(
                id = "mastodon",
                name = "Mastodon",
                url = "https://mastodon.social",
                iconType = "mastodon",
                accentColor = "#6364FF",
                allowedDomains = listOf("mastodon.social"),
                category = PlatformCategory.SOCIAL
            ),

            // Video & Streaming
            Platform(
                id = "youtube",
                name = "YouTube",
                url = "https://m.youtube.com",
                iconType = "youtube",
                accentColor = "#FF0000",
                allowedDomains = listOf("youtube.com", "googlevideo.com", "ytimg.com", "youtu.be", "m.youtube.com"),
                category = PlatformCategory.MEDIA
            ),
            Platform(
                id = "twitch",
                name = "Twitch",
                url = "https://m.twitch.tv",
                iconType = "twitch",
                accentColor = "#9146FF",
                allowedDomains = listOf("twitch.tv", "ttvnw.net", "jtvnw.net"),
                category = PlatformCategory.MEDIA
            ),

            // Shopping & Marketplaces
            Platform(
                id = "amazon",
                name = "Amazon",
                url = "https://www.amazon.com",
                iconType = "amazon",
                accentColor = "#FF9900",
                allowedDomains = listOf(
                    "amazon.com", "amazon.it", "amazon.de", "amazon.fr", "amazon.es",
                    "amazon.co.uk", "amazon.ca", "amazon.nl", "amazon.pl", "amazon.se",
                    "amazon.co.jp", "amzn.to", "amzn.eu", "a.co", "media-amazon.com",
                    "images-amazon.com"
                ),
                category = PlatformCategory.SHOPPING
            ),
            Platform(
                id = "vinted",
                name = "Vinted",
                url = "https://www.vinted.com",
                iconType = "vinted",
                accentColor = "#09B1BA",
                allowedDomains = listOf(
                    "vinted.com", "vinted.it", "vinted.fr", "vinted.de", "vinted.es",
                    "vinted.co.uk", "vinted.nl", "vinted.pl", "vinted.pt", "vinted.be",
                    "vinted.at", "vinted.lt"
                ),
                category = PlatformCategory.SHOPPING
            ),
            Platform(
                id = "wallapop",
                name = "Wallapop",
                url = "https://www.wallapop.com",
                iconType = "wallapop",
                accentColor = "#13C1AC",
                allowedDomains = listOf(
                    "wallapop.com", "es.wallapop.com", "it.wallapop.com",
                    "fr.wallapop.com", "uk.wallapop.com", "pt.wallapop.com"
                ),
                category = PlatformCategory.SHOPPING
            ),
            Platform(
                id = "aliexpress",
                name = "AliExpress",
                url = "https://www.aliexpress.com",
                iconType = "aliexpress",
                accentColor = "#FF4747",
                allowedDomains = listOf(
                    "aliexpress.com", "aliexpress.us", "aliexpress.ru",
                    "alicdn.com", "a.aliexpress.com", "s.click.aliexpress.com", "alipay.com"
                ),
                category = PlatformCategory.SHOPPING
            ),
            Platform(
                id = "ebay",
                name = "eBay",
                url = "https://www.ebay.com",
                iconType = "ebay",
                accentColor = "#E53238",
                allowedDomains = listOf(
                    "ebay.com", "ebay.it", "ebay.de", "ebay.fr", "ebay.es",
                    "ebay.co.uk", "ebay.ca", "ebay.com.au", "ebay.to",
                    "ebayimg.com", "ebaystatic.com"
                ),
                category = PlatformCategory.SHOPPING
            ),
            Platform(
                id = "zalando",
                name = "Zalando",
                url = "https://www.zalando.com",
                iconType = "zalando",
                accentColor = "#FF6900",
                allowedDomains = listOf(
                    "zalando.com", "zalando.it", "zalando.de", "zalando.fr", "zalando.es",
                    "zalando.co.uk", "zalando.nl", "zalando.be", "zalando.at", "zalando.ch",
                    "zalando.pl", "zalando.se", "zalando.dk", "zalando.fi", "zalando.no",
                    "zalando.cz", "zalando.ie", "zalando.ro", "zalando.hu", "zalando.sk",
                    "zalando.hr", "zalando.si", "zalando.lt", "zalando.lv", "zalando.ee",
                    "zalando.net", "zstatic.net", "ztat.net"
                ),
                category = PlatformCategory.SHOPPING
            ),
            Platform(
                id = "asos",
                name = "ASOS",
                url = "https://www.asos.com",
                iconType = "asos",
                accentColor = "#2D2D2D",
                allowedDomains = listOf(
                    "asos.com", "asos-media.com", "asosstatic.com", "as-img.com"
                ),
                category = PlatformCategory.SHOPPING
            )
        )

        private val PRESET_MAP: Map<String, Platform> by lazy {
            PRESET_PLATFORMS.associateBy { it.id }
        }

        fun normalizeUrl(urlString: String): String {
            val trimmed = urlString.trim()
            return when {
                trimmed.startsWith("https://", ignoreCase = true) -> trimmed
                trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.substring(7)
                else -> "https://$trimmed"
            }
        }

        fun findMatchingPlatform(platforms: List<Platform>, targetUrl: String): Platform? {
            val cleanUrl = normalizeUrl(targetUrl)
            val host = Platform.extractHost(cleanUrl) ?: return null
            for (i in platforms.indices) {
                val platform = platforms[i]
                if (platform.isHostAllowed(host)) {
                    return platform
                }
            }
            return null
        }

        fun findMatchingPreset(targetUrl: String): Platform? {
            return findMatchingPlatform(PRESET_PLATFORMS, targetUrl)
        }
    }

    fun getAllPlatforms(): List<Platform> {
        return cachedPlatformList ?: synchronized(currentPlatforms) {
            cachedPlatformList ?: currentPlatforms.toList().also {
                cachedPlatformList = it
                cachedPlatformMap = it.associateBy { p -> p.id }
            }
        }
    }

    fun getPresetCatalog(): List<Platform> = PRESET_PLATFORMS

    fun getPlatformById(id: String): Platform? {
        val map = cachedPlatformMap
        return if (map != null) {
            map[id]
        } else {
            getAllPlatforms()
            cachedPlatformMap?.get(id)
        }
    }

    fun addPlatform(platform: Platform): Boolean {
        return addPlatforms(listOf(platform)) > 0
    }

    fun addPlatforms(platformsToAdd: List<Platform>): Int {
        var addedCount = 0
        synchronized(currentPlatforms) {
            val existingIds = currentPlatforms.map { it.id }.toHashSet()
            for (p in platformsToAdd) {
                if (existingIds.add(p.id)) {
                    currentPlatforms.add(p)
                    addedCount++
                }
            }
        }
        if (addedCount > 0) {
            invalidatePlatformCache()
            savePlatforms()
        }
        return addedCount
    }

    fun addCustomPlatform(name: String, url: String, extraDomains: List<String> = emptyList()): Platform? {
        val trimmedUrl = url.trim()
        val host = try {
            URI(trimmedUrl).host?.lowercase()
        } catch (_: Exception) {
            null
        } ?: return null

        val domains = buildList {
            add(host)
            val rootHost = host.removePrefix("www.").removePrefix("m.")
            if (rootHost.isNotEmpty() && rootHost != host) {
                add(rootHost)
            }
            for (extra in extraDomains) {
                val cleaned = extra.trim().lowercase()
                    .removePrefix("https://").removePrefix("http://")
                    .substringBefore('/')
                if (cleaned.isNotEmpty() && !contains(cleaned)) {
                    add(cleaned)
                }
            }
        }

        val platform = Platform(
            id = "custom_" + UUID.randomUUID().toString().take(8),
            name = name.trim(),
            url = trimmedUrl,
            iconType = "globe",
            accentColor = "#38BDF8",
            allowedDomains = domains,
            isCustom = true,
            category = PlatformCategory.CUSTOM
        )

        synchronized(currentPlatforms) {
            currentPlatforms.add(platform)
        }
        invalidatePlatformCache()
        savePlatforms()
        return platform
    }

    fun updatePlatformDomains(platformId: String, rawDomains: List<String>): Platform? {
        val cleaned = rawDomains.mapNotNull { entry ->
            val domain = entry.trim().lowercase()
                .removePrefix("https://").removePrefix("http://")
                .substringBefore('/')
            domain.takeIf { it.isNotEmpty() }
        }.distinct()
        if (cleaned.isEmpty()) return null

        var updated: Platform? = null
        synchronized(currentPlatforms) {
            val index = currentPlatforms.indexOfFirst { it.id == platformId }
            if (index >= 0) {
                updated = currentPlatforms[index].copy(allowedDomains = cleaned)
                currentPlatforms[index] = updated!!
            }
        }
        if (updated != null) {
            invalidatePlatformCache()
            savePlatforms()
        }
        return updated
    }

    fun movePlatform(fromPosition: Int, toPosition: Int, persistImmediately: Boolean = true) {
        synchronized(currentPlatforms) {
            if (fromPosition < 0 || fromPosition >= currentPlatforms.size ||
                toPosition < 0 || toPosition >= currentPlatforms.size
            ) {
                return
            }
            if (fromPosition < toPosition) {
                for (i in fromPosition until toPosition) {
                    Collections.swap(currentPlatforms, i, i + 1)
                }
            } else {
                for (i in fromPosition downTo toPosition + 1) {
                    Collections.swap(currentPlatforms, i, i - 1)
                }
            }
        }
        invalidatePlatformCache()
        if (persistImmediately) {
            savePlatforms()
        }
    }

    fun persistPlatformsOrder() {
        savePlatforms()
    }

    fun deletePlatform(id: String): Boolean {
        val removed = synchronized(currentPlatforms) {
            currentPlatforms.removeAll { it.id == id }
        }
        if (removed) {
            invalidatePlatformCache()
            savePlatforms()
        }
        return removed
    }

    fun clearAllPlatforms() {
        synchronized(currentPlatforms) {
            currentPlatforms.clear()
        }
        invalidatePlatformCache()
        savePlatforms()
    }

    private fun invalidatePlatformCache() {
        cachedPlatformList = null
        cachedPlatformMap = null
    }

    fun isStripMetadataEnabled(): Boolean = cachedStripMetadata

    fun setStripMetadataEnabled(enabled: Boolean) {
        cachedStripMetadata = enabled
        prefs.edit { putBoolean(KEY_STRIP_METADATA, enabled) }
    }

    fun isPolishUrlsEnabled(): Boolean = cachedPolishUrls

    fun setPolishUrlsEnabled(enabled: Boolean) {
        cachedPolishUrls = enabled
        prefs.edit { putBoolean(KEY_POLISH_URLS, enabled) }
    }

    fun isFullScreenEnabled(): Boolean = cachedFullScreen

    fun setFullScreenEnabled(enabled: Boolean) {
        cachedFullScreen = enabled
        prefs.edit { putBoolean(KEY_FULL_SCREEN, enabled) }
    }

    fun isBlockTrackersEnabled(): Boolean = cachedBlockTrackers

    fun setBlockTrackersEnabled(enabled: Boolean) {
        cachedBlockTrackers = enabled
        prefs.edit { putBoolean(KEY_BLOCK_TRACKERS, enabled) }
    }

    fun isSecureScreenEnabled(): Boolean = cachedSecureScreen

    fun setSecureScreenEnabled(enabled: Boolean) {
        cachedSecureScreen = enabled
        prefs.edit { putBoolean(KEY_SECURE_SCREEN, enabled) }
    }

    fun isThirdPartyCookiesEnabled(): Boolean = cachedThirdPartyCookies

    fun setThirdPartyCookiesEnabled(enabled: Boolean) {
        cachedThirdPartyCookies = enabled
        prefs.edit { putBoolean(KEY_THIRD_PARTY_COOKIES, enabled) }
    }

    fun isWebDarkModeEnabled(): Boolean = cachedWebDarkMode

    fun setWebDarkModeEnabled(enabled: Boolean) {
        cachedWebDarkMode = enabled
        prefs.edit { putBoolean(KEY_WEB_DARK_MODE, enabled) }
    }

    fun isDesktopDefaultEnabled(): Boolean = cachedDesktopDefault

    fun setDesktopDefaultEnabled(enabled: Boolean) {
        cachedDesktopDefault = enabled
        prefs.edit { putBoolean(KEY_DESKTOP_DEFAULT, enabled) }
    }

    fun isTabSleepingEnabled(): Boolean = cachedTabSleeping

    fun setTabSleepingEnabled(enabled: Boolean) {
        cachedTabSleeping = enabled
        prefs.edit { putBoolean(KEY_TAB_SLEEPING, enabled) }
    }

    fun isPrewarmEngineEnabled(): Boolean = cachedPrewarmEngine

    fun setPrewarmEngineEnabled(enabled: Boolean) {
        cachedPrewarmEngine = enabled
        prefs.edit { putBoolean(KEY_PREWARM_ENGINE, enabled) }
    }

    fun isCacheHygieneEnabled(): Boolean = cachedCacheHygiene

    fun setCacheHygieneEnabled(enabled: Boolean) {
        cachedCacheHygiene = enabled
        prefs.edit { putBoolean(KEY_CACHE_HYGIENE, enabled) }
    }

    fun isBiometricLockEnabled(): Boolean = cachedBiometricLock

    fun setBiometricLockEnabled(enabled: Boolean) {
        cachedBiometricLock = enabled
        prefs.edit { putBoolean(KEY_BIOMETRIC_LOCK, enabled) }
    }

    fun isWipeOnTabCloseEnabled(): Boolean = cachedWipeOnTabClose

    fun setWipeOnTabCloseEnabled(enabled: Boolean) {
        cachedWipeOnTabClose = enabled
        prefs.edit { putBoolean(KEY_WIPE_ON_TAB_CLOSE, enabled) }
    }

    fun isConfirmExternalLinksEnabled(): Boolean = cachedConfirmExternalLinks

    fun setConfirmExternalLinksEnabled(enabled: Boolean) {
        cachedConfirmExternalLinks = enabled
        prefs.edit { putBoolean(KEY_CONFIRM_EXTERNAL_LINKS, enabled) }
    }

    fun getDefaultExternalBrowserMode(): String = cachedExternalBrowserMode

    fun setDefaultExternalBrowserMode(mode: String) {
        cachedExternalBrowserMode = mode
        prefs.edit { putString(KEY_EXTERNAL_BROWSER_MODE, mode) }
    }

    fun isBackgroundAudioEnabled(): Boolean = cachedBackgroundAudio

    fun setBackgroundAudioEnabled(enabled: Boolean) {
        cachedBackgroundAudio = enabled
        prefs.edit { putBoolean(KEY_BACKGROUND_AUDIO, enabled) }
    }

    fun isDynamicColorEnabled(): Boolean = cachedDynamicColor

    fun setDynamicColorEnabled(enabled: Boolean) {
        cachedDynamicColor = enabled
        prefs.edit { putBoolean(KEY_DYNAMIC_COLOR, enabled) }
    }

    fun getTextZoom(): Int = cachedTextZoom

    fun setTextZoom(zoom: Int) {
        val clamped = zoom.coerceIn(50, 200)
        cachedTextZoom = clamped
        prefs.edit { putInt(KEY_TEXT_ZOOM, clamped) }
    }

    fun isAutoDismissCookieBannersEnabled(): Boolean = cachedAutoDismissCookieBanners

    fun setAutoDismissCookieBannersEnabled(enabled: Boolean) {
        cachedAutoDismissCookieBanners = enabled
        prefs.edit { putBoolean(KEY_AUTO_DISMISS_COOKIE_BANNERS, enabled) }
    }

    fun isWebRtcBlockEnabled(): Boolean = cachedWebRtcBlock

    fun setWebRtcBlockEnabled(enabled: Boolean) {
        cachedWebRtcBlock = enabled
        prefs.edit { putBoolean(KEY_WEBRTC_BLOCK, enabled) }
    }

    fun isClipboardProtectionEnabled(): Boolean = cachedClipboardProtection

    fun setClipboardProtectionEnabled(enabled: Boolean) {
        cachedClipboardProtection = enabled
        prefs.edit { putBoolean(KEY_CLIPBOARD_PROTECTION, enabled) }
    }

    fun getCustomTrackers(): Set<String> = cachedCustomTrackers

    fun setCustomTrackers(domains: Set<String>) {
        val clean = domains.map { it.trim().lowercase().removePrefix("www.") }.filter { it.isNotBlank() }.toSet()
        cachedCustomTrackers = clean
        prefs.edit { putStringSet(KEY_CUSTOM_TRACKERS, clean) }
        TrackerBlocker.setCustomTrackerDomains(clean)
    }

    fun getCobaltInstanceUrl(): String = cachedCobaltUrl

    fun setCobaltInstanceUrl(url: String) {
        val clean = url.trim().trimEnd('/')
        val formatted = when {
            clean.isBlank() -> DEFAULT_COBALT_INSTANCE
            clean.startsWith("http://", ignoreCase = true) || clean.startsWith("https://", ignoreCase = true) -> clean
            else -> "https://$clean"
        }
        cachedCobaltUrl = formatted
        prefs.edit { putString(KEY_COBALT_INSTANCE, formatted) }
    }

    fun findMatchingPlatform(targetUrl: String): Platform? {
        return findMatchingPlatform(getAllPlatforms(), targetUrl)
    }

    fun findMatchingPreset(targetUrl: String): Platform? {
        return Companion.findMatchingPreset(targetUrl)
    }

    fun normalizeUrl(urlString: String): String = Companion.normalizeUrl(urlString)

    private fun loadPlatforms() {
        currentPlatforms.clear()
        val jsonString = prefs.getString(KEY_PLATFORMS, null)
        if (jsonString != null) {
            try {
                val array = JSONArray(jsonString)
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val id = obj.getString("id")
                    val name = obj.getString("name")
                    val url = obj.getString("url")
                    val iconType = obj.optString("iconType", "globe")
                    val accentColor = obj.optString("accentColor", "#0284C7")
                    val isCustom = obj.optBoolean("isCustom", false)
                    val presetFallbackCategory = PRESET_MAP[id]?.category ?: PlatformCategory.CUSTOM
                    val category = if (obj.has("category")) {
                        PlatformCategory.fromName(obj.optString("category"))
                    } else {
                        presetFallbackCategory
                    }

                    val domainsArray = obj.optJSONArray("allowedDomains")
                    val domains = mutableListOf<String>()
                    if (domainsArray != null) {
                        for (d in 0 until domainsArray.length()) {
                            domains.add(domainsArray.getString(d))
                        }
                    } else {
                        val host = try {
                            URI(url).host?.lowercase().orEmpty()
                        } catch (_: Exception) {
                            ""
                        }
                        if (host.isNotEmpty()) domains.add(host)
                    }

                    currentPlatforms.add(
                        Platform(
                            id = id,
                            name = name,
                            url = url,
                            iconType = iconType,
                            accentColor = accentColor,
                            allowedDomains = domains,
                            isCustom = isCustom,
                            category = category
                        )
                    )
                }
            } catch (_: Exception) {
                currentPlatforms.clear()
            }
        } else {
            // Fresh install starts with an empty vault; persist empty array so state is explicit
            savePlatforms()
        }
    }

    private fun savePlatforms() {
        val array = JSONArray()
        val snapshot = synchronized(currentPlatforms) { currentPlatforms.toList() }
        for (p in snapshot) {
            val obj = JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("url", p.url)
                put("iconType", p.iconType)
                put("accentColor", p.accentColor)
                put("isCustom", p.isCustom)
                put("category", p.category.name)

                val domainsArray = JSONArray()
                for (d in p.allowedDomains) {
                    domainsArray.put(d)
                }
                put("allowedDomains", domainsArray)
            }
            array.put(obj)
        }
        prefs.edit { putString(KEY_PLATFORMS, array.toString()) }
    }
}
