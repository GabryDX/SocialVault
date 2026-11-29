package com.heronikostudios.socialvault

import android.webkit.WebView
import java.util.Collections
import java.util.concurrent.atomic.AtomicInteger

data class Tab(
    val id: String,
    val platform: Platform,
    val webView: WebView,
    var title: String = platform.name,
    var currentUrl: String = platform.url,
    val isEphemeral: Boolean = false,
    val ephemeralProfileName: String? = null,
    var isDesktopMode: Boolean = false,
    var isSleeping: Boolean = false,
    val blockedTrackersCount: AtomicInteger = AtomicInteger(0),
    val blockedDomains: MutableSet<String> = Collections.synchronizedSet(mutableSetOf())
)
