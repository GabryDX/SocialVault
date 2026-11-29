package com.heronikostudios.socialvault

import android.webkit.WebView

data class Tab(
    val id: String,
    val platform: Platform,
    val webView: WebView,
    var title: String = platform.name,
    var currentUrl: String = platform.url,
    val isEphemeral: Boolean = false,
    val ephemeralProfileName: String? = null,
    var isDesktopMode: Boolean = false,
    var isSleeping: Boolean = false
)
