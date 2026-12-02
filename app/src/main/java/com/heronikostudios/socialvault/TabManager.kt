package com.heronikostudios.socialvault

import android.view.View
import android.webkit.WebView
import java.util.concurrent.ConcurrentHashMap

class TabManager {

    private val _tabs = mutableListOf<Tab>()
    private val webViewMap = ConcurrentHashMap<WebView, Tab>()
    val tabs: List<Tab> get() = _tabs.toList()

    fun findTabByWebView(webView: WebView?): Tab? =
        if (webView != null) webViewMap[webView] else null

    var activeTab: Tab? = null
        private set

    var onTabsChangedListener: (() -> Unit)? = null
    var onTabClosedListener: ((Tab) -> Unit)? = null

    fun addTab(tab: Tab): Tab {
        _tabs.add(tab)
        webViewMap[tab.webView] = tab
        selectTab(tab.id)
        onTabsChangedListener?.invoke()
        return tab
    }

    fun selectTab(tabId: String): Tab? {
        val target = _tabs.find { it.id == tabId } ?: return null

        // Pause the previous active tab
        if (activeTab != null && activeTab?.id != target.id) {
            activeTab?.webView?.apply {
                onPause()
                visibility = View.GONE
            }
        }

        activeTab = target
        if (target.isSleeping) {
            wakeTab(target)
        }
        target.webView.apply {
            visibility = View.VISIBLE
            onResume()
        }

        onTabsChangedListener?.invoke()
        return target
    }

    fun putTabToSleep(tab: Tab) {
        if (tab.isSleeping) return
        tab.currentUrl = tab.webView.url ?: tab.currentUrl
        tab.isSleeping = true
        tab.webView.apply {
            stopLoading()
            onPause()
            loadUrl("about:blank")
            clearHistory()
        }
    }

    fun wakeTab(tab: Tab) {
        if (!tab.isSleeping) return
        tab.isSleeping = false
        tab.webView.apply {
            onResume()
            loadUrl(tab.currentUrl)
        }
    }

    fun freezeInactiveTabs(activeId: String?, maxWarmCount: Int = 2) {
        val backgroundTabs = _tabs.filter { it.id != activeId && !it.isSleeping }
        if (backgroundTabs.size > maxWarmCount) {
            val toSleep = backgroundTabs.take(backgroundTabs.size - maxWarmCount)
            for (tab in toSleep) {
                putTabToSleep(tab)
            }
        }
    }

    fun freezeAllInactiveTabs() {
        for (tab in _tabs) {
            if (tab.id != activeTab?.id && !tab.isSleeping) {
                putTabToSleep(tab)
            }
        }
    }

    fun deselectCurrentTab() {
        activeTab?.webView?.apply {
            onPause()
            visibility = View.GONE
        }
        activeTab = null
        onTabsChangedListener?.invoke()
    }

    fun closeTab(tabId: String): Tab? {
        val index = _tabs.indexOfFirst { it.id == tabId }
        if (index == -1) return null

        val removed = _tabs.removeAt(index)
        webViewMap.remove(removed.webView)
        removed.webView.apply {
            stopLoading()
            visibility = View.GONE
            (parent as? android.view.ViewGroup)?.removeView(this)
            destroy()
        }

        if (removed.isEphemeral && removed.ephemeralProfileName != null) {
            PlatformStorageManager.destroyEphemeralProfile(removed.ephemeralProfileName)
        }

        if (activeTab?.id == tabId) {
            activeTab = if (_tabs.isNotEmpty()) {
                val nextIndex = (index - 1).coerceAtLeast(0)
                val nextTab = _tabs[nextIndex]
                nextTab.webView.apply {
                    visibility = View.VISIBLE
                    onResume()
                }
                nextTab
            } else {
                null
            }
        }

        onTabsChangedListener?.invoke()
        onTabClosedListener?.invoke(removed)
        return removed
    }

    fun closeAllTabs() {
        for (tab in _tabs) {
            tab.webView.apply {
                stopLoading()
                visibility = View.GONE
                (parent as? android.view.ViewGroup)?.removeView(this)
                destroy()
            }
            if (tab.isEphemeral && tab.ephemeralProfileName != null) {
                PlatformStorageManager.destroyEphemeralProfile(tab.ephemeralProfileName)
            }
            onTabClosedListener?.invoke(tab)
        }
        _tabs.clear()
        webViewMap.clear()
        activeTab = null
        onTabsChangedListener?.invoke()
    }

    val count: Int get() = _tabs.size
}
