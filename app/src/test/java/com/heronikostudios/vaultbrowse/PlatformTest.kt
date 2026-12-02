package com.heronikostudios.vaultbrowse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlatformTest {

    @Test
    fun domainAllowed_matchesExactAndSubdomain() {
        val platform = Platform(
            id = "tiktok",
            name = "TikTok",
            url = "https://www.tiktok.com",
            iconType = "tiktok",
            allowedDomains = listOf("tiktok.com", "tiktokcdn.com"),
            category = PlatformCategory.SOCIAL
        )

        assertTrue(platform.isDomainAllowed("https://tiktok.com/@user"))
        assertTrue(platform.isDomainAllowed("https://www.tiktok.com/foryou"))
        assertTrue(platform.isDomainAllowed("https://v.tiktok.com/abc"))
        assertTrue(platform.isDomainAllowed("https://sf16-va.tiktokcdn.com/video.mp4"))

        assertFalse(platform.isDomainAllowed("https://evil-tiktok.com"))
        assertFalse(platform.isDomainAllowed("https://google.com"))
        assertFalse(platform.isDomainAllowed("https://facebook.com"))
    }

    @Test
    fun customPlatform_allowedDomainsDerivedFromUrl() {
        val platform = Platform(
            id = "custom_1",
            name = "Mastodon",
            url = "https://mastodon.social",
            iconType = "globe",
            isCustom = true
        )

        assertTrue(platform.isDomainAllowed("https://mastodon.social/explore"))
        assertTrue(platform.isDomainAllowed("https://files.mastodon.social/media.jpg"))
        assertFalse(platform.isDomainAllowed("https://twitter.com"))
    }

    @Test
    fun presetCatalog_containsSocialMediaAndShoppingCategories() {
        val presets = PlatformManager.PRESET_PLATFORMS
        val ids = presets.map { it.id }

        assertTrue(ids.containsAll(listOf("facebook", "youtube", "instagram", "tiktok", "reddit", "x")))
        assertTrue(ids.containsAll(listOf("amazon", "vinted", "wallapop", "aliexpress", "ebay", "zalando", "asos")))

        assertEquals(PlatformCategory.SHOPPING, presets.first { it.id == "amazon" }.category)
        assertEquals(PlatformCategory.SHOPPING, presets.first { it.id == "vinted" }.category)
        assertEquals(PlatformCategory.SHOPPING, presets.first { it.id == "zalando" }.category)
        assertEquals(PlatformCategory.SHOPPING, presets.first { it.id == "asos" }.category)
        assertEquals(PlatformCategory.MEDIA, presets.first { it.id == "youtube" }.category)
        assertEquals(PlatformCategory.SOCIAL, presets.first { it.id == "instagram" }.category)
        assertTrue(presets.first { it.id == "aliexpress" }.allowedDomains.contains("alipay.com"))
    }

    @Test
    fun domainAllowed_rejectsNonHttpSchemesAndMalformedUrls() {
        val platform = Platform(
            id = "tiktok",
            name = "TikTok",
            url = "https://www.tiktok.com",
            iconType = "tiktok",
            allowedDomains = listOf("tiktok.com", "tiktokcdn.com")
        )

        // Non-http schemes must be rejected
        assertFalse(platform.isDomainAllowed("file://tiktok.com/etc/hosts"))
        assertFalse(platform.isDomainAllowed("javascript:alert(1)"))
        assertFalse(platform.isDomainAllowed("content://com.android.providers.media/external"))
        assertFalse(platform.isDomainAllowed("data:text/html,<h1>test</h1>"))

        // Malformed or query with brackets should not throw and still be allowed if valid host
        assertTrue(platform.isDomainAllowed("https://tiktok.com/search?q=[music]"))
        assertFalse(platform.isDomainAllowed("https://evil.com/search?q=[music]"))
    }

    @Test
    fun normalizeUrl_addsHttpsWhenMissingAndTrims() {
        assertEquals("https://www.instagram.com/p/123", PlatformManager.normalizeUrl("www.instagram.com/p/123"))
        assertEquals("https://tiktok.com/@user", PlatformManager.normalizeUrl("   tiktok.com/@user   "))
        assertEquals("https://x.com/post", PlatformManager.normalizeUrl("http://x.com/post"))
        assertEquals("https://m.youtube.com", PlatformManager.normalizeUrl("https://m.youtube.com"))
    }

    @Test
    fun findMatchingPlatform_matchesSocialAndShoppingPresets() {
        val platforms = PlatformManager.PRESET_PLATFORMS

        // Social & video presets
        assertEquals("instagram", PlatformManager.findMatchingPlatform(platforms, "https://www.instagram.com/reel/C7abc/?igsh=123")?.id)
        assertEquals("instagram", PlatformManager.findMatchingPlatform(platforms, "https://instagr.am/p/C7xyz/")?.id)
        assertEquals("tiktok", PlatformManager.findMatchingPlatform(platforms, "https://www.tiktok.com/@user/video/123456789")?.id)
        assertEquals("tiktok", PlatformManager.findMatchingPlatform(platforms, "https://vm.tiktok.com/ZM8abc123/")?.id)
        assertEquals("youtube", PlatformManager.findMatchingPlatform(platforms, "https://www.youtube.com/watch?v=dQw4w9WgXcQ")?.id)
        assertEquals("youtube", PlatformManager.findMatchingPlatform(platforms, "https://youtu.be/dQw4w9WgXcQ")?.id)
        assertEquals("x", PlatformManager.findMatchingPlatform(platforms, "https://x.com/user/status/123456")?.id)
        assertEquals("x", PlatformManager.findMatchingPlatform(platforms, "https://t.co/xyz123")?.id)
        assertEquals("facebook", PlatformManager.findMatchingPlatform(platforms, "https://fb.watch/v/abc123xyz/")?.id)
        assertEquals("pinterest", PlatformManager.findMatchingPlatform(platforms, "https://pin.it/abcXYZ")?.id)
        assertEquals("linkedin", PlatformManager.findMatchingPlatform(platforms, "https://lnkd.in/gAbCdEf")?.id)
        assertEquals("reddit", PlatformManager.findMatchingPlatform(platforms, "https://redd.it/abc123xyz")?.id)

        // Shopping & marketplace presets (including regional TLDs and shorteners)
        assertEquals("amazon", PlatformManager.findMatchingPreset("https://www.amazon.it/dp/B08XYZ123")?.id)
        assertEquals("amazon", PlatformManager.findMatchingPreset("https://amzn.eu/d/abc123")?.id)
        assertEquals("vinted", PlatformManager.findMatchingPreset("https://www.vinted.it/items/123456")?.id)
        assertEquals("wallapop", PlatformManager.findMatchingPreset("https://es.wallapop.com/item/camera-123")?.id)
        assertEquals("aliexpress", PlatformManager.findMatchingPreset("https://www.aliexpress.com/item/100500123.html")?.id)
        assertEquals("ebay", PlatformManager.findMatchingPreset("https://www.ebay.de/itm/123456789")?.id)
        assertEquals("zalando", PlatformManager.findMatchingPreset("https://www.zalando.it/scarpe-uomo/")?.id)
        assertEquals("zalando", PlatformManager.findMatchingPreset("https://www.zalando.de/herrenbekleidung/")?.id)
        assertEquals("asos", PlatformManager.findMatchingPreset("https://www.asos.com/men/hoodies/")?.id)
    }

    @Test
    fun findMatchingPlatform_rejectsUnsupportedDomains() {
        val platforms = PlatformManager.PRESET_PLATFORMS

        assertNull(PlatformManager.findMatchingPlatform(platforms, "https://google.com"))
        assertNull(PlatformManager.findMatchingPlatform(platforms, "https://phishing-instagram.com/login"))
        assertNull(PlatformManager.findMatchingPlatform(platforms, "https://evil-amazon.com/dp/123"))
        assertNull(PlatformManager.findMatchingPlatform(platforms, "https://mybank.com/transfer"))
        assertNull(PlatformManager.findMatchingPlatform(platforms, "javascript:alert(1)"))
    }

    @Test
    fun cobaltInstance_defaultConstantIsValidUrl() {
        assertEquals("https://cobalt.tools", PlatformManager.DEFAULT_COBALT_INSTANCE)
    }

    @Test
    fun platformCategory_parsesCaseInsensitiveAndFallsBackToCustom() {
        assertEquals(PlatformCategory.SHOPPING, PlatformCategory.fromName("shopping"))
        assertEquals(PlatformCategory.SOCIAL, PlatformCategory.fromName("SOCIAL"))
        assertEquals(PlatformCategory.MEDIA, PlatformCategory.fromName("MEDIA"))
        assertEquals(PlatformCategory.CUSTOM, PlatformCategory.fromName("unknown"))
        assertEquals(PlatformCategory.CUSTOM, PlatformCategory.fromName(null))
        assertNotNull(PlatformCategory.SHOPPING.displayName)
    }

    @Test
    fun presets_haveValidHexAccentColors() {
        val presets = PlatformManager.PRESET_PLATFORMS
        val colors = presets.map { it.accentColor }
        assertTrue(colors.all { it.startsWith("#") && it.length == 7 })
    }
}
