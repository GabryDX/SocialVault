package com.heronikostudios.vaultbrowse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClipboardHelperTest {

    @Test
    fun autoClearDelay_isSixtySeconds() {
        assertEquals(60_000L, ClipboardHelper.AUTO_CLEAR_DELAY_MS)
    }

    @Test
    fun shouldClearClip_matchesOnlyIdenticalNonEmptyText() {
        assertTrue(ClipboardHelper.shouldClearClip("https://example.com", "https://example.com"))
        assertFalse(ClipboardHelper.shouldClearClip("https://other.com", "https://example.com"))
        assertFalse(ClipboardHelper.shouldClearClip("", "https://example.com"))
        assertFalse(ClipboardHelper.shouldClearClip(null, "https://example.com"))
    }
}
