package com.heronikostudios.socialvault

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinkHelperTest {

    @Test
    fun extractEmbeddedWebUrl_aliexpressGotoWithUrlParam() {
        val deepLink = "aliexpress://goto?url=https%3A%2F%2Fwww.aliexpress.com%2Fitem%2F100500123.html%3Fsku_id%3D456"
        val expected = "https://www.aliexpress.com/item/100500123.html?sku_id=456"
        assertEquals(expected, DeepLinkHelper.extractEmbeddedWebUrl(deepLink))
    }

    @Test
    fun extractEmbeddedWebUrl_targetUrlParam() {
        val deepLink = "myapp://open?target_url=https%3A%2F%2Fexample.com%2Fproduct%2F999"
        val expected = "https://example.com/product/999"
        assertEquals(expected, DeepLinkHelper.extractEmbeddedWebUrl(deepLink))
    }

    @Test
    fun extractEmbeddedWebUrl_aliexpressItemPath() {
        val deepLink = "aliexpress://item/100500987654.html?spm=a2g0o.home"
        val expected = "https://www.aliexpress.com/item/100500987654.html?spm=a2g0o.home"
        assertEquals(expected, DeepLinkHelper.extractEmbeddedWebUrl(deepLink))
    }

    @Test
    fun extractEmbeddedWebUrl_embeddedHttpsFallback() {
        val deepLink = "intent://path/prefix/https://m.aliexpress.com/item/123.html&extra=123"
        val expected = "https://m.aliexpress.com/item/123.html"
        assertEquals(expected, DeepLinkHelper.extractEmbeddedWebUrl(deepLink))
    }

    @Test
    fun extractEmbeddedWebUrl_nonHttpReturnsNull() {
        assertNull(DeepLinkHelper.extractEmbeddedWebUrl("aliexpress://home"))
        assertNull(DeepLinkHelper.extractEmbeddedWebUrl("myapp://action/do_something"))
        assertNull(DeepLinkHelper.extractEmbeddedWebUrl(""))
    }
}
