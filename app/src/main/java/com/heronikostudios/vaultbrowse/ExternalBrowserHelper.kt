package com.heronikostudios.vaultbrowse

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object ExternalBrowserHelper {

    // Chromium & Chrome incognito intent extras
    const val EXTRA_CHROME_INCOGNITO = "com.google.android.apps.chrome.EXTRA_OPEN_NEW_INCOGNITO_TAB"
    const val EXTRA_CHROMIUM_INCOGNITO = "org.chromium.chrome.browser.incognito_mode"
    const val EXTRA_CHROMIUM_INVOKER = "org.chromium.chrome.browser.incognito.invoker"

    // Mozilla Firefox / Fenix / GeckoView private browsing extras
    const val EXTRA_FIREFOX_PRIVATE = "private_browsing_mode"
    const val EXTRA_FIREFOX_PRIVATE_GECKO = "org.mozilla.firefox.PRIVATE_BROWSING_MODE"
    const val EXTRA_GECKOVIEW_PRIVATE = "org.mozilla.geckoview.EXTRA_PRIVATE_BROWSING_MODE"

    // Samsung Internet secret mode extras
    const val EXTRA_SAMSUNG_SECRET_MODE = "com.sec.android.app.sbrowser.secret_mode"
    const val EXTRA_SECRET_MODE = "secret_mode"

    // Known dedicated privacy browsers
    val KNOWN_PRIVACY_BROWSERS = listOf(
        "org.mozilla.focus",               // Firefox Focus
        "org.mozilla.klar",                // Firefox Klar
        "com.duckduckgo.mobile.android",   // DuckDuckGo Privacy Browser
        "org.torproject.torbrowser",       // Tor Browser
        "com.brave.browser",               // Brave Browser
        "org.bromite.bromite",             // Bromite
        "org.ungoogled.chromium"           // Ungoogled Chromium
    )

    fun createStandardBrowserIntent(url: String): Intent {
        val uri = Uri.parse(url)
        return Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            component = null
            selector = null
        }
    }

    fun createIncognitoBrowserIntent(url: String): Intent {
        val uri = Uri.parse(url)
        return Intent(Intent.ACTION_VIEW, uri).apply {
            addCategory(Intent.CATEGORY_BROWSABLE)
            component = null
            selector = null

            // Pass Chromium incognito extras
            putExtra(EXTRA_CHROME_INCOGNITO, true)
            putExtra(EXTRA_CHROMIUM_INCOGNITO, true)
            putExtra(EXTRA_CHROMIUM_INVOKER, 1)
            putExtra("com.android.chrome.invoked_from_app", false)

            // Pass Firefox private browsing extras
            putExtra(EXTRA_FIREFOX_PRIVATE, true)
            putExtra(EXTRA_FIREFOX_PRIVATE_GECKO, true)
            putExtra(EXTRA_GECKOVIEW_PRIVATE, true)

            // Pass Samsung secret mode extras
            putExtra(EXTRA_SAMSUNG_SECRET_MODE, true)
            putExtra(EXTRA_SECRET_MODE, true)
        }
    }

    fun findInstalledPrivacyBrowser(context: Context): String? {
        val pm = context.packageManager ?: return null
        for (pkg in KNOWN_PRIVACY_BROWSERS) {
            try {
                pm.getPackageInfo(pkg, 0)
                return pkg
            } catch (_: Exception) {}
        }
        return null
    }

    fun openInStandardBrowser(context: Context, url: String): Boolean {
        return try {
            val intent = createStandardBrowserIntent(url)
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            try {
                val intent = createStandardBrowserIntent(url)
                val chooser = Intent.createChooser(intent, context.getString(R.string.title_open_external_link))
                context.startActivity(chooser)
                true
            } catch (_: Exception) {
                Toast.makeText(context, R.string.toast_no_browser_found, Toast.LENGTH_SHORT).show()
                false
            }
        }
    }

    fun openInIncognitoBrowser(context: Context, url: String): Boolean {
        return try {
            val intent = createIncognitoBrowserIntent(url)
            val privacyPkg = findInstalledPrivacyBrowser(context)
            if (privacyPkg != null) {
                intent.setPackage(privacyPkg)
            }
            val chooser = Intent.createChooser(intent, context.getString(R.string.option_incognito_browser))
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            try {
                val fallbackIntent = createStandardBrowserIntent(url)
                val chooser = Intent.createChooser(fallbackIntent, context.getString(R.string.title_open_external_link))
                context.startActivity(chooser)
                true
            } catch (_: Exception) {
                Toast.makeText(context, R.string.toast_no_browser_found, Toast.LENGTH_SHORT).show()
                false
            }
        }
    }
}
