package com.heronikostudios.vaultbrowse

import android.annotation.SuppressLint
import android.app.KeyguardManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentCallbacks2
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.ColorStateList
import android.content.res.Configuration
import com.google.android.material.color.DynamicColors
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.Editable
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextWatcher
import android.text.style.RelativeSizeSpan
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.WindowManager
import android.view.SoundEffectConstants
import android.view.inputmethod.InputMethodManager
import kotlin.math.hypot
import android.webkit.CookieManager
import android.webkit.GeolocationPermissions
import android.webkit.PermissionRequest
import android.webkit.RenderProcessGoneDetail
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.webkit.SafeBrowsingResponseCompat
import androidx.webkit.WebSettingsCompat
import androidx.webkit.WebViewClientCompat
import java.io.ByteArrayInputStream
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import com.google.android.material.checkbox.MaterialCheckBox
import androidx.webkit.ProfileStore
import androidx.webkit.WebViewCompat
import androidx.webkit.WebViewFeature
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import android.graphics.Color
import androidx.core.widget.doAfterTextChanged
import com.heronikostudios.vaultbrowse.databinding.ActivityMainBinding
import com.heronikostudios.vaultbrowse.databinding.DialogEditFavouriteBinding
import com.heronikostudios.vaultbrowse.databinding.DialogManageDomainsBinding
import com.heronikostudios.vaultbrowse.databinding.LayoutAddAppSheetBinding
import com.heronikostudios.vaultbrowse.databinding.LayoutCobaltSheetBinding
import com.heronikostudios.vaultbrowse.databinding.LayoutDownloadImagesSheetBinding
import com.heronikostudios.vaultbrowse.databinding.LayoutStoryDownloadSheetBinding
import com.heronikostudios.vaultbrowse.databinding.LayoutExternalLinkSheetBinding
import com.heronikostudios.vaultbrowse.databinding.LayoutFavouritesSheetBinding
import com.heronikostudios.vaultbrowse.databinding.LayoutQrCodeSheetBinding
import com.heronikostudios.vaultbrowse.databinding.LayoutReaderSheetBinding
import com.heronikostudios.vaultbrowse.databinding.LayoutSettingsSheetBinding
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import com.heronikostudios.vaultbrowse.databinding.LayoutTabSwitcherSheetBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : AppCompatActivity() {

    companion object {
        private const val DESKTOP_USER_AGENT =
            "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/130.0.0.0 Safari/537.36"
        private const val PRIVACY_INJECTION_SCRIPT =
            """(function(){try{if(!window.__gpc_injected){window.__gpc_injected=true;Object.defineProperty(navigator,'globalPrivacyControl',{value:true,writable:false,configurable:false});Object.defineProperty(navigator,'doNotTrack',{value:'1',writable:false,configurable:false});}if(!window.__sv_sensors_blocked){window.__sv_sensors_blocked=true;try{window.DeviceOrientationEvent=undefined;window.DeviceMotionEvent=undefined;window.AbsoluteOrientationSensor=undefined;window.RelativeOrientationSensor=undefined;window.Accelerometer=undefined;window.Gyroscope=undefined;window.Magnetometer=undefined;window.AmbientLightSensor=undefined;}catch(e){}}if(!document.getElementById('__sv_safe_area_fix')){const s=document.createElement('style');s.id='__sv_safe_area_fix';s.textContent=':root { --safe-area-inset-bottom: 0px !important; --sab: 0px !important; }';(document.head||document.documentElement).appendChild(s);}if(window.visualViewport&&!window.__sv_viewport_bound){window.__sv_viewport_bound=true;window.visualViewport.addEventListener('resize',function(){var a=document.activeElement;if(a&&(a.tagName==='INPUT'||a.tagName==='TEXTAREA'||a.isContentEditable)){if(a.scrollIntoViewIfNeeded){a.scrollIntoViewIfNeeded();}else{a.scrollIntoView({block:'nearest'});}}});}}catch(e){}})();"""
        private const val DETECT_VIDEO_ORIENTATION_SCRIPT =
            """(function(){try{var v=document.fullscreenElement||document.webkitFullscreenElement;if(!v||v.tagName!=='VIDEO'){var videos=document.getElementsByTagName('video');for(var i=0;i<videos.length;i++){if(!videos[i].paused&&videos[i].videoWidth>0&&videos[i].videoHeight>0){v=videos[i];break;}}if(!v&&videos.length>0&&videos[0].videoWidth>0&&videos[0].videoHeight>0){v=videos[0];}}if(v&&v.videoWidth>0&&v.videoHeight>0){return (v.videoWidth>=v.videoHeight)?'landscape':'portrait';}}catch(e){}return '';})();"""
        private const val ZOOM_UNLOCK_SCRIPT =
            """(function(){try{function u(){var vp=document.querySelector('meta[name="viewport"]');if(vp){var c=vp.getAttribute('content')||'';var n=c.replace(/user-scalable\s*=\s*(no|0)/gi,'user-scalable=yes').replace(/maximum-scale\s*=\s*[\d.]+/gi,'maximum-scale=5.0');if(!/user-scalable/i.test(n))n+=(n?',':'')+'user-scalable=yes';if(!/maximum-scale/i.test(n))n+=(n?',':'')+'maximum-scale=5.0';if(n!==c)vp.setAttribute('content',n);}}u();if(!window.__sv_zoom_obs&&document.head){window.__sv_zoom_obs=true;new MutationObserver(u).observe(document.head,{childList:true,subtree:true,attributes:true,attributeFilter:['content']});}}catch(e){}})();"""
        private const val WEBRTC_BLOCK_SCRIPT =
            """(function(){try{if(!window.__sv_webrtc_blocked){window.__sv_webrtc_blocked=true;window.RTCPeerConnection=undefined;window.webkitRTCPeerConnection=undefined;window.mozRTCPeerConnection=undefined;window.RTCDataChannel=undefined;if(navigator.mediaDevices&&navigator.mediaDevices.enumerateDevices){navigator.mediaDevices.enumerateDevices=function(){return Promise.resolve([]);};}}}catch(e){}})();"""
        private const val COOKIE_BANNER_DISMISS_SCRIPT =
            """(function(){try{if(!document.getElementById('__sv_cookie_dismiss_style')){const s=document.createElement('style');s.id='__sv_cookie_dismiss_style';s.textContent='#onetrust-banner-sdk,#onetrust-consent-sdk,.onetrust-pc-dark-filter,.qc-cmp2-container,#qc-cmp2-container,#truste-consent-track,.truste_overlay,.truste_box_overlay,#didomi-host,#CybotCookiebotDialog,#CybotCookiebotDialogBody,#usercentrics-root,.cmpbox,#cmpbox,div[id*="cookie-banner" i],div[id*="cookiebanner" i],div[id*="cookie-consent" i],div[class*="cookie-banner" i],div[class*="cookie-consent" i],div[class*="consent-banner" i]{display:none !important;opacity:0 !important;pointer-events:none !important;visibility:hidden !important;}html,body{overflow:auto !important;position:static !important;}';(document.head||document.documentElement).appendChild(s);}}catch(e){}})();"""
        private const val EXTRACT_READER_SCRIPT =
            """(function(){try{var title='';var h1=document.querySelector('h1');if(h1&&h1.innerText&&h1.innerText.trim().length>0){title=h1.innerText.trim();}else{title=document.title||'';}var byline='';var authorMeta=document.querySelector('meta[name="author"]')||document.querySelector('meta[property="article:author"]')||document.querySelector('meta[name="twitter:creator"]');if(authorMeta&&authorMeta.content){byline=authorMeta.content.trim();}else{var authorEl=document.querySelector('[rel="author"],.byline,.author,.entry-author,.post-author');if(authorEl&&authorEl.innerText){byline=authorEl.innerText.trim();}}var candidates=['article','[role="main"]','.post-content','.article-body','.entry-content','main','#content'];var articleEl=null;for(var i=0;i<candidates.length;i++){var el=document.querySelector(candidates[i]);if(el&&el.innerText&&el.innerText.trim().length>150){articleEl=el;break;}}if(!articleEl){articleEl=document.body;}if(!articleEl){return JSON.stringify({error:'no_content'});}var clone=articleEl.cloneNode(true);var unwanted=clone.querySelectorAll('script,style,iframe,nav,header,footer,noscript,svg,form,[role="navigation"],[role="banner"],[role="complementary"],.ads,.ad,.advertisement,.cookie-banner,#cookie-banner,.share-buttons,.comments');for(var k=0;k<unwanted.length;k++){if(unwanted[k].parentNode){unwanted[k].parentNode.removeChild(unwanted[k]);}}var blocks=clone.querySelectorAll('p,h1,h2,h3,h4,blockquote,li');var content=[];for(var j=0;j<blocks.length;j++){var t=blocks[j].innerText.trim();if(t.length>0){var tag=blocks[j].tagName.toLowerCase();if(tag.indexOf('h')===0){content.push('<h3>'+t+'</h3>');}else if(tag==='blockquote'){content.push('<blockquote>'+t+'</blockquote>');}else if(tag==='li'){content.push('• '+t+'<br/>');}else{content.push('<p>'+t+'</p>');}}}if(content.length===0&&clone.innerText.trim().length>50){var lines=clone.innerText.trim().split('\n');for(var m=0;m<lines.length;m++){var line=lines[m].trim();if(line.length>0){content.push('<p>'+line+'</p>');}}}return JSON.stringify({title:title,byline:byline,site:window.location.hostname,html:content.join('')});}catch(e){return JSON.stringify({error:e.toString()});}})();"""
    }

    private lateinit var binding: ActivityMainBinding
    private lateinit var platformManager: PlatformManager
    private val tabManager = TabManager()

    private lateinit var platformAdapter: PlatformAdapter
    private lateinit var favouritesManager: FavouritesManager
    private lateinit var dashboardFavouriteAdapter: FavouriteAdapter

    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null
    private var fileUploadCallback: ValueCallback<Array<Uri>>? = null
    private var isFullScreenMode: Boolean = false
    private var activeFavouritesSheetRefresh: (() -> Unit)? = null
    @Volatile private var innerContainerCanScrollUp: Boolean = false
    private var clipboardListener: ClipboardManager.OnPrimaryClipChangedListener? = null

    private val exportFavouritesLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            if (uri == null) return@registerForActivityResult
            val json = favouritesManager.exportToJson()
            val count = favouritesManager.getFavouritesCount()
            Thread {
                val ok = try {
                    contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                        out.flush()
                    } != null
                } catch (_: Exception) {
                    false
                }
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    val msg = if (ok) {
                        getString(R.string.toast_export_favourites_success, count)
                    } else {
                        getString(R.string.toast_export_favourites_failed)
                    }
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                }
            }.start()
        }

    private val importFavouritesLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri == null) return@registerForActivityResult
            Thread {
                val maxBytes = 5L * 1024L * 1024L
                var tooLarge = false
                val jsonContent = try {
                    contentResolver.openInputStream(uri)?.use { input ->
                        val buffer = ByteArray(8192)
                        val out = java.io.ByteArrayOutputStream()
                        var total = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            total += read
                            if (total > maxBytes) {
                                tooLarge = true
                                break
                            }
                            out.write(buffer, 0, read)
                        }
                        if (tooLarge) null else out.toString(Charsets.UTF_8.name())
                    }
                } catch (_: Exception) {
                    null
                }
                runOnUiThread {
                    if (isFinishing || isDestroyed) return@runOnUiThread
                    if (tooLarge) {
                        Toast.makeText(this, R.string.toast_import_favourites_too_large, Toast.LENGTH_SHORT).show()
                    } else if (jsonContent.isNullOrBlank()) {
                        Toast.makeText(this, R.string.toast_import_favourites_failed, Toast.LENGTH_SHORT).show()
                    } else {
                        handleImportedFavouritesJson(jsonContent)
                    }
                }
            }.start()
        }

    private val fileChooserLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val uris = WebChromeClient.FileChooserParams.parseResult(result.resultCode, result.data)
            if (uris != null && uris.isNotEmpty() && platformManager.isStripMetadataEnabled()) {
                binding.progressBar.visibility = View.VISIBLE
                Thread {
                    var strippedCount = 0
                    val processedUris = uris.map { uri ->
                        val res = MetadataStripper.stripImageMetadata(this, uri)
                        if (res.wasStripped) strippedCount++
                        res.uri
                    }.toTypedArray()

                    runOnUiThread {
                        binding.progressBar.visibility = View.GONE
                        if (strippedCount > 0) {
                            val msg = if (strippedCount == 1) {
                                "EXIF metadata stripped from photo"
                            } else {
                                "EXIF metadata stripped from $strippedCount photos"
                            }
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                        fileUploadCallback?.onReceiveValue(processedUris)
                        fileUploadCallback = null
                    }
                }.start()
            } else {
                fileUploadCallback?.onReceiveValue(uris)
                fileUploadCallback = null
            }
        }

    private var isVaultLocked: Boolean = false
    private var isAuthenticating: Boolean = false

    private val vaultAuthLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            isAuthenticating = false
            if (result.resultCode == RESULT_OK) {
                isVaultLocked = false
            } else {
                finish()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        platformManager = PlatformManager(this)
        if (platformManager.isDynamicColorEnabled() && DynamicColors.isDynamicColorAvailable()) {
            DynamicColors.applyToActivityIfAvailable(this)
        }
        installSplashScreen()
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val params = window.attributes
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else {
                params.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            window.attributes = params
        }

        favouritesManager = FavouritesManager(this)
        favouritesManager.addChangeListener {
            runOnUiThread {
                updateDashboardFavourites()
                updateFavouriteButtonState()
            }
        }
        applySecureScreenMode(platformManager.isSecureScreenEnabled())
        updateClipboardProtectionListener(platformManager.isClipboardProtectionEnabled())

        if (WebViewFeature.isFeatureSupported(WebViewFeature.START_SAFE_BROWSING)) {
            @Suppress("DEPRECATION")
            WebViewCompat.startSafeBrowsing(this) { _ -> }
        }

        PlatformStorageManager.cleanOrphanedBurnerProfiles()

        Thread { MetadataStripper.cleanOldCache(this) }.start()

        if (platformManager.isPrewarmEngineEnabled()) {
            prewarmChromiumEngine()
        }

        if (platformManager.isCacheHygieneEnabled()) {
            Thread { PlatformStorageManager.performCacheHygiene(this) }.start()
        }

        setupInsets()
        setupDashboard()
        setupBottomNav()
        setupSwipeRefresh()
        setupBackNavigation()
        setupTabListener()

        setupFullScreenControls()
        setupFindInPage()

        AppShortcutHelper.updateDynamicShortcuts(this, platformManager.getAllPlatforms())

        showDashboard()
        handleIncomingIntent(intent)

        if (platformManager.isBiometricLockEnabled()) {
            isVaultLocked = true
            checkVaultLock()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    @Suppress("DEPRECATION")
    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW || level >= ComponentCallbacks2.TRIM_MEMORY_BACKGROUND) {
            if (platformManager.isTabSleepingEnabled()) {
                tabManager.freezeAllInactiveTabs()
            }
        }
    }

    private fun checkVaultLock() {
        if (!platformManager.isBiometricLockEnabled() || !isVaultLocked || isAuthenticating) return
        val keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        if (keyguardManager?.isDeviceSecure != true) {
            isVaultLocked = false
            return
        }

        @Suppress("DEPRECATION")
        val intent = keyguardManager.createConfirmDeviceCredentialIntent(
            "VaultBrowse Locked",
            "Authenticate with fingerprint, face, or PIN to unlock your vault"
        )
        if (intent != null) {
            isAuthenticating = true
            vaultAuthLauncher.launch(intent)
        } else {
            isVaultLocked = false
        }
    }

    private fun prewarmChromiumEngine() {
        Thread {
            try {
                val platforms = platformManager.getAllPlatforms()
                for (platform in platforms) {
                    try {
                        val host = Uri.parse(platform.url).host
                        if (!host.isNullOrBlank()) {
                            java.net.InetAddress.getAllByName(host)
                        }
                    } catch (_: Exception) {}
                }
            } catch (_: Exception) {}
        }.start()

        try {
            WebView.setWebContentsDebuggingEnabled(false)
        } catch (_: Exception) {}
    }

    private var cachedCutoutTop = 0
    private var isImeVisible: Boolean = false

    private fun updateBottomNavVisibility() {
        val shouldShow = !isImeVisible && !isFullScreenMode && customView == null
        binding.bottomNavBar.visibility = if (shouldShow) View.VISIBLE else View.GONE
    }

    private fun setupInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.rootLayout) { view, insets ->
            val cutout = insets.getInsets(WindowInsetsCompat.Type.displayCutout())
            val directCutoutTop = maxOf(cutout.top, insets.displayCutout?.safeInsetTop ?: 0)
            if (directCutoutTop > 0) {
                cachedCutoutTop = maxOf(cachedCutoutTop, directCutoutTop)
            }

            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val navBars = insets.getInsets(WindowInsetsCompat.Type.navigationBars())
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            val previouslyImeVisible = isImeVisible
            isImeVisible = insets.isVisible(WindowInsetsCompat.Type.ime()) || (imeInsets.bottom > navBars.bottom)
            updateBottomNavVisibility()

            if (!previouslyImeVisible && isImeVisible) {
                view.postDelayed({
                    tabManager.activeTab?.webView?.evaluateJavascript(
                        """(function(){var a=document.activeElement;if(a&&(a.tagName==='INPUT'||a.tagName==='TEXTAREA'||a.isContentEditable)){if(a.scrollIntoViewIfNeeded){a.scrollIntoViewIfNeeded();}else{a.scrollIntoView({block:'nearest'});}}})();""",
                        null
                    )
                }, 150)
            }

            if (isFullScreenMode && tabManager.activeTab != null) {
                val topPadding = if (directCutoutTop > 0) directCutoutTop else cachedCutoutTop
                val leftPadding = maxOf(navBars.left, cutout.left)
                val rightPadding = maxOf(navBars.right, cutout.right)
                val bottomPadding = if (isImeVisible) {
                    maxOf(imeInsets.bottom, navBars.bottom, cutout.bottom)
                } else {
                    maxOf(navBars.bottom, cutout.bottom)
                }
                view.setPadding(leftPadding, topPadding, rightPadding, bottomPadding)
            } else {
                val topPadding = systemBars.top
                val leftPadding = systemBars.left
                val rightPadding = systemBars.right
                val bottomPadding = if (isImeVisible) {
                    maxOf(imeInsets.bottom, systemBars.bottom)
                } else {
                    systemBars.bottom
                }
                view.setPadding(leftPadding, topPadding, rightPadding, bottomPadding)
            }
            WindowInsetsCompat.CONSUMED
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.webViewContainer) { _, _ ->
            WindowInsetsCompat.CONSUMED
        }
    }

    private fun setupDashboard() {
        platformAdapter = PlatformAdapter(
            platforms = platformManager.getAllPlatforms().toMutableList(),
            onPlatformClick = { platform ->
                openPlatformInNewTab(platform)
            },
            onPlatformOptionsClick = { platform, anchorView ->
                showPlatformOptions(platform, anchorView)
            }
        )

        val touchHelper = ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN or ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT,
            0
        ) {
            @Suppress("DEPRECATION")
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val fromPos = viewHolder.adapterPosition
                val toPos = target.adapterPosition
                if (fromPos != RecyclerView.NO_POSITION && toPos != RecyclerView.NO_POSITION) {
                    platformAdapter.onItemMove(fromPos, toPos)
                    platformManager.movePlatform(fromPos, toPos, persistImmediately = false)
                    return true
                }
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // Drag only
            }

            override fun onSelectedChanged(viewHolder: RecyclerView.ViewHolder?, actionState: Int) {
                super.onSelectedChanged(viewHolder, actionState)
                if (actionState == ItemTouchHelper.ACTION_STATE_DRAG) {
                    viewHolder?.itemView?.animate()?.scaleX(1.05f)?.scaleY(1.05f)?.setDuration(150)?.start()
                }
            }

            override fun clearView(recyclerView: RecyclerView, viewHolder: RecyclerView.ViewHolder) {
                super.clearView(recyclerView, viewHolder)
                viewHolder.itemView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(150).start()
                platformManager.persistPlatformsOrder()
            }
        })

        binding.rvPlatformsGrid.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = platformAdapter
            setHasFixedSize(false)
        }
        touchHelper.attachToRecyclerView(binding.rvPlatformsGrid)

        binding.btnBrowseCatalogDashboard.setOnClickListener {
            showPresetCatalogSheet()
        }
        binding.btnEmptyBrowseCatalog.setOnClickListener {
            showPresetCatalogSheet()
        }
        binding.btnEmptyAddCustom.setOnClickListener {
            showAddPlatformDialog()
        }
        updatePlatformsEmptyState()

        dashboardFavouriteAdapter = FavouriteAdapter(
            favourites = emptyList(),
            platformManager = platformManager,
            onFavouriteClick = { fav ->
                openFavourite(fav)
            },
            onFavouriteOptionsClick = { fav, anchorView ->
                showFavouriteItemOptions(fav, anchorView, onUpdated = {
                    updateDashboardFavourites()
                })
            }
        )

        binding.rvDashboardFavourites.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = dashboardFavouriteAdapter
            setHasFixedSize(false)
        }

        binding.btnViewAllFavourites.setOnClickListener {
            showFavouritesSheet()
        }

        binding.btnImportFavouritesEmpty.setOnClickListener {
            launchImportFavourites()
        }

        binding.btnFavourite.setOnClickListener {
            toggleFavouriteCurrentPage()
        }

        binding.btnFavourite.setOnLongClickListener {
            val currentTab = tabManager.activeTab
            val currentUrl = currentTab?.webView?.url ?: currentTab?.currentUrl
            val fav = favouritesManager.getFavouriteForUrl(currentUrl)
            if (fav != null) {
                showEditFavouriteDialog(fav) {
                    updateDashboardFavourites()
                    updateFavouriteButtonState()
                }
            } else {
                showFavouritesSheet()
            }
            true
        }

        updateDashboardFavourites()

        val headerScrollListener = View.OnClickListener {
            val activeWeb = tabManager.activeTab?.webView
            if (activeWeb != null && binding.webViewContainer.visibility == View.VISIBLE) {
                activeWeb.evaluateJavascript("window.scrollTo({top: 0, behavior: 'smooth'});", null)
            }
        }
        binding.tvHeaderTitle.setOnClickListener(headerScrollListener)
        binding.tvHeaderSubtitle.setOnClickListener {
            val activeTab = tabManager.activeTab
            if (activeTab != null && binding.webViewContainer.visibility == View.VISIBLE && activeTab.blockedTrackersCount.get() > 0) {
                showPrivacyShieldSheet(activeTab)
            } else {
                headerScrollListener.onClick(it)
            }
        }

        binding.btnShareLink.setOnClickListener {
            shareCurrentLink(copyOnly = false)
        }

        binding.btnShareLink.setOnLongClickListener {
            shareCurrentLink(copyOnly = true)
            true
        }

        binding.btnOpenLink.setOnClickListener {
            showOpenUrlDialog()
        }

        binding.btnAddPlatform.setOnClickListener {
            showPresetCatalogSheet()
        }

        binding.btnAddPlatform.setOnLongClickListener {
            showAddPlatformDialog()
            true
        }

        binding.btnMoreMenu.setOnClickListener { view ->
            val popup = PopupMenu(this, view)
            popup.menuInflater.inflate(R.menu.menu_dashboard, popup.menu)
            val isTabOpen = (tabManager.activeTab != null)
            popup.menu.findItem(R.id.menu_share_link)?.isVisible = isTabOpen
            popup.menu.findItem(R.id.menu_copy_link)?.isVisible = isTabOpen
            popup.menu.findItem(R.id.menu_qr_code)?.isVisible = isTabOpen
            popup.menu.findItem(R.id.menu_open_in_browser)?.isVisible = isTabOpen
            popup.menu.findItem(R.id.menu_full_screen)?.apply {
                isChecked = if (isTabOpen) isFullScreenMode else platformManager.isFullScreenEnabled()
            }
            val currentUrl = tabManager.activeTab?.webView?.url ?: tabManager.activeTab?.currentUrl
            val isFav = favouritesManager.isFavourite(currentUrl)
            popup.menu.findItem(R.id.menu_toggle_favourite)?.apply {
                isVisible = isTabOpen
                title = if (isFav) getString(R.string.action_unfavourite) else getString(R.string.action_favourite)
                setIcon(if (isFav) R.drawable.ic_star else R.drawable.ic_star_border)
            }
            popup.menu.findItem(R.id.menu_download_images)?.isVisible = isTabOpen
            popup.menu.findItem(R.id.menu_download_video)?.isVisible = isTabOpen
            popup.menu.findItem(R.id.menu_find_in_page)?.isVisible = isTabOpen
            popup.menu.findItem(R.id.menu_reader_mode)?.isVisible = isTabOpen
            popup.menu.findItem(R.id.menu_desktop_site)?.apply {
                isVisible = isTabOpen
                isChecked = tabManager.activeTab?.isDesktopMode ?: false
            }
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    R.id.menu_share_link -> {
                        shareCurrentLink(copyOnly = false)
                        true
                    }
                    R.id.menu_copy_link -> {
                        shareCurrentLink(copyOnly = true)
                        true
                    }
                    R.id.menu_qr_code -> {
                        showQrCodeSheet()
                        true
                    }
                    R.id.menu_open_in_browser -> {
                        val activeUrl = tabManager.activeTab?.webView?.url ?: tabManager.activeTab?.currentUrl
                        if (!activeUrl.isNullOrBlank()) {
                            showExternalLinkSheet(activeUrl)
                        }
                        true
                    }
                    R.id.menu_toggle_favourite -> {
                        toggleFavouriteCurrentPage()
                        true
                    }
                    R.id.menu_view_favourites -> {
                        showFavouritesSheet()
                        true
                    }
                    R.id.menu_open_url -> {
                        showOpenUrlDialog()
                        true
                    }
                    R.id.menu_full_screen -> {
                        val isTabOpen = (tabManager.activeTab != null)
                        val newState = if (isTabOpen) !isFullScreenMode else !platformManager.isFullScreenEnabled()
                        platformManager.setFullScreenEnabled(newState)
                        item.isChecked = newState
                        if (isTabOpen) {
                            applyFullScreenMode(newState, showToast = true)
                        } else {
                            val msg = if (newState) getString(R.string.toast_full_screen_enabled) else getString(R.string.toast_full_screen_disabled)
                            Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        }
                        true
                    }
                    R.id.menu_download_images -> {
                        tabManager.activeTab?.webView?.let { extractAndDownloadImages(it) }
                        true
                    }
                    R.id.menu_download_video -> {
                        tabManager.activeTab?.webView?.let { extractAndDownloadVideo(it) }
                        true
                    }
                    R.id.menu_find_in_page -> {
                        showFindInPage()
                        true
                    }
                    R.id.menu_reader_mode -> {
                        showReaderMode()
                        true
                    }
                    R.id.menu_desktop_site -> {
                        val tab = tabManager.activeTab ?: return@setOnMenuItemClickListener true
                        val newMode = !tab.isDesktopMode
                        tab.isDesktopMode = newMode
                        item.isChecked = newMode
                        applyDesktopMode(tab.webView, newMode)
                        tab.webView.reload()
                        val msg = if (newMode) getString(R.string.toast_desktop_site_enabled) else getString(R.string.toast_desktop_site_disabled)
                        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
                        true
                    }
                    R.id.menu_settings -> {
                        showSettingsSheet()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }
    }

    private fun setupBottomNav() {
        binding.btnNavHome.setOnClickListener {
            showDashboard()
        }

        binding.btnNavBack.setOnClickListener {
            val activeTab = tabManager.activeTab
            if (activeTab?.webView?.canGoBack() == true) {
                activeTab.webView.goBack()
            } else if (activeTab != null) {
                showDashboard()
            }
        }

        binding.btnNavForward.setOnClickListener {
            tabManager.activeTab?.webView?.let {
                if (it.canGoForward()) it.goForward()
            }
        }

        binding.btnNavRefresh.setOnClickListener {
            tabManager.activeTab?.webView?.reload()
        }

        binding.btnNavTabsContainer.setOnClickListener {
            showTabSwitcherDialog()
        }

        setupBottomNavSwipeGestures()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupBottomNavSwipeGestures() {
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var startX = 0f
        var startY = 0f
        var isHorizontalSwipe = false
        val swipeThreshold = 70 * resources.displayMetrics.density

        val touchListener = View.OnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startX = event.rawX
                    startY = event.rawY
                    isHorizontalSwipe = false
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - startX
                    val dy = event.rawY - startY
                    if (!isHorizontalSwipe && Math.abs(dx) > touchSlop * 2 && Math.abs(dx) > Math.abs(dy) * 1.5f) {
                        isHorizontalSwipe = true
                        val cancelEvent = MotionEvent.obtain(event).apply { action = MotionEvent.ACTION_CANCEL }
                        v.onTouchEvent(cancelEvent)
                        cancelEvent.recycle()
                    }
                    isHorizontalSwipe
                }
                MotionEvent.ACTION_UP -> {
                    if (isHorizontalSwipe) {
                        val dx = event.rawX - startX
                        if (Math.abs(dx) >= swipeThreshold) {
                            switchToAdjacentTab(isNext = (dx < 0))
                        }
                        true
                    } else {
                        false
                    }
                }
                MotionEvent.ACTION_CANCEL -> {
                    isHorizontalSwipe = false
                    false
                }
                else -> false
            }
        }

        binding.bottomNavBar.setOnTouchListener(touchListener)
        binding.btnNavHome.setOnTouchListener(touchListener)
        binding.btnNavBack.setOnTouchListener(touchListener)
        binding.btnNavForward.setOnTouchListener(touchListener)
        binding.btnNavRefresh.setOnTouchListener(touchListener)
        binding.btnNavTabsContainer.setOnTouchListener(touchListener)
    }

    private fun switchToAdjacentTab(isNext: Boolean) {
        val tabs = tabManager.tabs
        if (tabs.isEmpty()) return
        if (tabs.size == 1) {
            val tab = tabs[0]
            if (tabManager.activeTab?.id != tab.id) {
                switchToTab(tab)
            }
            return
        }

        val currentIndex = tabs.indexOfFirst { it.id == tabManager.activeTab?.id }
        val targetIndex = if (currentIndex == -1) {
            0
        } else if (isNext) {
            (currentIndex + 1) % tabs.size
        } else {
            (currentIndex - 1 + tabs.size) % tabs.size
        }

        val targetTab = tabs[targetIndex]
        switchToTab(targetTab)

        binding.bottomNavBar.performHapticFeedback(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                HapticFeedbackConstants.GESTURE_END
            } else {
                HapticFeedbackConstants.CLOCK_TICK
            }
        )

        val msg = "Tab ${targetIndex + 1}/${tabs.size}: ${targetTab.platform.name}"
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setColorSchemeColors(getColor(R.color.accent))
        binding.swipeRefreshLayout.setProgressBackgroundColorSchemeColor(getColor(R.color.surface))
        binding.swipeRefreshLayout.setOnRefreshListener {
            binding.swipeRefreshLayout.performHapticFeedback(
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    HapticFeedbackConstants.CONFIRM
                } else {
                    HapticFeedbackConstants.VIRTUAL_KEY
                }
            )
            val webView = tabManager.activeTab?.webView
            if (webView != null) {
                webView.reload()
            } else {
                binding.swipeRefreshLayout.isRefreshing = false
            }
        }
        binding.swipeRefreshLayout.setOnChildScrollUpCallback { _, _ ->
            val webView = tabManager.activeTab?.webView
            webView != null && (
                webView.scrollY > 0 ||
                    webView.canScrollVertically(-1) ||
                    innerContainerCanScrollUp
                )
        }
    }

    private fun setupTabListener() {
        tabManager.onTabsChangedListener = {
            updateTabBadge()
            updateNavButtons()
        }
        tabManager.onTabClosedListener = { tab ->
            if (!tab.isEphemeral && platformManager.isWipeOnTabCloseEnabled()) {
                PlatformStorageManager.wipeDataForPlatform(this, tab.platform)
            }
        }
    }

    private fun updateTabBadge() {
        binding.tvTabCountBadge.text = tabManager.count.toString()
    }

    private fun updateNavButtons() {
        val active = tabManager.activeTab
        val isInTab = active != null

        val canGoBack = active?.webView?.canGoBack() == true
        val canGoForward = active?.webView?.canGoForward() == true

        binding.btnNavBack.alpha = if (isInTab) (if (canGoBack) 1.0f else 0.5f) else 0.3f
        binding.btnNavForward.alpha = if (isInTab && canGoForward) 1.0f else 0.3f
        binding.btnNavRefresh.alpha = if (isInTab) 1.0f else 0.3f

        binding.btnNavHome.setColorFilter(
            getColor(if (!isInTab) R.color.accent else R.color.on_surface)
        )
    }

    private fun updatePlatformsEmptyState() {
        val isEmpty = platformManager.getAllPlatforms().isEmpty()
        binding.cardPlatformsEmpty.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.rvPlatformsGrid.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.tvDragHint.visibility = if (isEmpty) View.GONE else View.VISIBLE
        binding.btnBrowseCatalogDashboard.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }

    private fun showDashboard() {
        hideFindInPage()
        tabManager.deselectCurrentTab()
        applyFullScreenMode(false)
        applyPlatformAccent(null)
        binding.webViewContainer.visibility = View.GONE
        binding.dashboardView.visibility = View.VISIBLE
        binding.btnShareLink.visibility = View.GONE
        binding.btnFavourite.visibility = View.GONE
        binding.btnOpenLink.visibility = View.VISIBLE
        binding.btnAddPlatform.visibility = View.VISIBLE
        binding.tvHeaderTitle.text = getString(R.string.app_name)
        binding.tvHeaderSubtitle.text = "Private & Sandboxed Web Apps"
        binding.progressBar.visibility = View.GONE
        binding.swipeRefreshLayout.isRefreshing = false
        updateNavButtons()
        updatePlatformsEmptyState()
        updateDashboardFavourites()
    }

    private fun applyPlatformAccent(platform: Platform?) {
        val accentColor = if (platform != null) {
            try {
                Color.parseColor(platform.accentColor)
            } catch (e: Exception) {
                ContextCompat.getColor(this, R.color.accent)
            }
        } else {
            ContextCompat.getColor(this, R.color.accent)
        }

        binding.progressBar.progressTintList = ColorStateList.valueOf(accentColor)
        binding.swipeRefreshLayout.setColorSchemeColors(accentColor)
    }

    private fun openPlatformInNewTab(
        platform: Platform,
        targetUrl: String? = null,
        isEphemeral: Boolean = false
    ) {
        val urlToLoad = targetUrl ?: platform.url
        val ephemeralProfileName = if (isEphemeral) {
            PlatformStorageManager.generateBurnerProfileName()
        } else {
            null
        }
        val webView = createConfiguredWebView(platform, isEphemeral, ephemeralProfileName)
        val defaultDesktop = platformManager.isDesktopDefaultEnabled()
        applyDesktopMode(webView, defaultDesktop)
        val tab = Tab(
            id = UUID.randomUUID().toString(),
            platform = platform,
            webView = webView,
            title = if (isEphemeral) "🔥 ${platform.name}" else platform.name,
            currentUrl = urlToLoad,
            isEphemeral = isEphemeral,
            ephemeralProfileName = ephemeralProfileName,
            isDesktopMode = defaultDesktop
        )

        binding.webViewHolder.addView(
            webView,
            0,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        tabManager.addTab(tab)
        switchToTab(tab)
        webView.loadUrl(urlToLoad)
    }

    private fun switchToTab(tab: Tab) {
        hideFindInPage()
        tabManager.selectTab(tab.id)
        if (platformManager.isTabSleepingEnabled()) {
            tabManager.freezeInactiveTabs(tab.id)
        }
        binding.dashboardView.visibility = View.GONE
        binding.webViewContainer.visibility = View.VISIBLE
        binding.btnShareLink.visibility = View.VISIBLE
        binding.btnFavourite.visibility = View.VISIBLE
        binding.btnOpenLink.visibility = View.GONE
        binding.btnAddPlatform.visibility = View.GONE
        binding.tvHeaderTitle.text = tab.title.ifEmpty { tab.platform.name }
        applyPlatformAccent(tab.platform)
        updatePrivacyShieldSubtitle(tab)
        updateNavButtons()
        updateFavouriteButtonState()
        if (platformManager.isFullScreenEnabled()) {
            applyFullScreenMode(true)
        } else {
            applyFullScreenMode(false)
        }
    }

    @SuppressLint("SetJavaScriptEnabled", "MissingOnRenderProcessGone")
    private fun createConfiguredWebView(
        platform: Platform,
        isEphemeral: Boolean = false,
        ephemeralProfileName: String? = null
    ): WebView {
        val webView = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        ViewCompat.setOnApplyWindowInsetsListener(webView) { _, _ ->
            WindowInsetsCompat.CONSUMED
        }

        val cookieManager = if (isEphemeral && ephemeralProfileName != null && WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            val profile = ProfileStore.getInstance().getOrCreateProfile(ephemeralProfileName)
            WebViewCompat.setProfile(webView, profile.name)
            profile.cookieManager
        } else {
            val cm = PlatformStorageManager.getCookieManagerForPlatform(platform)
            if (WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
                val profileName = PlatformStorageManager.getProfileName(platform)
                val profile = ProfileStore.getInstance().getOrCreateProfile(profileName)
                WebViewCompat.setProfile(webView, profile.name)
            }
            cm
        }

        with(webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = if (isEphemeral) WebSettings.LOAD_NO_CACHE else WebSettings.LOAD_DEFAULT
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            @Suppress("DEPRECATION")
            saveFormData = false
            setGeolocationEnabled(false)
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            textZoom = platformManager.getTextZoom()
        }

        applyWebDarkMode(webView.settings)

        if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ENABLE)) {
            WebSettingsCompat.setSafeBrowsingEnabled(webView.settings, true)
        }

        cookieManager.apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, platformManager.isThirdPartyCookiesEnabled())
        }

        webView.setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            DownloadHelper.downloadFile(
                context = this@MainActivity,
                url = url,
                userAgent = userAgent,
                contentDisposition = contentDisposition,
                mimeType = mimeType,
                cookieManager = cookieManager
            )
        }

        var lastTouchX = 0f
        var lastTouchY = 0f
        webView.setOnTouchListener { v, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    lastTouchX = event.x
                    lastTouchY = event.y
                    innerContainerCanScrollUp = false
                    val wv = v as? WebView
                    if (wv != null && wv.scrollY == 0) {
                        val density = resources.displayMetrics.density
                        val cssX = (event.x / density).toInt()
                        val cssY = (event.y / density).toInt()
                        val scrollCheckJs = """
                            (function(x, y) {
                                try {
                                    var el = document.elementFromPoint(x, y);
                                    while (el && el !== document.documentElement) {
                                        if (el.scrollTop > 0 && el.scrollHeight > el.clientHeight) {
                                            var ov = window.getComputedStyle(el).overflowY;
                                            if (ov === 'auto' || ov === 'scroll' || ov === 'overlay') return '1';
                                        }
                                        el = el.parentElement;
                                    }
                                    var se = document.scrollingElement || document.documentElement;
                                    if (se && se.scrollTop > 0) return '1';
                                } catch(e) {}
                                return '0';
                            })($cssX, $cssY);
                        """.trimIndent()
                        wv.evaluateJavascript(scrollCheckJs) { res ->
                            if (res?.contains("1") == true) {
                                innerContainerCanScrollUp = true
                            }
                        }
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    innerContainerCanScrollUp = false
                }
            }
            false
        }

        webView.setOnLongClickListener { v ->
            val currentUrl = webView.url ?: ""
            if (currentUrl.contains("/stories/")) {
                detectAndDownloadActiveMedia(webView, platform)
                return@setOnLongClickListener true
            }

            val result = (v as? WebView)?.hitTestResult
            val extra = result?.extra
            val handled = when (result?.type) {
                WebView.HitTestResult.IMAGE_TYPE,
                WebView.HitTestResult.SRC_IMAGE_ANCHOR_TYPE -> {
                    if (!extra.isNullOrBlank()) {
                        DownloadHelper.showMediaContextMenu(
                            context = this@MainActivity,
                            mediaUrl = extra,
                            isImage = true,
                            userAgent = webView.settings.userAgentString,
                            cookieManager = cookieManager,
                            clipboardProtection = platformManager.isClipboardProtectionEnabled(),
                            onOpenInNewTab = { mediaUrl ->
                                openMediaInNewTab(mediaUrl)
                            }
                        )
                        true
                    } else {
                        false
                    }
                }
                WebView.HitTestResult.SRC_ANCHOR_TYPE -> {
                    if (!extra.isNullOrBlank() && DownloadHelper.isMediaUrl(extra)) {
                        val isImg = DownloadHelper.isImageUrl(extra)
                        DownloadHelper.showMediaContextMenu(
                            context = this@MainActivity,
                            mediaUrl = extra,
                            isImage = isImg,
                            userAgent = webView.settings.userAgentString,
                            cookieManager = cookieManager,
                            clipboardProtection = platformManager.isClipboardProtectionEnabled(),
                            onOpenInNewTab = { mediaUrl ->
                                openMediaInNewTab(mediaUrl)
                            }
                        )
                        true
                    } else {
                        false
                    }
                }
                else -> false
            }

            if (handled) return@setOnLongClickListener true

            if (result?.type == WebView.HitTestResult.EDIT_TEXT_TYPE) {
                return@setOnLongClickListener false
            }

            // Fallback for modern sites with overlay divs / touch blockers:
            // Query elements at touch point directly using elementsFromPoint(cssX, cssY),
            // but return false so native WebView text selection remains functional.
            val density = resources.displayMetrics.density
            val cssX = (lastTouchX / density).toInt()
            val cssY = (lastTouchY / density).toInt()
            val js = """
                (function(x, y) {
                    try {
                        var sel = window.getSelection ? window.getSelection().toString().trim() : '';
                        if (sel.length > 0) return null;
                        var elements = document.elementsFromPoint(x, y);
                        if (!elements || elements.length === 0) return null;
                        var textTags = ['P', 'SPAN', 'H1', 'H2', 'H3', 'H4', 'H5', 'H6', 'A', 'CODE', 'PRE', 'LI', 'BLOCKQUOTE', 'EM', 'STRONG', 'B', 'I', 'INPUT', 'TEXTAREA', 'LABEL'];
                        if (textTags.indexOf(elements[0].tagName.toUpperCase()) !== -1) return null;
                        for (var i = 0; i < elements.length; i++) {
                            var el = elements[i];
                            var tag = el.tagName.toUpperCase();
                            if (tag === 'IMG') {
                                var isrc = el.currentSrc || el.src;
                                if (isrc && isrc.indexOf('http') === 0) return JSON.stringify({ url: isrc, isImage: true });
                            }
                            if (tag === 'VIDEO') {
                                var vsrc = el.currentSrc || el.src || (el.querySelector('source') ? el.querySelector('source').src : '');
                                if (vsrc && vsrc.indexOf('http') === 0) return JSON.stringify({ url: vsrc, isImage: false });
                            }
                            var blocked = ['BODY', 'HTML', 'MAIN', 'SECTION', 'ARTICLE', 'NAV', 'HEADER', 'FOOTER', 'FORM'];
                            if (blocked.indexOf(tag) === -1 && el.children && el.children.length <= 2) {
                                var cImg = el.querySelector(':scope > img');
                                if (cImg) {
                                    var cisrc = cImg.currentSrc || cImg.src;
                                    if (cisrc && cisrc.indexOf('http') === 0) return JSON.stringify({ url: cisrc, isImage: true });
                                }
                                var cVid = el.querySelector(':scope > video');
                                if (cVid) {
                                    var cvsrc = cVid.currentSrc || cVid.src || (cVid.querySelector('source') ? cVid.querySelector('source').src : '');
                                    if (cvsrc && cvsrc.indexOf('http') === 0) return JSON.stringify({ url: cvsrc, isImage: false });
                                }
                            }
                            var bg = window.getComputedStyle(el).backgroundImage;
                            if (bg && bg.indexOf('url(') !== -1) {
                                var m = bg.match(/url\(['"]?(https?:\/\/[^'"]+)['"]?\)/);
                                if (m && m[1]) return JSON.stringify({ url: m[1], isImage: true });
                            }
                        }
                    } catch(e) {}
                    return null;
                })($cssX, $cssY);
            """.trimIndent()

            webView.evaluateJavascript(js) { res ->
                val clean = res?.trim('"', ' ', '\n')
                if (!clean.isNullOrBlank() && clean != "null") {
                    try {
                        val obj = org.json.JSONObject(clean.replace("\\\"", "\""))
                        val url = obj.optString("url", "")
                        val isImage = obj.optBoolean("isImage", true)
                        if (url.startsWith("http://") || url.startsWith("https://")) {
                            DownloadHelper.showMediaContextMenu(
                                context = this@MainActivity,
                                mediaUrl = url,
                                isImage = isImage,
                                userAgent = webView.settings.userAgentString,
                                cookieManager = cookieManager,
                                onOpenInNewTab = { mediaUrl ->
                                    openMediaInNewTab(mediaUrl)
                                }
                            )
                        }
                    } catch (_: Exception) {
                        if (clean.startsWith("http://") || clean.startsWith("https://")) {
                            DownloadHelper.showMediaContextMenu(
                                context = this@MainActivity,
                                mediaUrl = clean,
                                isImage = true,
                                userAgent = webView.settings.userAgentString,
                                cookieManager = cookieManager,
                                onOpenInNewTab = { mediaUrl ->
                                    openMediaInNewTab(mediaUrl)
                                }
                            )
                        }
                    }
                }
            }
            false
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (tabManager.activeTab?.webView == view) {
                    if (newProgress in 1..99) {
                        binding.progressBar.visibility = View.VISIBLE
                        binding.progressBar.progress = newProgress
                    } else {
                        binding.progressBar.visibility = View.GONE
                        binding.swipeRefreshLayout.isRefreshing = false
                    }
                }
            }

            override fun onReceivedTitle(view: WebView?, title: String?) {
                super.onReceivedTitle(view, title)
                val currentTab = tabManager.tabs.find { it.webView == view }
                if (currentTab != null && !title.isNullOrBlank()) {
                    currentTab.title = if (currentTab.isEphemeral) "🔥 $title" else title
                    if (tabManager.activeTab == currentTab) {
                        binding.tvHeaderTitle.text = currentTab.title
                    }
                }
            }

            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                if (customView != null) {
                    callback?.onCustomViewHidden()
                    return
                }
                customView = view
                customViewCallback = callback

                binding.customViewContainer.apply {
                    addView(
                        view,
                        FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    )
                    visibility = View.VISIBLE
                }
                binding.topBar.visibility = View.GONE
                updateBottomNavVisibility()

                applyFullscreenOrientation(platform, webView)
                setSystemBarsVisible(false)
                showFullScreenControls(true)
            }

            override fun onHideCustomView() {
                hideCustomView()
            }

            override fun onShowFileChooser(
                webView: WebView?,
                filePathCallback: ValueCallback<Array<Uri>>?,
                fileChooserParams: FileChooserParams?
            ): Boolean {
                fileUploadCallback?.onReceiveValue(null)
                fileUploadCallback = filePathCallback

                val intent = fileChooserParams?.createIntent() ?: Intent(Intent.ACTION_GET_CONTENT).apply {
                    type = "*/*"
                }

                return try {
                    fileChooserLauncher.launch(intent)
                    true
                } catch (_: Exception) {
                    fileUploadCallback = null
                    false
                }
            }

            override fun onGeolocationPermissionsShowPrompt(
                origin: String?,
                callback: GeolocationPermissions.Callback?
            ) {
                // Explicit defense-in-depth: disallow web geolocation requests unconditionally
                callback?.invoke(origin, false, false)
            }

            override fun onPermissionRequest(request: PermissionRequest?) {
                // Explicit defense-in-depth: disallow web camera, mic, and sensor permissions
                request?.deny()
            }
        }

        webView.webViewClient = object : WebViewClientCompat() {
            override fun onSafeBrowsingHit(
                view: WebView,
                request: WebResourceRequest,
                threatType: Int,
                callback: SafeBrowsingResponseCompat
            ) {
                if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_RESPONSE_BACK_TO_SAFETY)) {
                    callback.backToSafety(true)
                } else if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_RESPONSE_SHOW_INTERSTITIAL)) {
                    callback.showInterstitial(true)
                }
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val uri = request.url ?: return false
                val url = uri.toString()
                val scheme = uri.scheme?.lowercase() ?: return false

                // Disallow dangerous, file, or script schemes from navigating or external launching
                if (scheme == "file" || scheme == "content" || scheme == "javascript" || scheme == "data") {
                    return true
                }

                // Allow internal blank/blob documents used by SPAs, auth, and challenge iframes
                if (scheme == "about" || scheme == "blob") {
                    return false
                }

                // Allow embedded HTTPS subframes (e.g. CAPTCHA, DataDome, Turnstile, OTP/auth iframes)
                // to load inside the page when not triggered by a user tap; trackers remain blocked in shouldInterceptRequest.
                if (!request.isForMainFrame && !request.hasGesture() && scheme == "https") {
                    return false
                }

                // If it is an allowed web URL within the platform sandbox, continue loading in WebView (upgrading HTTP to HTTPS)
                if ((scheme == "http" || scheme == "https") && platform.isDomainAllowed(url)) {
                    if (scheme == "http") {
                        val secureUrl = "https://" + url.removePrefix("http://")
                        view.loadUrl(secureUrl)
                        return true
                    }
                    return false
                }

                // Check for embedded web URLs in custom deep link schemes (e.g. aliexpress://goto?url=... or intent://...)
                val embeddedWebUrl = DeepLinkHelper.extractEmbeddedWebUrl(url)
                if (embeddedWebUrl != null) {
                    if (platform.isDomainAllowed(embeddedWebUrl)) {
                        view.loadUrl(embeddedWebUrl)
                    } else {
                        handleExternalUrl(embeddedWebUrl)
                    }
                    return true
                }

                // Safely dispatch external URLs to system handlers or consume app schemes without ERR_UNKNOWN_URL_SCHEME
                return try {
                    when (scheme) {
                        "http", "https" -> {
                            handleExternalUrl(url)
                            true
                        }
                        "intent" -> {
                            val parsedIntent = Intent.parseUri(url, Intent.URI_INTENT_SCHEME).apply {
                                addCategory(Intent.CATEGORY_BROWSABLE)
                                component = null
                                selector = null
                            }
                            val fallbackUrl = parsedIntent.getStringExtra("browser_fallback_url")
                            if (!fallbackUrl.isNullOrBlank() && (fallbackUrl.startsWith("http://", ignoreCase = true) || fallbackUrl.startsWith("https://", ignoreCase = true))) {
                                if (platform.isDomainAllowed(fallbackUrl)) {
                                    view.loadUrl(fallbackUrl)
                                } else {
                                    handleExternalUrl(fallbackUrl)
                                }
                            } else if (parsedIntent.resolveActivity(packageManager) != null) {
                                startActivity(parsedIntent)
                            }
                            true
                        }
                        "mailto", "tel", "sms" -> {
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            if (intent.resolveActivity(packageManager) != null) {
                                startActivity(intent)
                            }
                            true
                        }
                        "market" -> {
                            // Suppress automated in-page redirects to app stores
                            true
                        }
                        else -> {
                            // Custom app schemes (e.g. aliexpress://, snssdk://, twitter://):
                            // Attempt launching if registered external app exists, but ALWAYS return true
                            // so the WebView never tries to load custom schemes over network and trigger net::ERR_UNKNOWN_URL_SCHEME
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                    addCategory(Intent.CATEGORY_BROWSABLE)
                                }
                                if (intent.resolveActivity(packageManager) != null) {
                                    startActivity(intent)
                                }
                            } catch (_: Exception) {}
                            true
                        }
                    }
                } catch (_: Exception) {
                    true
                }
            }

            override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?
            ): Boolean {
                view?.let { wv ->
                    (wv.parent as? ViewGroup)?.removeView(wv)
                    wv.destroy()
                }
                return true
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                if (platformManager.isBlockTrackersEnabled()) {
                    val uri = request?.url
                    if (uri != null && TrackerBlocker.isTracker(uri, platform)) {
                        val matchingTab = tabManager.findTabByWebView(view)
                        matchingTab?.let { tab ->
                            tab.blockedTrackersCount.incrementAndGet()
                            uri.host?.let { tab.blockedDomains.add(it) }
                            if (tabManager.activeTab?.id == tab.id) {
                                runOnUiThread { updatePrivacyShieldSubtitle(tab) }
                            }
                        }
                        return WebResourceResponse(
                            "text/plain",
                            "UTF-8",
                            200,
                            "OK",
                            emptyMap(),
                            ByteArrayInputStream(TrackerBlocker.EMPTY_BYTES)
                        )
                    }
                }
                return super.shouldInterceptRequest(view, request)
            }

            private fun injectPrivacyControls(view: WebView?) {
                if (view == null) return
                val sb = StringBuilder(PRIVACY_INJECTION_SCRIPT)
                sb.append('\n').append(ZOOM_UNLOCK_SCRIPT)
                if (platformManager.isWebRtcBlockEnabled()) {
                    sb.append('\n').append(WEBRTC_BLOCK_SCRIPT)
                }
                if (platformManager.isAutoDismissCookieBannersEnabled()) {
                    sb.append('\n').append(COOKIE_BANNER_DISMISS_SCRIPT)
                }
                view.evaluateJavascript(sb.toString(), null)
            }

            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                injectPrivacyControls(view)
                if (tabManager.activeTab?.webView == view) {
                    binding.progressBar.visibility = View.VISIBLE
                    updateNavButtons()
                    updateFavouriteButtonState()
                }
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                injectPrivacyControls(view)
                if (!url.isNullOrBlank()) {
                    tabManager.tabs.find { it.webView == view }?.currentUrl = url
                }
                if (tabManager.activeTab?.webView == view) {
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefreshLayout.isRefreshing = false
                    updateNavButtons()
                    updateFavouriteButtonState()
                }
            }
        }

        return webView
    }

    private fun applyFullscreenOrientation(platform: Platform, webView: WebView) {
        val currentUrl = webView.url ?: platform.url
        when (FullscreenOrientationHelper.determineTargetOrientation(platform.id, currentUrl)) {
            ScreenOrientationTarget.PORTRAIT -> {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            }
            ScreenOrientationTarget.SENSOR_LANDSCAPE -> {
                requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
            ScreenOrientationTarget.DYNAMIC_EVALUATION -> {
                webView.evaluateJavascript(DETECT_VIDEO_ORIENTATION_SCRIPT) { rawResult ->
                    if (customView == null) return@evaluateJavascript
                    val result = rawResult?.trim('"', ' ', '\'')?.lowercase()
                    when (result) {
                        "portrait" -> {
                            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        }
                        "landscape" -> {
                            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                        }
                        else -> {
                            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        }
                    }
                }
            }
        }
    }

    private fun hideCustomView() {
        val view = customView ?: return
        binding.customViewContainer.apply {
            removeView(view)
            visibility = View.GONE
        }

        customViewCallback?.onCustomViewHidden()
        customView = null
        customViewCallback = null

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        if (isFullScreenMode && tabManager.activeTab != null) {
            applyFullScreenMode(true)
        } else {
            binding.topBar.visibility = View.VISIBLE
            updateBottomNavVisibility()
            setSystemBarsVisible(true)
            showFullScreenControls(false)
        }
    }

    private fun setupBackNavigation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (binding.cardFindInPage.visibility == View.VISIBLE) {
                    hideFindInPage()
                } else if (customView != null) {
                    hideCustomView()
                } else {
                    val active = tabManager.activeTab
                    if (active != null) {
                        if (active.webView.canGoBack()) {
                            active.webView.goBack()
                        } else if (isFullScreenMode) {
                            applyFullScreenMode(false, showToast = true)
                        } else {
                            showDashboard()
                        }
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                        isEnabled = true
                    }
                }
            }
        })
    }

    private fun applyWebDarkMode(settings: WebSettings) {
        val darkModePref = platformManager.isWebDarkModeEnabled()
        val isNightMode = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
        val shouldDarken = darkModePref && isNightMode
        if (WebViewFeature.isFeatureSupported(WebViewFeature.ALGORITHMIC_DARKENING)) {
            WebSettingsCompat.setAlgorithmicDarkeningAllowed(settings, shouldDarken)
        } else if (WebViewFeature.isFeatureSupported(WebViewFeature.FORCE_DARK)) {
            @Suppress("DEPRECATION")
            WebSettingsCompat.setForceDark(
                settings,
                if (shouldDarken) WebSettingsCompat.FORCE_DARK_ON else WebSettingsCompat.FORCE_DARK_OFF
            )
        }
    }

    private fun applyDesktopMode(webView: WebView, enableDesktop: Boolean) {
        if (enableDesktop) {
            webView.settings.userAgentString = DESKTOP_USER_AGENT
        } else {
            val defaultUa = WebSettings.getDefaultUserAgent(this)
            webView.settings.userAgentString = defaultUa.replace("; wv)", ")")
        }
        webView.settings.useWideViewPort = true
        webView.settings.loadWithOverviewMode = true
    }

    private fun setupFindInPage() {
        binding.btnFindClose.setOnClickListener {
            hideFindInPage()
        }
        binding.btnFindNext.setOnClickListener {
            tabManager.activeTab?.webView?.findNext(true)
        }
        binding.btnFindPrev.setOnClickListener {
            tabManager.activeTab?.webView?.findNext(false)
        }
        binding.etFindInPage.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val query = s?.toString().orEmpty()
                val webView = tabManager.activeTab?.webView ?: return
                if (query.isBlank()) {
                    webView.clearMatches()
                    binding.tvFindMatchesCount.text = "0/0"
                } else {
                    webView.findAllAsync(query)
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun showFindInPage() {
        val tab = tabManager.activeTab ?: return
        binding.cardFindInPage.visibility = View.VISIBLE
        binding.etFindInPage.requestFocus()
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        @Suppress("DEPRECATION")
        imm?.showSoftInput(binding.etFindInPage, InputMethodManager.SHOW_IMPLICIT)

        tab.webView.setFindListener { activeMatchOrdinal, numberOfMatches, _ ->
            if (numberOfMatches == 0) {
                binding.tvFindMatchesCount.text = "0/0"
            } else {
                binding.tvFindMatchesCount.text = "${activeMatchOrdinal + 1}/$numberOfMatches"
            }
        }
        val currentText = binding.etFindInPage.text?.toString().orEmpty()
        if (currentText.isNotBlank()) {
            tab.webView.findAllAsync(currentText)
        }
    }

    private fun hideFindInPage() {
        binding.cardFindInPage.visibility = View.GONE
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        imm?.hideSoftInputFromWindow(binding.etFindInPage.windowToken, 0)
        binding.etFindInPage.text?.clear()
        tabManager.activeTab?.webView?.clearMatches()
    }

    private fun updatePrivacyShieldSubtitle(tab: Tab) {
        val blockedCount = tab.blockedTrackersCount.get()
        binding.tvHeaderSubtitle.text = when {
            tab.isEphemeral && blockedCount > 0 -> "🔥 Burner • 🛡️ $blockedCount blocked"
            tab.isEphemeral -> getString(R.string.subtitle_burner_tab)
            blockedCount > 0 -> "🛡️ $blockedCount blocked • ${tab.platform.url}"
            else -> tab.platform.url
        }
    }

    private fun showPrivacyShieldSheet(tab: Tab) {
        val dialog = BottomSheetDialog(this)
        val blockedCount = tab.blockedTrackersCount.get()
        val domainsList = synchronized(tab.blockedDomains) { tab.blockedDomains.toList().sorted() }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 36, 48, 48)
        }

        val title = TextView(this).apply {
            text = "🛡️ Live Privacy Shield"
            textSize = 20f
            setTextColor(getColor(R.color.on_surface))
            setTypeface(null, android.graphics.Typeface.BOLD)
        }
        val desc = TextView(this).apply {
            text = if (blockedCount == 1) {
                "1 tracker request blocked on this tab."
            } else {
                "$blockedCount tracker and telemetry requests blocked on this tab."
            }
            setTextColor(Color.parseColor("#94A3B8"))
            textSize = 13f
            setPadding(0, 8, 0, 20)
        }
        container.addView(title)
        container.addView(desc)

        if (domainsList.isNotEmpty()) {
            val listHeader = TextView(this).apply {
                text = "BLOCKED TRACKER DOMAINS"
                setTextColor(getColor(R.color.accent))
                textSize = 11f
                letterSpacing = 0.08f
                setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, 0, 0, 10)
            }
            container.addView(listHeader)

            for (d in domainsList) {
                val item = TextView(this).apply {
                    text = "• $d"
                    setTextColor(getColor(R.color.on_surface))
                    textSize = 14f
                    setPadding(0, 4, 0, 4)
                }
                container.addView(item)
            }
        }

        val btnCustomBlocklist = com.google.android.material.button.MaterialButton(this).apply {
            text = "Manage Custom Blocklist"
            setOnClickListener {
                dialog.dismiss()
                showCustomBlocklistDialog()
            }
            val params = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                topMargin = 32
            }
            layoutParams = params
        }
        container.addView(btnCustomBlocklist)

        dialog.setContentView(container)
        dialog.show()
    }

    private fun showCustomBlocklistDialog() {
        val currentRules = platformManager.getCustomTrackers().joinToString("\n")
        val input = EditText(this).apply {
            hint = "e.g. adservice.google.com\ntracker.example.com"
            setText(currentRules)
            minLines = 4
            maxLines = 10
            setTextColor(getColor(R.color.on_surface))
            setHintTextColor(Color.parseColor("#64748B"))
            background = null
            setPadding(32, 24, 32, 24)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Custom Tracker Blocklist")
            .setMessage("Enter domain names to block (one per line or separated by commas). Requests matching these domains or subdomains will be dropped.")
            .setView(input)
            .setPositiveButton(R.string.btn_save) { _, _ ->
                val lines = input.text.toString().split("\n", ",")
                    .map { it.trim().lowercase() }
                    .filter { it.isNotBlank() }
                    .toSet()
                platformManager.setCustomTrackers(lines)
                val count = lines.size
                Toast.makeText(this, "Saved $count custom tracker rule(s)", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun handleExternalUrl(rawUrl: String) {
        val polishedUrl: String = if (platformManager.isPolishUrlsEnabled()) {
            UrlPolisher.polishUrl(rawUrl).polishedUrl
        } else {
            rawUrl
        }

        if (platformManager.isConfirmExternalLinksEnabled()) {
            showExternalLinkSheet(polishedUrl)
        } else {
            val mode = platformManager.getDefaultExternalBrowserMode()
            if (mode == "incognito") {
                ExternalBrowserHelper.openInIncognitoBrowser(this, polishedUrl)
            } else {
                ExternalBrowserHelper.openInStandardBrowser(this, polishedUrl)
            }
        }
    }

    private fun showExternalLinkSheet(rawUrl: String) {
        val polishedUrl: String = if (platformManager.isPolishUrlsEnabled()) {
            UrlPolisher.polishUrl(rawUrl).polishedUrl
        } else {
            rawUrl
        }

        val sheetDialog = BottomSheetDialog(this)
        val sheetBinding = LayoutExternalLinkSheetBinding.inflate(layoutInflater)
        sheetDialog.setContentView(sheetBinding.root)

        sheetBinding.tvExternalUrl.text = polishedUrl

        sheetBinding.switchAlwaysAskExternal.isChecked = platformManager.isConfirmExternalLinksEnabled()
        sheetBinding.switchAlwaysAskExternal.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setConfirmExternalLinksEnabled(isChecked)
        }

        sheetBinding.btnCopyExternalUrl.setOnClickListener {
            ClipboardHelper.copyText(this, "Clean Link", polishedUrl, platformManager.isClipboardProtectionEnabled())
            Toast.makeText(this, R.string.toast_clean_link_copied, Toast.LENGTH_SHORT).show()
        }

        sheetBinding.btnCloseExternalSheet.setOnClickListener {
            sheetDialog.dismiss()
        }

        sheetBinding.cardStandardBrowser.setOnClickListener {
            sheetDialog.dismiss()
            ExternalBrowserHelper.openInStandardBrowser(this, polishedUrl)
        }

        sheetBinding.cardIncognitoBrowser.setOnClickListener {
            sheetDialog.dismiss()
            ExternalBrowserHelper.openInIncognitoBrowser(this, polishedUrl)
        }

        sheetBinding.cardBurnerTab.setOnClickListener {
            sheetDialog.dismiss()
            openExternalInBurnerTab(polishedUrl)
        }

        sheetDialog.show()
    }

    private fun openExternalInBurnerTab(url: String) {
        val host = try {
            Uri.parse(url).host ?: url
        } catch (_: Exception) {
            url
        }
        val matchedPlatform = platformManager.findMatchingPlatform(url)
        if (matchedPlatform != null) {
            openPlatformInNewTab(matchedPlatform, url, isEphemeral = true)
            Toast.makeText(this, getString(R.string.toast_burner_tab_opened, matchedPlatform.name), Toast.LENGTH_SHORT).show()
            return
        }
        val genericPlatform = Platform(
            id = "burner_" + UUID.randomUUID().toString().take(8),
            name = host.removePrefix("www.").substringBefore('.').replaceFirstChar { it.uppercase() }.ifEmpty { "Web" },
            url = url,
            iconType = "globe",
            allowedDomains = listOf(host)
        )
        openPlatformInNewTab(genericPlatform, url, isEphemeral = true)
        Toast.makeText(this, getString(R.string.toast_burner_tab_opened, genericPlatform.name), Toast.LENGTH_SHORT).show()
    }

    private fun showQrCodeSheet() {
        val activeUrl = tabManager.activeTab?.webView?.url ?: tabManager.activeTab?.currentUrl ?: return
        val polishedUrl = if (platformManager.isPolishUrlsEnabled()) {
            UrlPolisher.polishUrl(activeUrl).polishedUrl
        } else {
            activeUrl
        }

        val qrBitmap = try {
            QrCodeGenerator.generateQrBitmap(polishedUrl, sizePx = 600)
        } catch (_: Exception) {
            Toast.makeText(this, "Failed to generate QR code", Toast.LENGTH_SHORT).show()
            return
        }

        val sheetDialog = BottomSheetDialog(this)
        val sheetBinding = LayoutQrCodeSheetBinding.inflate(layoutInflater)
        sheetDialog.setContentView(sheetBinding.root)

        sheetBinding.ivQrCodeImage.setImageBitmap(qrBitmap)
        sheetBinding.tvQrUrlPreview.text = polishedUrl

        sheetBinding.btnCopyQrUrl.setOnClickListener {
            ClipboardHelper.copyText(this, "Clean Link", polishedUrl, platformManager.isClipboardProtectionEnabled())
            Toast.makeText(this, getString(R.string.toast_clean_link_copied), Toast.LENGTH_SHORT).show()
        }

        sheetBinding.btnShareQrUrl.setOnClickListener {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, polishedUrl)
            }
            startActivity(Intent.createChooser(sendIntent, getString(R.string.share_link_chooser_title)))
        }

        sheetBinding.btnCloseQrSheet.setOnClickListener {
            sheetDialog.dismiss()
        }

        sheetDialog.show()
    }

    private fun showReaderMode() {
        val webView = tabManager.activeTab?.webView ?: return
        val currentUrl = webView.url ?: tabManager.activeTab?.currentUrl ?: return

        webView.evaluateJavascript(EXTRACT_READER_SCRIPT) { rawResult ->
            if (isFinishing || isDestroyed) return@evaluateJavascript
            if (rawResult.isNullOrBlank() || rawResult == "null") {
                Toast.makeText(this, R.string.toast_no_reader_content, Toast.LENGTH_SHORT).show()
                return@evaluateJavascript
            }

            val jsonStr = try {
                org.json.JSONTokener(rawResult).nextValue() as? String ?: rawResult
            } catch (e: Exception) {
                rawResult
            }

            val jsonObj = try {
                org.json.JSONObject(jsonStr)
            } catch (e: Exception) {
                null
            }

            val contentHtml = jsonObj?.optString("html").orEmpty().trim()
            if (jsonObj == null || jsonObj.has("error") || contentHtml.length < 30) {
                Toast.makeText(this, R.string.toast_no_reader_content, Toast.LENGTH_SHORT).show()
                return@evaluateJavascript
            }

            val title = jsonObj.optString("title").takeIf { it.isNotBlank() }
                ?: (tabManager.activeTab?.platform?.name ?: "Article")
            val byline = jsonObj.optString("byline").trim()
            val site = jsonObj.optString("site").takeIf { it.isNotBlank() }
                ?: (tabManager.activeTab?.platform?.host ?: Uri.parse(currentUrl).host.orEmpty())

            showReaderSheet(title, byline, site, contentHtml, currentUrl)
        }
    }

    private fun showReaderSheet(
        title: String,
        byline: String,
        site: String,
        contentHtml: String,
        originalUrl: String
    ) {
        val sheetDialog = BottomSheetDialog(this)
        val sheetBinding = LayoutReaderSheetBinding.inflate(layoutInflater)
        sheetDialog.setContentView(sheetBinding.root)

        sheetDialog.findViewById<FrameLayout>(
            com.google.android.material.R.id.design_bottom_sheet
        )?.let { sheet ->
            sheet.layoutParams = sheet.layoutParams.apply {
                height = ViewGroup.LayoutParams.MATCH_PARENT
            }
        }
        sheetDialog.behavior.skipCollapsed = true
        sheetDialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED

        sheetBinding.tvReaderTitle.text = title
        sheetBinding.tvReaderSite.text = site
        if (byline.isNotBlank()) {
            sheetBinding.tvReaderByline.text = byline
            sheetBinding.tvReaderByline.visibility = View.VISIBLE
        } else {
            sheetBinding.tvReaderByline.visibility = View.GONE
        }

        sheetBinding.tvReaderContent.text = HtmlCompat.fromHtml(
            contentHtml,
            HtmlCompat.FROM_HTML_MODE_COMPACT
        )

        var currentFontSize = 16f
        sheetBinding.btnReaderFontDown.setOnClickListener {
            if (currentFontSize > 12f) {
                currentFontSize -= 2f
                sheetBinding.tvReaderContent.textSize = currentFontSize
            }
        }
        sheetBinding.btnReaderFontUp.setOnClickListener {
            if (currentFontSize < 28f) {
                currentFontSize += 2f
                sheetBinding.tvReaderContent.textSize = currentFontSize
            }
        }

        fun applyReaderTheme(theme: String) {
            when (theme) {
                "light" -> {
                    sheetBinding.readerRootLayout.setBackgroundColor(Color.parseColor("#FFFFFF"))
                    sheetBinding.readerScrollView.setBackgroundColor(Color.parseColor("#FFFFFF"))
                    sheetBinding.tvReaderTitle.setTextColor(Color.parseColor("#1A202C"))
                    sheetBinding.tvReaderHeaderTitle.setTextColor(Color.parseColor("#1A202C"))
                    sheetBinding.tvReaderContent.setTextColor(Color.parseColor("#2D3748"))
                    sheetBinding.tvReaderByline.setTextColor(Color.parseColor("#718096"))
                    sheetBinding.readerTopDivider.setBackgroundColor(Color.parseColor("#E2E8F0"))
                    sheetBinding.readerContentDivider.setBackgroundColor(Color.parseColor("#E2E8F0"))
                    sheetBinding.btnReaderClose.setColorFilter(Color.parseColor("#1A202C"))
                }
                "sepia" -> {
                    sheetBinding.readerRootLayout.setBackgroundColor(Color.parseColor("#FBF0D9"))
                    sheetBinding.readerScrollView.setBackgroundColor(Color.parseColor("#FBF0D9"))
                    sheetBinding.tvReaderTitle.setTextColor(Color.parseColor("#433422"))
                    sheetBinding.tvReaderHeaderTitle.setTextColor(Color.parseColor("#433422"))
                    sheetBinding.tvReaderContent.setTextColor(Color.parseColor("#5F4B32"))
                    sheetBinding.tvReaderByline.setTextColor(Color.parseColor("#796855"))
                    sheetBinding.readerTopDivider.setBackgroundColor(Color.parseColor("#D5C3A5"))
                    sheetBinding.readerContentDivider.setBackgroundColor(Color.parseColor("#D5C3A5"))
                    sheetBinding.btnReaderClose.setColorFilter(Color.parseColor("#433422"))
                }
                "dark" -> {
                    val surfaceColor = ContextCompat.getColor(this, R.color.surface)
                    val onSurfaceColor = ContextCompat.getColor(this, R.color.on_surface)
                    val surfaceVariantColor = ContextCompat.getColor(this, R.color.surface_variant)
                    sheetBinding.readerRootLayout.setBackgroundColor(surfaceColor)
                    sheetBinding.readerScrollView.setBackgroundColor(surfaceColor)
                    sheetBinding.tvReaderTitle.setTextColor(onSurfaceColor)
                    sheetBinding.tvReaderHeaderTitle.setTextColor(onSurfaceColor)
                    sheetBinding.tvReaderContent.setTextColor(onSurfaceColor)
                    sheetBinding.tvReaderByline.setTextColor(Color.parseColor("#94A3B8"))
                    sheetBinding.readerTopDivider.setBackgroundColor(surfaceVariantColor)
                    sheetBinding.readerContentDivider.setBackgroundColor(surfaceVariantColor)
                    sheetBinding.btnReaderClose.setColorFilter(onSurfaceColor)
                }
            }
        }

        sheetBinding.toggleReaderTheme.addOnButtonCheckedListener { _, checkedId, isChecked ->
            if (isChecked) {
                when (checkedId) {
                    R.id.btnThemeLight -> applyReaderTheme("light")
                    R.id.btnThemeSepia -> applyReaderTheme("sepia")
                    R.id.btnThemeDark -> applyReaderTheme("dark")
                }
            }
        }

        sheetBinding.btnReaderCopy.setOnClickListener {
            ClipboardHelper.copyText(
                this,
                "Article Text",
                "$title\n\n$originalUrl\n\n${sheetBinding.tvReaderContent.text}",
                platformManager.isClipboardProtectionEnabled()
            )
            Toast.makeText(this, "Article copied to clipboard", Toast.LENGTH_SHORT).show()
        }

        sheetBinding.btnReaderShare.setOnClickListener {
            val polishedUrl = if (platformManager.isPolishUrlsEnabled()) {
                UrlPolisher.polishUrl(originalUrl).polishedUrl
            } else {
                originalUrl
            }
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, "$title\n$polishedUrl")
            }
            startActivity(Intent.createChooser(sendIntent, getString(R.string.share_link_chooser_title)))
        }

        sheetBinding.btnReaderClose.setOnClickListener {
            sheetDialog.dismiss()
        }

        sheetDialog.show()
    }

    private fun showTabSwitcherDialog() {
        val dialog = BottomSheetDialog(this)
        val sheetBinding = LayoutTabSwitcherSheetBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)

        lateinit var tabAdapter: TabAdapter

        tabAdapter = TabAdapter(
            initialTabs = tabManager.tabs,
            activeTabId = tabManager.activeTab?.id,
            onTabClick = { tab ->
                switchToTab(tab)
                dialog.dismiss()
            },
            onTabClose = { tab ->
                val closedTab = tabManager.closeTab(tab.id) ?: return@TabAdapter
                binding.webViewHolder.removeView(closedTab.webView)
                if (tabManager.count == 0) {
                    dialog.dismiss()
                    showDashboard()
                } else {
                    sheetBinding.tvSheetTitle.text = "Open Tabs (${tabManager.count})"
                    tabAdapter.updateTabs(tabManager.tabs, tabManager.activeTab?.id)
                    tabManager.activeTab?.let { switchToTab(it) }
                }
            }
        )

        sheetBinding.rvTabs.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = tabAdapter
        }

        sheetBinding.tvSheetTitle.text = "Open Tabs (${tabManager.count})"
        sheetBinding.tvEmptyTabs.visibility = if (tabManager.count == 0) View.VISIBLE else View.GONE
        sheetBinding.rvTabs.visibility = if (tabManager.count > 0) View.VISIBLE else View.GONE

        sheetBinding.btnCloseAll.setOnClickListener {
            for (tab in tabManager.tabs) {
                binding.webViewHolder.removeView(tab.webView)
            }
            tabManager.closeAllTabs()
            dialog.dismiss()
            showDashboard()
        }

        dialog.show()
    }

    private fun showSettingsSheet() {
        val sheetDialog = BottomSheetDialog(this)
        val sheetBinding = LayoutSettingsSheetBinding.inflate(layoutInflater)
        sheetDialog.setContentView(sheetBinding.root)
        sheetDialog.findViewById<FrameLayout>(
            com.google.android.material.R.id.design_bottom_sheet
        )?.let { sheet ->
            sheet.layoutParams = sheet.layoutParams.apply {
                height = ViewGroup.LayoutParams.MATCH_PARENT
            }
        }
        sheetDialog.behavior.skipCollapsed = true
        sheetDialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED

        // Appearance
        sheetBinding.switchDynamicColor.isEnabled = DynamicColors.isDynamicColorAvailable()
        sheetBinding.switchDynamicColor.isChecked =
            platformManager.isDynamicColorEnabled() && DynamicColors.isDynamicColorAvailable()
        sheetBinding.switchDynamicColor.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setDynamicColorEnabled(isChecked)
            sheetDialog.dismiss()
            recreate()
        }

        sheetBinding.switchWebDarkMode.isChecked = platformManager.isWebDarkModeEnabled()
        sheetBinding.switchWebDarkMode.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setWebDarkModeEnabled(isChecked)
            for (tab in tabManager.tabs) {
                applyWebDarkMode(tab.webView.settings)
            }
        }

        sheetBinding.switchDesktopDefault.isChecked = platformManager.isDesktopDefaultEnabled()
        sheetBinding.switchDesktopDefault.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setDesktopDefaultEnabled(isChecked)
        }

        sheetBinding.switchFullScreen.isChecked = platformManager.isFullScreenEnabled()
        sheetBinding.switchFullScreen.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setFullScreenEnabled(isChecked)
            if (tabManager.activeTab != null) {
                applyFullScreenMode(isChecked, showToast = true)
            }
        }

        // Text Zoom
        val currentZoom = platformManager.getTextZoom()
        sheetBinding.sliderTextZoom.value = currentZoom.toFloat()
        sheetBinding.tvTextZoomValue.text = "${currentZoom}%"
        sheetBinding.sliderTextZoom.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                val newZoom = value.toInt()
                platformManager.setTextZoom(newZoom)
                sheetBinding.tvTextZoomValue.text = "${newZoom}%"
                for (tab in tabManager.tabs) {
                    tab.webView.settings.textZoom = newZoom
                }
            }
        }

        // Privacy & Security
        sheetBinding.switchBlockTrackers.isChecked = platformManager.isBlockTrackersEnabled()
        sheetBinding.switchBlockTrackers.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setBlockTrackersEnabled(isChecked)
        }

        sheetBinding.switchPolishUrls.isChecked = platformManager.isPolishUrlsEnabled()
        sheetBinding.switchPolishUrls.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setPolishUrlsEnabled(isChecked)
        }

        sheetBinding.switchStripMetadata.isChecked = platformManager.isStripMetadataEnabled()
        sheetBinding.switchStripMetadata.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setStripMetadataEnabled(isChecked)
        }

        sheetBinding.switchSecureScreen.isChecked = platformManager.isSecureScreenEnabled()
        sheetBinding.switchSecureScreen.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setSecureScreenEnabled(isChecked)
            applySecureScreenMode(isChecked)
        }

        sheetBinding.switchThirdPartyCookies.isChecked = platformManager.isThirdPartyCookiesEnabled()
        sheetBinding.switchThirdPartyCookies.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setThirdPartyCookiesEnabled(isChecked)
            for (tab in tabManager.tabs) {
                val cm = PlatformStorageManager.getCookieManagerForPlatform(tab.platform)
                cm.setAcceptThirdPartyCookies(tab.webView, isChecked)
            }
        }

        sheetBinding.switchDismissCookieBanners.isChecked = platformManager.isAutoDismissCookieBannersEnabled()
        sheetBinding.switchDismissCookieBanners.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setAutoDismissCookieBannersEnabled(isChecked)
            if (isChecked) {
                for (tab in tabManager.tabs) {
                    tab.webView.evaluateJavascript(COOKIE_BANNER_DISMISS_SCRIPT, null)
                }
            }
        }

        sheetBinding.switchWebRtcBlock.isChecked = platformManager.isWebRtcBlockEnabled()
        sheetBinding.switchWebRtcBlock.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setWebRtcBlockEnabled(isChecked)
            if (isChecked) {
                for (tab in tabManager.tabs) {
                    tab.webView.evaluateJavascript(WEBRTC_BLOCK_SCRIPT, null)
                }
            }
        }

        sheetBinding.switchClipboardProtection.isChecked = platformManager.isClipboardProtectionEnabled()
        sheetBinding.switchClipboardProtection.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setClipboardProtectionEnabled(isChecked)
            updateClipboardProtectionListener(isChecked)
        }

        sheetBinding.switchBiometricLock.isChecked = platformManager.isBiometricLockEnabled()
        sheetBinding.switchBiometricLock.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setBiometricLockEnabled(isChecked)
        }

        sheetBinding.switchWipeOnTabClose.isChecked = platformManager.isWipeOnTabCloseEnabled()
        sheetBinding.switchWipeOnTabClose.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setWipeOnTabCloseEnabled(isChecked)
        }

        sheetBinding.switchConfirmExternalLinks.isChecked = platformManager.isConfirmExternalLinksEnabled()
        sheetBinding.switchConfirmExternalLinks.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setConfirmExternalLinksEnabled(isChecked)
        }

        sheetBinding.btnManageCustomTrackers.setOnClickListener {
            showCustomBlocklistDialog()
        }

        // Performance & Storage
        sheetBinding.switchTabSleeping.isChecked = platformManager.isTabSleepingEnabled()
        sheetBinding.switchTabSleeping.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setTabSleepingEnabled(isChecked)
        }

        sheetBinding.switchPrewarmEngine.isChecked = platformManager.isPrewarmEngineEnabled()
        sheetBinding.switchPrewarmEngine.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setPrewarmEngineEnabled(isChecked)
        }

        sheetBinding.switchCacheHygiene.isChecked = platformManager.isCacheHygieneEnabled()
        sheetBinding.switchCacheHygiene.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setCacheHygieneEnabled(isChecked)
        }

        sheetBinding.btnSettingsClearCache.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Clear All Web Caches?")
                .setMessage("Delete all temporary web caches and media across platforms? Your login sessions will remain intact.")
                .setPositiveButton(R.string.btn_clear_cache) { _, _ ->
                    PlatformStorageManager.clearAllCaches(this, platformManager.getAllPlatforms())
                    Toast.makeText(this, "All web caches cleared", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }

        sheetBinding.btnSettingsWipeAll.setOnClickListener {
            MaterialAlertDialogBuilder(this)
                .setTitle("Wipe All Vault Data?")
                .setMessage("Permanently delete all platform profiles, cookies, offline databases, and caches? You will be logged out of every platform.")
                .setPositiveButton(R.string.btn_wipe_data) { _, _ ->
                    tabManager.closeAllTabs()
                    PlatformStorageManager.wipeAllData(this, platformManager.getAllPlatforms()) {
                        runOnUiThread {
                            showDashboard()
                            Toast.makeText(this, "All vault data wiped (logged out)", Toast.LENGTH_SHORT).show()
                            sheetDialog.dismiss()
                        }
                    }
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        }

        // Media & Audio
        sheetBinding.switchBackgroundAudio.isChecked = platformManager.isBackgroundAudioEnabled()
        sheetBinding.switchBackgroundAudio.setOnCheckedChangeListener { _, isChecked ->
            platformManager.setBackgroundAudioEnabled(isChecked)
        }

        // Cobalt Downloader
        sheetBinding.etCobaltUrl.setText(platformManager.getCobaltInstanceUrl())
        sheetBinding.btnResetCobaltUrl.setOnClickListener {
            platformManager.setCobaltInstanceUrl(PlatformManager.DEFAULT_COBALT_INSTANCE)
            sheetBinding.etCobaltUrl.setText(PlatformManager.DEFAULT_COBALT_INSTANCE)
            Toast.makeText(this, "Cobalt instance reset to default", Toast.LENGTH_SHORT).show()
        }
        sheetBinding.btnSaveCobaltUrl.setOnClickListener {
            val input = sheetBinding.etCobaltUrl.text?.toString().orEmpty()
            platformManager.setCobaltInstanceUrl(input)
            sheetBinding.etCobaltUrl.setText(platformManager.getCobaltInstanceUrl())
            Toast.makeText(this, "Cobalt instance URL updated", Toast.LENGTH_SHORT).show()
        }

        sheetBinding.btnCloseSettings.setOnClickListener {
            sheetDialog.dismiss()
        }

        sheetDialog.show()
    }

    private fun showPresetCatalogSheet() {
        val sheetDialog = BottomSheetDialog(this)
        val sheetBinding = LayoutAddAppSheetBinding.inflate(layoutInflater)
        sheetDialog.setContentView(sheetBinding.root)
        sheetDialog.findViewById<FrameLayout>(
            com.google.android.material.R.id.design_bottom_sheet
        )?.let { sheet ->
            sheet.layoutParams = sheet.layoutParams.apply {
                height = ViewGroup.LayoutParams.MATCH_PARENT
            }
        }
        sheetDialog.behavior.skipCollapsed = true
        sheetDialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED

        val existingIds = platformManager.getAllPlatforms().map { it.id }.toSet()
        var activeCategory: PlatformCategory? = null

        val updateAddButton: (Int) -> Unit = { count ->
            if (count > 0) {
                sheetBinding.btnAddSelectedPresets.visibility = View.VISIBLE
                sheetBinding.btnAddSelectedPresets.isEnabled = true
                sheetBinding.btnAddSelectedPresets.text = getString(R.string.btn_add_selected_count, count)
            } else {
                sheetBinding.btnAddSelectedPresets.visibility = View.GONE
                sheetBinding.btnAddSelectedPresets.isEnabled = false
            }
        }
        updateAddButton(0)

        val presetAdapter = PresetAdapter(
            allPresets = platformManager.getPresetCatalog(),
            alreadyAddedIds = existingIds,
            onSelectionChanged = updateAddButton
        )

        sheetBinding.rvPresetCatalog.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = presetAdapter
        }

        sheetBinding.etCatalogSearch.doAfterTextChanged { text ->
            presetAdapter.filter(text?.toString().orEmpty(), activeCategory)
        }

        sheetBinding.chipGroupCategory.setOnCheckedStateChangeListener { _, checkedIds ->
            activeCategory = when (checkedIds.firstOrNull()) {
                R.id.chipShopping -> PlatformCategory.SHOPPING
                R.id.chipSocial -> PlatformCategory.SOCIAL
                R.id.chipMedia -> PlatformCategory.MEDIA
                else -> null
            }
            presetAdapter.filter(sheetBinding.etCatalogSearch.text?.toString().orEmpty(), activeCategory)
        }

        sheetBinding.btnCatalogCustomUrl.setOnClickListener {
            sheetDialog.dismiss()
            showAddPlatformDialog()
        }

        sheetBinding.btnAddSelectedPresets.setOnClickListener {
            val selected = presetAdapter.getSelectedPlatforms()
            val added = platformManager.addPlatforms(selected)
            if (added > 0) {
                platformAdapter.updatePlatforms(platformManager.getAllPlatforms())
                updatePlatformsEmptyState()
                val msg = if (added == 1) {
                    getString(R.string.toast_added_single_app, selected.first().name)
                } else {
                    getString(R.string.toast_added_apps_count, added)
                }
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
            sheetDialog.dismiss()
        }

        sheetDialog.show()
    }

    private fun showAddPlatformDialog(prefilledUrl: String? = null) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_add_platform, null)
        val etName = dialogView.findViewById<TextInputEditText>(R.id.etName)
        val etUrl = dialogView.findViewById<TextInputEditText>(R.id.etUrl)

        if (!prefilledUrl.isNullOrBlank()) {
            val cleanPrefill = if (platformManager.isPolishUrlsEnabled()) {
                UrlPolisher.polishUrl(prefilledUrl).polishedUrl
            } else {
                prefilledUrl
            }
            etUrl.setText(cleanPrefill)
            val host = try {
                Uri.parse(cleanPrefill).host?.removePrefix("www.")?.removePrefix("m.") ?: ""
            } catch (_: Exception) {
                ""
            }
            if (host.isNotEmpty()) {
                val suggestedName = host.substringBefore('.').replaceFirstChar { it.uppercase() }
                etName.setText(suggestedName)
            }
        }

        MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setPositiveButton(R.string.btn_add) { _, _ ->
                val name = etName.text?.toString().orEmpty().trim()
                val rawInput = etUrl.text?.toString().orEmpty().trim()
                val normalized = if (!rawInput.contains("://")) "https://$rawInput" else rawInput
                val url = if (platformManager.isPolishUrlsEnabled()) {
                    UrlPolisher.polishUrl(normalized).polishedUrl
                } else {
                    normalized
                }

                if (name.isNotEmpty() && url.startsWith("https://", ignoreCase = true)) {
                    val newPlatform = platformManager.addCustomPlatform(name, url)
                    if (newPlatform != null) {
                        platformAdapter.updatePlatforms(platformManager.getAllPlatforms())
                        updatePlatformsEmptyState()
                        openPlatformInNewTab(newPlatform)
                    } else {
                        Toast.makeText(this, R.string.invalid_url_error, Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, R.string.invalid_url_error, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun showPlatformOptions(platform: Platform, anchorView: View) {
        val popup = PopupMenu(this, anchorView)
        popup.menuInflater.inflate(R.menu.menu_platform_item, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_open_tab -> {
                    openPlatformInNewTab(platform)
                    true
                }
                R.id.action_open_burner_tab -> {
                    openPlatformInNewTab(platform, isEphemeral = true)
                    Toast.makeText(this, getString(R.string.toast_burner_tab_opened, platform.name), Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_manage_domains -> {
                    showManageDomainsDialog(platform)
                    true
                }
                R.id.action_clear_cache -> {
                    showClearCacheDialog(platform)
                    true
                }
                R.id.action_wipe_data -> {
                    showWipeDataDialog(platform)
                    true
                }
                R.id.action_remove_platform -> {
                    showDeletePlatformDialog(platform)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun showManageDomainsDialog(platform: Platform) {
        val dialogBinding = DialogManageDomainsBinding.inflate(layoutInflater)
        dialogBinding.tvManageDomainsTitle.text = getString(R.string.title_manage_domains, platform.name)
        dialogBinding.tvManageDomainsDesc.text = getString(R.string.desc_manage_domains, platform.name)
        dialogBinding.etAllowedDomains.setText(platform.allowedDomains.joinToString(", "))

        MaterialAlertDialogBuilder(this)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.btn_save) { _, _ ->
                val rawText = dialogBinding.etAllowedDomains.text?.toString().orEmpty()
                val domainList = rawText.split(',', '\n', ';', ' ')
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                val updated = platformManager.updatePlatformDomains(platform.id, domainList)
                if (updated != null) {
                    platformAdapter.updatePlatforms(platformManager.getAllPlatforms())
                    Toast.makeText(this, getString(R.string.toast_domains_updated, platform.name), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, R.string.toast_domains_invalid, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun showClearCacheDialog(platform: Platform) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialog_clear_cache_title, platform.name))
            .setMessage(getString(R.string.dialog_clear_cache_msg, platform.name))
            .setPositiveButton(R.string.btn_clear_cache) { _, _ ->
                PlatformStorageManager.clearCacheForPlatform(this, platform, tabManager.tabs)
                Toast.makeText(this, getString(R.string.toast_cache_cleared, platform.name), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun showWipeDataDialog(platform: Platform) {
        MaterialAlertDialogBuilder(this)
            .setTitle(getString(R.string.dialog_wipe_data_title, platform.name))
            .setMessage(getString(R.string.dialog_wipe_data_msg, platform.name))
            .setPositiveButton(R.string.btn_wipe_data) { _, _ ->
                val matchingTabs = tabManager.tabs.filter { it.platform.id == platform.id }
                for (tab in matchingTabs) {
                    tabManager.closeTab(tab.id)
                }

                if (tabManager.activeTab == null) {
                    showDashboard()
                }

                PlatformStorageManager.wipeDataForPlatform(this, platform) {
                    runOnUiThread {
                        Toast.makeText(this, getString(R.string.toast_data_wiped, platform.name), Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun showDeletePlatformDialog(platform: Platform) {
        MaterialAlertDialogBuilder(this)
            .setTitle("Remove ${platform.name}?")
            .setMessage("Remove ${platform.name} from your Vault?\nYou can re-add it anytime using '${getString(R.string.action_browse_catalog)}'.")
            .setPositiveButton("Remove") { _, _ ->
                platformManager.deletePlatform(platform.id)
                platformAdapter.updatePlatforms(platformManager.getAllPlatforms())
                updatePlatformsEmptyState()
                Toast.makeText(this, "${platform.name} removed", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun applySecureScreenMode(enabled: Boolean) {
        if (enabled) {
            window.setFlags(WindowManager.LayoutParams.FLAG_SECURE, WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    private fun applyFullScreenMode(enabled: Boolean, showToast: Boolean = false) {
        isFullScreenMode = enabled
        if (enabled && tabManager.activeTab != null) {
            binding.topBar.visibility = View.GONE
            updateBottomNavVisibility()
            showFullScreenControls(true)
            // Keep the system navigation bar (bottom buttons) visible while hiding status bar
            WindowInsetsControllerCompat(window, window.decorView).apply {
                hide(WindowInsetsCompat.Type.statusBars())
                show(WindowInsetsCompat.Type.navigationBars())
                systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
            ViewCompat.requestApplyInsets(binding.rootLayout)
            if (showToast) {
                Toast.makeText(this, R.string.toast_full_screen_enabled, Toast.LENGTH_SHORT).show()
            }
        } else {
            if (customView == null) {
                binding.topBar.visibility = View.VISIBLE
                updateBottomNavVisibility()
                showFullScreenControls(false)
                setSystemBarsVisible(true)
                ViewCompat.requestApplyInsets(binding.rootLayout)
            }
            if (showToast) {
                Toast.makeText(this, R.string.toast_full_screen_disabled, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showFullScreenControls(visible: Boolean) {
        if (visible) {
            binding.cardFullScreenControls.apply {
                translationX = 0f
                translationY = 0f
                alpha = 0.45f
                visibility = View.VISIBLE
            }
        } else {
            if (!isFullScreenMode && customView == null) {
                binding.cardFullScreenControls.visibility = View.GONE
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupFullScreenControls() {
        val card = binding.cardFullScreenControls
        var dX = 0f
        var dY = 0f
        var isDragging = false
        var startX = 0f
        var startY = 0f
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop

        card.setOnTouchListener { view, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    dX = view.x - event.rawX
                    dY = view.y - event.rawY
                    startX = event.rawX
                    startY = event.rawY
                    isDragging = false
                    view.animate().alpha(1.0f).setDuration(150).start()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val distance = hypot(event.rawX - startX, event.rawY - startY)
                    if (distance > touchSlop) {
                        isDragging = true
                    }
                    if (isDragging) {
                        val parent = view.parent as? View
                        if (parent != null && parent.width > view.width && parent.height > view.height) {
                            val minX = 0f
                            val maxX = (parent.width - view.width).toFloat()
                            val minY = 0f
                            val maxY = (parent.height - view.height).toFloat()
                            view.x = (event.rawX + dX).coerceIn(minX, maxX)
                            view.y = (event.rawY + dY).coerceIn(minY, maxY)
                        }
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    view.animate().alpha(0.45f).setDuration(300).start()
                    if (!isDragging) {
                        view.playSoundEffect(SoundEffectConstants.CLICK)
                        if (event.x < view.width / 2f) {
                            handleFullScreenDownload()
                        } else {
                            handleFullScreenExit()
                        }
                    }
                    true
                }
                MotionEvent.ACTION_CANCEL -> {
                    view.animate().alpha(0.45f).setDuration(300).start()
                    true
                }
                else -> false
            }
        }
    }

    private fun handleFullScreenExit() {
        if (customView != null) {
            hideCustomView()
        } else if (isFullScreenMode) {
            platformManager.setFullScreenEnabled(false)
            applyFullScreenMode(false, showToast = true)
        }
    }

    private fun handleFullScreenDownload() {
        val activeTab = tabManager.activeTab ?: return
        val webView = activeTab.webView
        val platform = activeTab.platform
        val currentUrl = webView.url ?: activeTab.currentUrl ?: ""

        if (platform?.id == "youtube" || YouTubeStreamHelper.isYouTubeVideoUrl(currentUrl)) {
            handleYouTubeDownload(currentUrl)
            return
        }

        if (platform?.id == "x" || TwitterStreamHelper.isTwitterUrl(currentUrl)) {
            extractAndDownloadVideo(webView)
            return
        }

        detectAndDownloadActiveMedia(webView, platform)
    }

    private fun detectAndDownloadActiveMedia(webView: WebView, platform: Platform?) {
        Toast.makeText(this, R.string.toast_detecting_media, Toast.LENGTH_SHORT).show()

        webView.evaluateJavascript(ImageExtractorHelper.DETECT_ACTIVE_MEDIA_SCRIPT) { rawJson ->
            val activeMedia = ImageExtractorHelper.parseActiveMedia(rawJson)
            if (activeMedia != null && (activeMedia.hasVideo || activeMedia.hasImage)) {
                showStoryDownloadSheet(activeMedia, platform, webView)
            } else {
                extractAndDownloadPageImages(webView)
            }
        }
    }

    private fun showStoryDownloadSheet(
        activeMedia: ActiveMedia,
        platform: Platform?,
        webView: WebView
    ) {
        val sheetBinding = LayoutStoryDownloadSheetBinding.inflate(layoutInflater)
        val dialog = BottomSheetDialog(this)
        dialog.setContentView(sheetBinding.root)

        val isInstagram = platform?.id == "instagram" || (webView.url ?: "").contains("instagram.com")
        val cookieManager = platform?.let { PlatformStorageManager.getCookieManagerForPlatform(it) }
            ?: CookieManager.getInstance()
        val userAgent = webView.settings.userAgentString

        // Configure Video Option
        if (activeMedia.hasVideo && !activeMedia.videoUrl.isNullOrBlank()) {
            sheetBinding.cardDownloadVideo.isEnabled = true
            sheetBinding.cardDownloadVideo.alpha = 1.0f
            sheetBinding.tvVideoSubtitle.text = getString(R.string.desc_download_story_video)
            sheetBinding.cardDownloadVideo.setOnClickListener {
                dialog.dismiss()
                val filename = if (isInstagram) {
                    ImageExtractorHelper.generateStoryFileName("instagram", isVideo = true)
                } else {
                    val prefix = platform?.name?.replace(" ", "") ?: "Media"
                    "${prefix}_video_${System.currentTimeMillis()}.mp4"
                }
                Toast.makeText(this, R.string.toast_downloading_story_video, Toast.LENGTH_SHORT).show()
                if (!activeMedia.audioUrl.isNullOrBlank()) {
                    DownloadHelper.downloadAndMuxVideoAudio(
                        context = this,
                        videoUrl = activeMedia.videoUrl,
                        audioUrl = activeMedia.audioUrl,
                        userAgent = userAgent,
                        cookieManager = cookieManager,
                        customFileName = filename
                    )
                } else {
                    DownloadHelper.downloadFile(
                        context = this,
                        url = activeMedia.videoUrl,
                        userAgent = userAgent,
                        cookieManager = cookieManager,
                        customFileName = filename
                    )
                }
            }
        } else {
            sheetBinding.cardDownloadVideo.isEnabled = false
            sheetBinding.cardDownloadVideo.alpha = 0.45f
            sheetBinding.tvVideoSubtitle.text = getString(R.string.desc_no_story_video)
            sheetBinding.ivVideoArrow.visibility = View.INVISIBLE
        }

        // Configure Image Option (extract frame directly from video when active media is a video,
        // avoiding preloaded/adjacent story thumbnails; otherwise download the detected photo)
        if (activeMedia.hasVideo && !activeMedia.videoUrl.isNullOrBlank()) {
            sheetBinding.cardDownloadImage.isEnabled = true
            sheetBinding.cardDownloadImage.alpha = 1.0f
            sheetBinding.tvImageSubtitle.text = getString(R.string.desc_extract_video_frame)
            sheetBinding.cardDownloadImage.setOnClickListener {
                dialog.dismiss()
                val filename = if (isInstagram) {
                    ImageExtractorHelper.generateStoryFileName("instagram", isVideo = false, ext = "jpg")
                } else {
                    val prefix = platform?.name?.replace(" ", "") ?: "Media"
                    "${prefix}_photo_${System.currentTimeMillis()}.jpg"
                }
                Toast.makeText(this, R.string.toast_downloading_story_photo, Toast.LENGTH_SHORT).show()
                DownloadHelper.extractAndSaveVideoFrame(
                    context = this,
                    videoUrl = activeMedia.videoUrl,
                    userAgent = userAgent,
                    cookieManager = cookieManager,
                    customFileName = filename
                )
            }
        } else if (activeMedia.hasImage && !activeMedia.imageUrl.isNullOrBlank()) {
            sheetBinding.cardDownloadImage.isEnabled = true
            sheetBinding.cardDownloadImage.alpha = 1.0f
            sheetBinding.tvImageSubtitle.text = getString(R.string.desc_download_story_photo)
            sheetBinding.cardDownloadImage.setOnClickListener {
                dialog.dismiss()
                val format = DownloadHelper.inferMediaFormat(activeMedia.imageUrl, null, true)
                val ext = format?.first ?: "jpg"
                val filename = if (isInstagram) {
                    ImageExtractorHelper.generateStoryFileName("instagram", isVideo = false, ext = ext)
                } else {
                    val prefix = platform?.name?.replace(" ", "") ?: "Media"
                    "${prefix}_photo_${System.currentTimeMillis()}.$ext"
                }
                Toast.makeText(this, R.string.toast_downloading_story_photo, Toast.LENGTH_SHORT).show()
                DownloadHelper.downloadFile(
                    context = this,
                    url = activeMedia.imageUrl,
                    userAgent = userAgent,
                    cookieManager = cookieManager,
                    customFileName = filename
                )
            }
        } else {
            sheetBinding.cardDownloadImage.isEnabled = false
            sheetBinding.cardDownloadImage.alpha = 0.45f
            sheetBinding.tvImageSubtitle.text = getString(R.string.desc_no_story_photo)
            sheetBinding.ivImageArrow.visibility = View.INVISIBLE
        }

        sheetBinding.btnStorySheetClose.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnScanAllImages.setOnClickListener {
            dialog.dismiss()
            extractAndDownloadPageImages(webView)
        }

        dialog.show()
    }

    private fun setSystemBarsVisible(visible: Boolean) {
        WindowInsetsControllerCompat(window, window.decorView).apply {
            if (visible) {
                show(WindowInsetsCompat.Type.systemBars())
            } else {
                hide(WindowInsetsCompat.Type.systemBars())
                systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        }
    }

    private fun openMediaInNewTab(mediaUrl: String) {
        val host = try {
            Uri.parse(mediaUrl).host?.lowercase() ?: "media"
        } catch (_: Exception) {
            "media"
        }
        val mediaPlatform = Platform(
            id = "media_" + UUID.randomUUID().toString().take(8),
            name = "Media",
            url = mediaUrl,
            iconType = "globe",
            allowedDomains = listOf(host)
        )
        openPlatformInNewTab(mediaPlatform, mediaUrl)
    }

    private fun showOpenUrlDialog() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_open_url, null)
        val etOpenUrl = dialogView.findViewById<TextInputEditText>(R.id.etOpenUrl)
        val tilUrl = dialogView.findViewById<TextInputLayout>(R.id.tilUrl)

        if (platformManager.isPolishUrlsEnabled()) {
            tilUrl.isHelperTextEnabled = true
            tilUrl.helperText = getString(R.string.helper_url_cleaning)
        } else {
            tilUrl.helperText = null
            tilUrl.isHelperTextEnabled = false
        }

        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clipData = clipboard?.primaryClip
        if (clipData != null && clipData.itemCount > 0) {
            val clipText = clipData.getItemAt(0)?.text?.toString()?.trim()
            if (!clipText.isNullOrBlank()) {
                val candidate = extractUrlFromText(clipText) ?: if (clipText.startsWith("http://", ignoreCase = true) || clipText.startsWith("https://", ignoreCase = true)) clipText else null
                if (candidate != null) {
                    val cleanCandidate = if (platformManager.isPolishUrlsEnabled()) {
                        UrlPolisher.polishUrl(candidate).polishedUrl
                    } else {
                        candidate
                    }
                    etOpenUrl.setText(cleanCandidate)
                    etOpenUrl.selectAll()
                }
            }
        }

        MaterialAlertDialogBuilder(this)
            .setView(dialogView)
            .setPositiveButton(R.string.btn_open) { _, _ ->
                val inputUrl = etOpenUrl.text?.toString()?.trim() ?: ""
                val isBurner = dialogView.findViewById<MaterialCheckBox>(R.id.cbBurnerMode)?.isChecked == true
                if (inputUrl.isNotEmpty()) {
                    openSocialUrlIfSupported(inputUrl, isBurner = isBurner)
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun openSocialUrlIfSupported(rawUrl: String, isBurner: Boolean = false): Boolean {
        val normalizedUrl = platformManager.normalizeUrl(rawUrl)
        val urlToOpen = if (platformManager.isPolishUrlsEnabled()) {
            val result = UrlPolisher.polishUrl(normalizedUrl)
            if (result.wasPolished) {
                val count = result.removedParams.size
                val msg = if (count == 1) {
                    "Polished URL (removed 1 tracking parameter)"
                } else {
                    "Polished URL (removed $count tracking parameters)"
                }
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
            result.polishedUrl
        } else {
            normalizedUrl
        }
        val matchedPlatform = platformManager.findMatchingPlatform(urlToOpen)
        if (matchedPlatform != null) {
            openPlatformInNewTab(matchedPlatform, urlToOpen, isEphemeral = isBurner)
            if (isBurner) {
                Toast.makeText(this, getString(R.string.toast_burner_tab_opened, matchedPlatform.name), Toast.LENGTH_SHORT).show()
            }
            return true
        }

        val matchedPreset = platformManager.findMatchingPreset(urlToOpen)
        if (matchedPreset != null) {
            MaterialAlertDialogBuilder(this)
                .setTitle("Add & Open ${matchedPreset.name}?")
                .setMessage("${matchedPreset.name} isn't in your Vault yet. Add it to your dashboard and open this link in an isolated sandbox?")
                .setPositiveButton("Add & Open") { _, _ ->
                    platformManager.addPlatform(matchedPreset)
                    platformAdapter.updatePlatforms(platformManager.getAllPlatforms())
                    updatePlatformsEmptyState()
                    openPlatformInNewTab(matchedPreset, urlToOpen, isEphemeral = isBurner)
                    if (isBurner) {
                        Toast.makeText(this, getString(R.string.toast_burner_tab_opened, matchedPreset.name), Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
            return false
        }

        val host = try {
            Uri.parse(urlToOpen).host ?: urlToOpen
        } catch (_: Exception) {
            urlToOpen
        }

        if (isBurner) {
            val genericPlatform = Platform(
                id = "burner_" + UUID.randomUUID().toString().take(8),
                name = host.removePrefix("www.").substringBefore('.').replaceFirstChar { it.uppercase() }.ifEmpty { "Web" },
                url = urlToOpen,
                iconType = "globe",
                allowedDomains = listOf(host)
            )
            openPlatformInNewTab(genericPlatform, urlToOpen, isEphemeral = true)
            Toast.makeText(this, getString(R.string.toast_burner_tab_opened, genericPlatform.name), Toast.LENGTH_SHORT).show()
            return true
        }
        MaterialAlertDialogBuilder(this)
            .setTitle("Add Website to Vault?")
            .setMessage("The website ($host) isn't in your Vault yet. Would you like to add it as a custom sandboxed app to open this link?")
            .setPositiveButton("Add Custom Website") { _, _ ->
                showAddPlatformDialog(urlToOpen)
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
        return false
    }

    private fun handleIncomingIntent(incomingIntent: Intent?) {
        if (incomingIntent == null) return

        when (incomingIntent.action) {
            Intent.ACTION_VIEW -> {
                val dataUri = incomingIntent.dataString
                if (!dataUri.isNullOrBlank()) {
                    openSocialUrlIfSupported(dataUri)
                    incomingIntent.data = null
                }
            }
            Intent.ACTION_SEND -> {
                if (incomingIntent.type == "text/plain") {
                    val sharedText = incomingIntent.getStringExtra(Intent.EXTRA_TEXT)
                    if (!sharedText.isNullOrBlank()) {
                        val extractedUrl = extractUrlFromText(sharedText)
                        if (extractedUrl != null) {
                            openSocialUrlIfSupported(extractedUrl)
                        } else {
                            Toast.makeText(this, "No valid link found in shared text", Toast.LENGTH_SHORT).show()
                        }
                        incomingIntent.removeExtra(Intent.EXTRA_TEXT)
                    }
                }
            }
            AppShortcutHelper.ACTION_SHORTCUT_BURNER -> {
                showAddPlatformDialog()
            }
            AppShortcutHelper.ACTION_SHORTCUT_PLATFORM -> {
                val platformId = incomingIntent.getStringExtra(AppShortcutHelper.EXTRA_SHORTCUT_PLATFORM_ID)
                if (!platformId.isNullOrBlank()) {
                    val target = platformManager.getAllPlatforms().find { it.id == platformId }
                        ?: PlatformManager.PRESET_PLATFORMS.find { it.id == platformId }
                    if (target != null) {
                        openPlatformInNewTab(target)
                    }
                }
            }
        }
    }

    private fun extractUrlFromText(text: String): String? {
        val urlRegex = Regex("""https?://[^\s]+""", RegexOption.IGNORE_CASE)
        val match = urlRegex.find(text)
        return match?.value?.trimEnd('.', ',', ')', ']', ';', '>', '!', '"', '\'')
    }

    private fun extractAndDownloadVideo(webView: WebView) {
        val currentTab = tabManager.activeTab
        val currentUrl = webView.url ?: currentTab?.currentUrl ?: ""
        if (currentUrl.contains("/stories/")) {
            detectAndDownloadActiveMedia(webView, currentTab?.platform)
            return
        }

        val isYouTube = currentTab?.platform?.id == "youtube" ||
                currentUrl.contains("youtube.com", ignoreCase = true) ||
                currentUrl.contains("youtu.be", ignoreCase = true)
        val isTwitter = currentTab?.platform?.id == "x" ||
                TwitterStreamHelper.isTwitterUrl(currentUrl)

        if (isYouTube) {
            webView.evaluateJavascript("window.location.href") { locResult ->
                val jsUrl = locResult?.trim('"', ' ', '\n')?.takeIf { it.startsWith("http") }
                val effectiveUrl = jsUrl ?: webView.url ?: currentTab?.currentUrl ?: ""
                handleYouTubeDownload(effectiveUrl)
            }
            return
        }

        if (isTwitter) {
            val twitterJs = """
                (function() {
                    var videos = document.getElementsByTagName('video');
                    function findStatusLink(el) {
                        if (!el) return null;
                        var article = el.closest('article');
                        if (article) {
                            var timeEl = article.querySelector('time');
                            var timeA = timeEl ? timeEl.closest('a') : null;
                            if (timeA && timeA.href && timeA.href.indexOf('/status/') !== -1) {
                                return timeA.href;
                            }
                            var anyStatusA = article.querySelector('a[href*="/status/"]');
                            if (anyStatusA && anyStatusA.href) {
                                return anyStatusA.href;
                            }
                        }
                        return null;
                    }

                    // 1. Actively playing video
                    for (var i = 0; i < videos.length; i++) {
                        var v = videos[i];
                        if (!v.paused && v.currentTime > 0 && !v.ended) {
                            var link = findStatusLink(v);
                            if (link) return link;
                        }
                    }

                    // 2. Visible video in viewport
                    var winHeight = window.innerHeight || document.documentElement.clientHeight;
                    for (var i = 0; i < videos.length; i++) {
                        var v = videos[i];
                        var rect = v.getBoundingClientRect();
                        if (rect.bottom > 0 && rect.top < winHeight) {
                            var link = findStatusLink(v);
                            if (link) return link;
                        }
                    }

                    // 3. Any video inside an article
                    for (var i = 0; i < videos.length; i++) {
                        var link = findStatusLink(videos[i]);
                        if (link) return link;
                    }

                    // 4. Current page URL if it contains a status permalink
                    if (window.location.href.indexOf('/status/') !== -1) {
                        return window.location.href;
                    }

                    return window.location.href;
                })();
            """.trimIndent()

            webView.evaluateJavascript(twitterJs) { result ->
                val jsUrl = result?.trim('"', ' ', '\n')?.takeIf { it.startsWith("http") }
                val effectiveUrl = jsUrl ?: webView.url ?: currentTab?.currentUrl ?: ""
                handleTwitterDownload(effectiveUrl)
            }
            return
        }

        webView.evaluateJavascript(ImageExtractorHelper.DETECT_ACTIVE_MEDIA_SCRIPT) { rawJson ->
            val activeMedia = ImageExtractorHelper.parseActiveMedia(rawJson)
            if (activeMedia != null && activeMedia.hasVideo && !activeMedia.videoUrl.isNullOrBlank()) {
                DownloadHelper.downloadFile(
                    context = this@MainActivity,
                    url = activeMedia.videoUrl,
                    userAgent = webView.settings.userAgentString
                )
            } else {
                val js = """
                    (function() {
                        var videos = document.getElementsByTagName('video');
                        for (var i = 0; i < videos.length; i++) {
                            var v = videos[i];
                            if (v.currentSrc && v.currentSrc.startsWith('http')) return v.currentSrc;
                            if (v.src && v.src.startsWith('http')) return v.src;
                            var sources = v.getElementsByTagName('source');
                            for (var j = 0; j < sources.length; j++) {
                                if (sources[j].src && sources[j].src.startsWith('http')) return sources[j].src;
                            }
                        }
                        return null;
                    })();
                """.trimIndent()

                webView.evaluateJavascript(js) { result ->
                    val cleanResult = result?.trim('"', ' ', '\n')
                    if (!cleanResult.isNullOrBlank() && cleanResult != "null" && (cleanResult.startsWith("http://") || cleanResult.startsWith("https://"))) {
                        DownloadHelper.downloadFile(
                            context = this@MainActivity,
                            url = cleanResult,
                            userAgent = webView.settings.userAgentString
                        )
                    } else {
                        val pageUrl = webView.url ?: currentTab?.currentUrl
                        if (!pageUrl.isNullOrBlank() && (pageUrl.startsWith("http://") || pageUrl.startsWith("https://"))) {
                            Toast.makeText(this@MainActivity, R.string.no_video_found_try_cobalt, Toast.LENGTH_SHORT).show()
                            openInAppCobaltDownloader(pageUrl)
                        } else {
                            Toast.makeText(this@MainActivity, "No downloadable video stream found on this page", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        }
    }

    private fun extractAndDownloadImages(webView: WebView) {
        val currentTab = tabManager.activeTab
        val currentUrl = webView.url ?: currentTab?.currentUrl ?: ""
        if (currentUrl.contains("/stories/")) {
            detectAndDownloadActiveMedia(webView, currentTab?.platform)
            return
        }
        extractAndDownloadPageImages(webView)
    }

    private fun extractAndDownloadPageImages(webView: WebView) {
        val currentTab = tabManager.activeTab
        val platform = currentTab?.platform
        Toast.makeText(this, R.string.toast_extracting_images, Toast.LENGTH_SHORT).show()

        webView.evaluateJavascript(ImageExtractorHelper.EXTRACTION_SCRIPT) { jsonResult ->
            val images = ImageExtractorHelper.parseExtractedImages(jsonResult, platform?.id)
            if (images.isNotEmpty()) {
                showDownloadImagesSheet(images, platform, webView)
            } else {
                Toast.makeText(this, R.string.toast_no_images_found, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDownloadImagesSheet(
        images: List<ExtractedImage>,
        platform: Platform?,
        webView: WebView
    ) {
        val dialog = BottomSheetDialog(this)
        val sheetBinding = LayoutDownloadImagesSheetBinding.inflate(layoutInflater)
        dialog.setContentView(sheetBinding.root)

        val cookieManager = platform?.let { PlatformStorageManager.getCookieManagerForPlatform(it) }
            ?: CookieManager.getInstance()
        val userAgent = webView.settings.userAgentString

        sheetBinding.tvImagesSheetSubtitle.text = if (images.size == 1) {
            "Found 1 image on this page"
        } else {
            "Found ${images.size} images • Tap to select or bulk download"
        }

        fun updateDownloadButtonText(selectedCount: Int) {
            if (selectedCount == images.size && images.size > 1) {
                sheetBinding.btnDownloadSelected.text = getString(R.string.btn_download_all, selectedCount)
                sheetBinding.btnToggleSelectAll.text = getString(R.string.btn_deselect_all)
            } else {
                sheetBinding.btnDownloadSelected.text = getString(R.string.btn_download_selected, selectedCount)
                sheetBinding.btnToggleSelectAll.text = if (selectedCount == 0) {
                    getString(R.string.btn_select_all)
                } else {
                    getString(R.string.btn_deselect_all)
                }
            }
            sheetBinding.btnDownloadSelected.isEnabled = selectedCount > 0
        }

        lateinit var adapter: ExtractedImageAdapter

        adapter = ExtractedImageAdapter(
            images = images,
            cookieManager = cookieManager,
            userAgent = userAgent,
            onSelectionChanged = {
                updateDownloadButtonText(adapter.selectedImages.size)
            },
            onSingleDownloadClick = { item, position ->
                val safeName = ImageExtractorHelper.generateSafeFileName(
                    item = item,
                    platformId = platform?.id,
                    index = position,
                    total = images.size
                )
                DownloadHelper.downloadFile(
                    context = this@MainActivity,
                    url = item.url,
                    userAgent = userAgent,
                    cookieManager = cookieManager,
                    customFileName = safeName,
                    isImage = true
                )
            }
        )

        sheetBinding.rvExtractedImages.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            this.adapter = adapter
            setHasFixedSize(true)
        }

        updateDownloadButtonText(images.size)

        sheetBinding.btnToggleSelectAll.setOnClickListener {
            val allSelected = adapter.selectedImages.size == images.size
            adapter.selectAll(!allSelected)
        }

        sheetBinding.btnCancelDownload.setOnClickListener {
            dialog.dismiss()
        }

        sheetBinding.btnDownloadSelected.setOnClickListener {
            val toDownload = adapter.selectedImages
            if (toDownload.isEmpty()) return@setOnClickListener

            val total = toDownload.size
            Toast.makeText(
                this,
                getString(R.string.toast_downloading_images, total),
                Toast.LENGTH_SHORT
            ).show()

            for ((idx, item) in toDownload.withIndex()) {
                val safeName = ImageExtractorHelper.generateSafeFileName(
                    item = item,
                    platformId = platform?.id,
                    index = idx,
                    total = total
                )
                DownloadHelper.downloadFile(
                    context = this@MainActivity,
                    url = item.url,
                    userAgent = userAgent,
                    cookieManager = cookieManager,
                    customFileName = safeName,
                    isImage = true
                )
            }
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun handleYouTubeDownload(videoUrl: String) {
        val cleanUrl = if (platformManager.isPolishUrlsEnabled()) {
            UrlPolisher.polishUrl(videoUrl).polishedUrl
        } else {
            videoUrl
        }

        if (!YouTubeStreamHelper.isYouTubeVideoUrl(cleanUrl)) {
            Toast.makeText(this, R.string.yt_no_video_open, Toast.LENGTH_SHORT).show()
            return
        }

        Toast.makeText(this, R.string.yt_extracting_streams, Toast.LENGTH_SHORT).show()

        Thread {
            val result = YouTubeStreamHelper.extractStreams(cleanUrl)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (result.isSuccess) {
                    val items = result.getOrNull()
                    if (!items.isNullOrEmpty()) {
                        showYouTubeStreamSelectionDialog(items, cleanUrl)
                    } else {
                        showYouTubeDownloadOptions(cleanUrl, isFallback = true)
                    }
                } else {
                    showYouTubeDownloadOptions(cleanUrl, isFallback = true)
                }
            }
        }.start()
    }

    private fun showYouTubeStreamSelectionDialog(items: List<YouTubeStreamItem>, videoUrl: String) {
        val videoTitle = items.first().title
        val displayOptions = items.map { "${it.resolution} • ${it.formatName}" }.toMutableList()
        displayOptions.add(getString(R.string.yt_option_more_external))

        val titleText = if (videoTitle.isNotBlank() && videoTitle != "YouTube Video") {
            val truncatedTitle = if (videoTitle.length > 75) videoTitle.take(72).trimEnd() + "…" else videoTitle
            SpannableStringBuilder().apply {
                append(getString(R.string.yt_select_quality_title))
                append("\n")
                val start = length
                append(truncatedTitle)
                setSpan(
                    RelativeSizeSpan(0.75f),
                    start,
                    length,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        } else {
            getString(R.string.yt_select_quality_title)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(titleText)
            .setItems(displayOptions.toTypedArray()) { _, which ->
                if (which < items.size) {
                    val selectedItem = items[which]
                    DownloadHelper.downloadFile(
                        context = this@MainActivity,
                        url = selectedItem.url,
                        userAgent = tabManager.activeTab?.webView?.settings?.userAgentString,
                        mimeType = selectedItem.mimeType,
                        customFileName = selectedItem.safeFileName
                    )
                } else {
                    showYouTubeDownloadOptions(videoUrl, isFallback = false)
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun showYouTubeDownloadOptions(videoUrl: String, isFallback: Boolean = false) {
        val cleanUrl = if (platformManager.isPolishUrlsEnabled()) {
            UrlPolisher.polishUrl(videoUrl).polishedUrl
        } else {
            videoUrl
        }

        val messageRes = if (isFallback) R.string.yt_extract_failed else R.string.yt_download_message

        val options = arrayOf(
            getString(R.string.yt_download_cobalt),
            getString(R.string.yt_download_external_app),
            getString(R.string.yt_download_copy_link)
        )

        val titleText = SpannableStringBuilder().apply {
            append(getString(R.string.yt_download_title))
            append("\n")
            val start = length
            append(getString(messageRes))
            setSpan(
                RelativeSizeSpan(0.75f),
                start,
                length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(titleText)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        openInAppCobaltDownloader(cleanUrl)
                    }
                    1 -> {
                        // Open with dedicated video downloader app (Seal, NewPipe, YTDLnis, etc.)
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl))
                        val chooser = Intent.createChooser(intent, getString(R.string.yt_download_chooser_title))
                        try {
                            startActivity(chooser)
                        } catch (e: Exception) {
                            Toast.makeText(this, "No compatible downloader app found", Toast.LENGTH_SHORT).show()
                        }
                    }
                    2 -> {
                        // Copy clean link to clipboard
                        ClipboardHelper.copyText(this, "Clean YouTube Link", cleanUrl, platformManager.isClipboardProtectionEnabled())
                        Toast.makeText(this, R.string.toast_clean_link_copied, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun openInAppCobaltDownloader(mediaUrl: String) {
        val cleanUrl = if (platformManager.isPolishUrlsEnabled()) {
            UrlPolisher.polishUrl(mediaUrl).polishedUrl
        } else {
            mediaUrl
        }

        val sheetDialog = BottomSheetDialog(this)
        val sheetBinding = LayoutCobaltSheetBinding.inflate(layoutInflater)
        sheetDialog.setContentView(sheetBinding.root)

        // Make the bottom sheet responsive (approx 82% of screen height)
        val displayMetrics = resources.displayMetrics
        val targetHeight = (displayMetrics.heightPixels * 0.82).toInt()
        sheetBinding.cobaltWebViewContainer.layoutParams.height = targetHeight

        sheetDialog.behavior.apply {
            state = BottomSheetBehavior.STATE_EXPANDED
            skipCollapsed = true
            isHideable = true
        }

        val webView = sheetBinding.cobaltWebView
        val profileName = "sv_profile_cobalt"
        val cookieManager = if (WebViewFeature.isFeatureSupported(WebViewFeature.MULTI_PROFILE)) {
            val profile = ProfileStore.getInstance().getOrCreateProfile(profileName)
            WebViewCompat.setProfile(webView, profile.name)
            profile.cookieManager
        } else {
            CookieManager.getInstance()
        }

        with(webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            useWideViewPort = true
            loadWithOverviewMode = true
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            allowFileAccess = false
            allowContentAccess = false
            @Suppress("DEPRECATION")
            saveFormData = false
            setGeolocationEnabled(false)
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            textZoom = platformManager.getTextZoom()
        }

        applyWebDarkMode(webView.settings)

        if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_ENABLE)) {
            WebSettingsCompat.setSafeBrowsingEnabled(webView.settings, true)
        }

        cookieManager.apply {
            setAcceptCookie(true)
            setAcceptThirdPartyCookies(webView, true) // Required for Cobalt web UI and Turnstile challenge
        }

        webView.setDownloadListener { downloadUrl, userAgent, contentDisposition, mimeType, _ ->
            DownloadHelper.downloadFile(
                context = this@MainActivity,
                url = downloadUrl,
                userAgent = userAgent,
                contentDisposition = contentDisposition,
                mimeType = mimeType,
                cookieManager = cookieManager
            )
            Toast.makeText(this@MainActivity, R.string.toast_cobalt_download_started, Toast.LENGTH_SHORT).show()
            sheetDialog.dismiss()
        }

        sheetBinding.btnCobaltClose.setOnClickListener {
            sheetDialog.dismiss()
        }

        sheetBinding.btnCobaltReload.setOnClickListener {
            webView.reload()
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                if (newProgress in 1..99) {
                    sheetBinding.cobaltProgressBar.visibility = View.VISIBLE
                    sheetBinding.cobaltProgressBar.progress = newProgress
                } else {
                    sheetBinding.cobaltProgressBar.visibility = View.GONE
                }
            }
        }

        webView.webViewClient = object : WebViewClientCompat() {
            override fun onSafeBrowsingHit(
                view: WebView,
                request: WebResourceRequest,
                threatType: Int,
                callback: SafeBrowsingResponseCompat
            ) {
                if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_RESPONSE_BACK_TO_SAFETY)) {
                    callback.backToSafety(true)
                } else if (WebViewFeature.isFeatureSupported(WebViewFeature.SAFE_BROWSING_RESPONSE_SHOW_INTERSTITIAL)) {
                    callback.showInterstitial(true)
                }
            }

            override fun onRenderProcessGone(
                view: WebView?,
                detail: RenderProcessGoneDetail?
            ): Boolean {
                view?.let { wv ->
                    (wv.parent as? ViewGroup)?.removeView(wv)
                    wv.destroy()
                }
                sheetDialog.dismiss()
                return true
            }

            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val uri = request.url ?: return false
                val url = uri.toString()

                // If navigating to a direct media stream or download URL, intercept and download
                if (DownloadHelper.isMediaUrl(url)) {
                    DownloadHelper.downloadFile(
                        context = this@MainActivity,
                        url = url,
                        cookieManager = cookieManager
                    )
                    Toast.makeText(this@MainActivity, R.string.toast_cobalt_download_started, Toast.LENGTH_SHORT).show()
                    sheetDialog.dismiss()
                    return true
                }

                val host = uri.host?.lowercase().orEmpty()
                val configuredHost = try {
                    java.net.URI(platformManager.getCobaltInstanceUrl()).host?.lowercase().orEmpty()
                } catch (_: Exception) {
                    "cobalt.tools"
                }

                if (host.contains("cobalt.tools") || host == configuredHost || host.endsWith(".$configuredHost") || host.contains("cloudflare")) {
                    return false
                }

                // If Cobalt redirects or tunnels to a download CDN, intercept and download
                if (url.startsWith("http://") || url.startsWith("https://")) {
                    DownloadHelper.downloadFile(
                        context = this@MainActivity,
                        url = url,
                        cookieManager = cookieManager
                    )
                    Toast.makeText(this@MainActivity, R.string.toast_cobalt_download_started, Toast.LENGTH_SHORT).show()
                    sheetDialog.dismiss()
                    return true
                }

                return false
            }
        }

        val baseInstance = platformManager.getCobaltInstanceUrl().trimEnd('/')
        val cobaltUrl = "$baseInstance/?u=" + Uri.encode(cleanUrl)
        webView.loadUrl(cobaltUrl)

        sheetDialog.setOnDismissListener {
            webView.stopLoading()
            webView.destroy()
        }

        sheetDialog.show()
    }

    private fun handleTwitterDownload(postUrl: String) {
        val cleanUrl = if (platformManager.isPolishUrlsEnabled()) {
            UrlPolisher.polishUrl(postUrl).polishedUrl
        } else {
            postUrl
        }

        val tweetId = TwitterStreamHelper.extractTweetId(cleanUrl)
        if (tweetId == null) {
            Toast.makeText(this, R.string.x_no_video_open, Toast.LENGTH_SHORT).show()
            showTwitterDownloadOptions(cleanUrl, isFallback = true)
            return
        }

        Toast.makeText(this, R.string.x_extracting_streams, Toast.LENGTH_SHORT).show()

        Thread {
            val result = TwitterStreamHelper.extractStreams(cleanUrl)
            runOnUiThread {
                if (isFinishing || isDestroyed) return@runOnUiThread
                if (result.isSuccess) {
                    val items = result.getOrNull()
                    if (!items.isNullOrEmpty()) {
                        showTwitterStreamSelectionDialog(items, cleanUrl)
                    } else {
                        showTwitterDownloadOptions(cleanUrl, isFallback = true)
                    }
                } else {
                    showTwitterDownloadOptions(cleanUrl, isFallback = true)
                }
            }
        }.start()
    }

    private fun showTwitterStreamSelectionDialog(items: List<TwitterStreamItem>, postUrl: String) {
        val videoTitle = items.first().title
        val displayOptions = items.map { it.formatName }.toMutableList()
        displayOptions.add(getString(R.string.yt_option_more_external))

        val titleText = if (videoTitle.isNotBlank() && videoTitle != "X Post") {
            val truncatedTitle = if (videoTitle.length > 75) videoTitle.take(72).trimEnd() + "…" else videoTitle
            SpannableStringBuilder().apply {
                append(getString(R.string.x_select_quality_title))
                append("\n")
                val start = length
                append(truncatedTitle)
                setSpan(
                    RelativeSizeSpan(0.75f),
                    start,
                    length,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
        } else {
            getString(R.string.x_select_quality_title)
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(titleText)
            .setItems(displayOptions.toTypedArray()) { _, which ->
                if (which < items.size) {
                    val selectedItem = items[which]
                    DownloadHelper.downloadFile(
                        context = this@MainActivity,
                        url = selectedItem.url,
                        userAgent = tabManager.activeTab?.webView?.settings?.userAgentString,
                        mimeType = selectedItem.mimeType,
                        customFileName = selectedItem.safeFileName
                    )
                } else {
                    showTwitterDownloadOptions(postUrl, isFallback = false)
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun showTwitterDownloadOptions(postUrl: String, isFallback: Boolean = false) {
        val cleanUrl = if (platformManager.isPolishUrlsEnabled()) {
            UrlPolisher.polishUrl(postUrl).polishedUrl
        } else {
            postUrl
        }

        val messageRes = if (isFallback) R.string.x_extract_failed else R.string.x_download_message

        val options = arrayOf(
            getString(R.string.x_download_cobalt),
            getString(R.string.x_download_external_app),
            getString(R.string.x_download_copy_link)
        )

        val titleText = SpannableStringBuilder().apply {
            append(getString(R.string.x_download_title))
            append("\n")
            val start = length
            append(getString(messageRes))
            setSpan(
                RelativeSizeSpan(0.75f),
                start,
                length,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }

        MaterialAlertDialogBuilder(this)
            .setTitle(titleText)
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        openInAppCobaltDownloader(cleanUrl)
                    }
                    1 -> {
                        // Open with dedicated video downloader app (Seal, YTDLnis, etc.)
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(cleanUrl))
                        val chooser = Intent.createChooser(intent, getString(R.string.x_download_chooser_title))
                        try {
                            startActivity(chooser)
                        } catch (_: Exception) {
                            Toast.makeText(this, "No compatible downloader app found", Toast.LENGTH_SHORT).show()
                        }
                    }
                    2 -> {
                        // Copy clean link to clipboard
                        ClipboardHelper.copyText(this, "Clean X Link", cleanUrl, platformManager.isClipboardProtectionEnabled())
                        Toast.makeText(this, R.string.toast_clean_link_copied, Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun shareCurrentLink(copyOnly: Boolean = false) {
        val currentTab = tabManager.activeTab
        if (currentTab == null) {
            Toast.makeText(this, R.string.toast_no_link_to_share, Toast.LENGTH_SHORT).show()
            return
        }
        val currentUrl = currentTab.webView.url ?: currentTab.currentUrl
        if (currentUrl.isNullOrBlank()) {
            Toast.makeText(this, R.string.toast_no_link_to_share, Toast.LENGTH_SHORT).show()
            return
        }

        val urlToShare = if (platformManager.isPolishUrlsEnabled()) {
            UrlPolisher.polishUrl(currentUrl).polishedUrl
        } else {
            currentUrl
        }

        if (copyOnly) {
            ClipboardHelper.copyText(this, "Clean Link", urlToShare, platformManager.isClipboardProtectionEnabled())
            Toast.makeText(this, R.string.toast_clean_link_copied, Toast.LENGTH_SHORT).show()
        } else {
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, urlToShare)
                val pageTitle = currentTab.webView.title
                if (!pageTitle.isNullOrBlank()) {
                    putExtra(Intent.EXTRA_SUBJECT, pageTitle)
                }
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_link_chooser_title)))
        }
    }

    private fun updateDashboardFavourites() {
        val allFavourites = favouritesManager.getAllFavourites()
        if (allFavourites.isEmpty()) {
            binding.cardFavouritesEmpty.visibility = View.VISIBLE
            binding.rvDashboardFavourites.visibility = View.GONE
            binding.btnViewAllFavourites.visibility = View.GONE
        } else {
            binding.cardFavouritesEmpty.visibility = View.GONE
            binding.rvDashboardFavourites.visibility = View.VISIBLE
            val previewList = allFavourites.take(5)
            dashboardFavouriteAdapter.updateFavourites(previewList)
            binding.btnViewAllFavourites.visibility = View.VISIBLE
            binding.btnViewAllFavourites.text = getString(
                R.string.dashboard_favourites_view_all_count,
                allFavourites.size
            )
        }
    }

    private fun launchExportFavourites() {
        if (favouritesManager.getFavouritesCount() == 0) {
            Toast.makeText(this, R.string.toast_export_favourites_empty, Toast.LENGTH_SHORT).show()
            return
        }
        val dateStamp = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        exportFavouritesLauncher.launch("vaultbrowse_favourites_$dateStamp.json")
    }

    private fun launchImportFavourites() {
        importFavouritesLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
    }

    private fun handleImportedFavouritesJson(jsonContent: String) {
        val existingCount = favouritesManager.getFavouritesCount()
        if (existingCount > 0) {
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_import_mode_title)
                .setMessage(getString(R.string.dialog_import_mode_msg, existingCount))
                .setPositiveButton(R.string.btn_import_merge) { _, _ ->
                    applyImportedFavourites(jsonContent, replaceExisting = false)
                }
                .setNeutralButton(R.string.btn_import_replace) { _, _ ->
                    applyImportedFavourites(jsonContent, replaceExisting = true)
                }
                .setNegativeButton(R.string.btn_cancel, null)
                .show()
        } else {
            applyImportedFavourites(jsonContent, replaceExisting = false)
        }
    }

    private fun applyImportedFavourites(jsonContent: String, replaceExisting: Boolean) {
        val result = favouritesManager.importFromJson(jsonContent, replaceExisting)
        result.onSuccess { summary ->
            Toast.makeText(
                this,
                getString(
                    R.string.toast_import_favourites_summary,
                    summary.addedCount,
                    summary.updatedCount,
                    summary.skippedCount
                ),
                Toast.LENGTH_LONG
            ).show()
            updateDashboardFavourites()
            updateFavouriteButtonState()
            activeFavouritesSheetRefresh?.invoke()
        }.onFailure {
            Toast.makeText(this, R.string.toast_import_favourites_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateFavouriteButtonState() {
        val currentTab = tabManager.activeTab
        if (currentTab == null || binding.dashboardView.visibility == View.VISIBLE) {
            binding.btnFavourite.visibility = View.GONE
            return
        }
        binding.btnFavourite.visibility = View.VISIBLE
        val currentUrl = currentTab.webView.url ?: currentTab.currentUrl
        val isFav = favouritesManager.isFavourite(currentUrl)
        if (isFav) {
            binding.btnFavourite.setImageResource(R.drawable.ic_star)
            binding.btnFavourite.setColorFilter(Color.parseColor("#EAB308"))
            binding.btnFavourite.contentDescription = getString(R.string.action_unfavourite)
        } else {
            binding.btnFavourite.setImageResource(R.drawable.ic_star_border)
            binding.btnFavourite.setColorFilter(getColor(R.color.on_surface))
            binding.btnFavourite.contentDescription = getString(R.string.action_favourite)
        }
    }

    private fun toggleFavouriteCurrentPage() {
        val currentTab = tabManager.activeTab
        if (currentTab == null) {
            Toast.makeText(this, "No active page to bookmark", Toast.LENGTH_SHORT).show()
            return
        }
        val currentUrl = currentTab.webView.url ?: currentTab.currentUrl
        if (currentUrl.isNullOrBlank()) {
            Toast.makeText(this, "No active page to bookmark", Toast.LENGTH_SHORT).show()
            return
        }

        if (favouritesManager.isFavourite(currentUrl)) {
            favouritesManager.removeFavouriteByUrl(currentUrl)
            Toast.makeText(this, R.string.toast_favourite_removed, Toast.LENGTH_SHORT).show()
        } else {
            val title = currentTab.webView.title ?: currentTab.title
            val platform = currentTab.platform
            favouritesManager.addFavourite(
                title = if (!title.isNullOrBlank()) title else platform.name,
                url = currentUrl,
                platform = platform
            )
            Toast.makeText(this, R.string.toast_favourite_added, Toast.LENGTH_SHORT).show()
        }
        updateFavouriteButtonState()
        updateDashboardFavourites()
    }

    private fun openFavourite(favourite: Favourite) {
        val platform = platformManager.getPlatformById(favourite.platformId)
            ?: platformManager.findMatchingPlatform(favourite.url)

        if (platform != null) {
            val existingTab = tabManager.tabs.find { it.platform.id == platform.id }
            if (existingTab != null) {
                switchToTab(existingTab)
                existingTab.webView.loadUrl(favourite.url)
            } else {
                openPlatformInNewTab(platform, favourite.url)
            }
        } else {
            val host = try {
                Uri.parse(favourite.url).host ?: ""
            } catch (_: Exception) {
                ""
            }
            val genericPlatform = Platform(
                id = favourite.platformId.ifBlank { "custom_" + UUID.randomUUID().toString().take(8) },
                name = favourite.platformName.ifBlank { "Web" },
                url = favourite.url,
                iconType = "globe",
                allowedDomains = if (host.isNotBlank()) listOf(host) else emptyList(),
                isCustom = true
            )
            openPlatformInNewTab(genericPlatform, favourite.url)
        }
    }

    private fun showFavouritesSheet() {
        val sheetDialog = BottomSheetDialog(this)
        val sheetBinding = LayoutFavouritesSheetBinding.inflate(layoutInflater)
        sheetDialog.setContentView(sheetBinding.root)
        sheetDialog.behavior.skipCollapsed = true
        sheetDialog.behavior.state = BottomSheetBehavior.STATE_EXPANDED

        var selectedPlatformKey: String? = null
        var isBindingChips = false

        val refreshSheet: () -> Unit = {
            selectedPlatformKey = rebuildFavouriteFilterChips(
                sheetBinding = sheetBinding,
                selectedPlatformKey = selectedPlatformKey,
                onPlatformSelected = { newKey ->
                    if (!isBindingChips) {
                        selectedPlatformKey = newKey
                        updateFavouritesSheetState(
                            sheetBinding = sheetBinding,
                            query = sheetBinding.etFavSearch.text?.toString().orEmpty(),
                            platformKey = selectedPlatformKey
                        )
                    }
                },
                setBindingState = { isBindingChips = it }
            )
            updateFavouritesSheetState(
                sheetBinding = sheetBinding,
                query = sheetBinding.etFavSearch.text?.toString().orEmpty(),
                platformKey = selectedPlatformKey
            )
        }

        val sheetAdapter = FavouriteAdapter(
            favourites = favouritesManager.getAllFavourites(),
            platformManager = platformManager,
            onFavouriteClick = { fav ->
                sheetDialog.dismiss()
                openFavourite(fav)
            },
            onFavouriteOptionsClick = { fav, anchorView ->
                showFavouriteItemOptions(fav, anchorView, onUpdated = {
                    refreshSheet()
                    updateDashboardFavourites()
                })
            }
        )

        sheetBinding.rvFavourites.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = sheetAdapter
        }

        sheetBinding.etFavSearch.doAfterTextChanged { text ->
            updateFavouritesSheetState(
                sheetBinding = sheetBinding,
                query = text?.toString().orEmpty(),
                platformKey = selectedPlatformKey
            )
        }

        sheetBinding.btnExportFavourites.setOnClickListener {
            launchExportFavourites()
        }

        sheetBinding.btnImportFavourites.setOnClickListener {
            launchImportFavourites()
        }

        sheetBinding.btnClearAllFavourites.setOnClickListener {
            if (favouritesManager.getFavouritesCount() == 0) return@setOnClickListener
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_clear_all_fav_title)
                .setMessage(R.string.dialog_clear_all_fav_msg)
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.btn_clear_all) { _, _ ->
                    favouritesManager.clearAll()
                    selectedPlatformKey = null
                    sheetBinding.etFavSearch.text?.clear()
                    refreshSheet()
                    updateDashboardFavourites()
                    updateFavouriteButtonState()
                    Toast.makeText(this, "Favourites cleared", Toast.LENGTH_SHORT).show()
                }
                .show()
        }

        activeFavouritesSheetRefresh = refreshSheet
        sheetDialog.setOnDismissListener {
            activeFavouritesSheetRefresh = null
        }

        refreshSheet()
        sheetDialog.show()
    }

    private fun createFilterChip(label: String, tagValue: String?): Chip {
        val drawable = com.google.android.material.chip.ChipDrawable.createFromAttributes(
            this,
            null,
            0,
            com.google.android.material.R.style.Widget_Material3_Chip_Filter
        )
        return Chip(this).apply {
            setChipDrawable(drawable)
            id = View.generateViewId()
            text = label
            isCheckable = true
            tag = tagValue
        }
    }

    private fun rebuildFavouriteFilterChips(
        sheetBinding: LayoutFavouritesSheetBinding,
        selectedPlatformKey: String?,
        onPlatformSelected: (String?) -> Unit,
        setBindingState: (Boolean) -> Unit
    ): String? {
        val distinct = favouritesManager.getDistinctPlatforms()
        val resolvedSelection = if (distinct.any { it.platformKey == selectedPlatformKey }) {
            selectedPlatformKey
        } else {
            null
        }

        setBindingState(true)
        try {
            val chipGroup = sheetBinding.chipGroupFavPlatform
            chipGroup.removeAllViews()

            val totalCount = favouritesManager.getFavouritesCount()
            val allChip = createFilterChip("${getString(R.string.chip_category_all)} ($totalCount)", null)
            chipGroup.addView(allChip)

            var checkedChipId = allChip.id
            for (entry in distinct) {
                val chip = createFilterChip("${entry.platformName} (${entry.count})", entry.platformKey)
                if (entry.platformKey == resolvedSelection) {
                    checkedChipId = chip.id
                }
                chipGroup.addView(chip)
            }

            chipGroup.check(checkedChipId)
            chipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
                val checkedId = checkedIds.firstOrNull()
                val selectedView = if (checkedId != null) group.findViewById<Chip>(checkedId) else null
                onPlatformSelected(selectedView?.tag as? String)
            }
        } finally {
            setBindingState(false)
        }
        return resolvedSelection
    }

    private fun updateFavouritesSheetState(
        sheetBinding: LayoutFavouritesSheetBinding,
        query: String = "",
        platformKey: String? = null
    ) {
        val allList = favouritesManager.getAllFavourites()
        val filtered = FavouritesManager.filterFavourites(allList, query, platformKey)
        (sheetBinding.rvFavourites.adapter as? FavouriteAdapter)?.updateFavourites(filtered)

        val hasAny = allList.isNotEmpty()
        sheetBinding.tilFavSearch.visibility = if (hasAny) View.VISIBLE else View.GONE
        sheetBinding.scrollFavFilters.visibility = if (hasAny) View.VISIBLE else View.GONE
        sheetBinding.btnClearAllFavourites.visibility = if (hasAny) View.VISIBLE else View.GONE
        sheetBinding.btnExportFavourites.isEnabled = hasAny

        if (!hasAny) {
            sheetBinding.tvEmptyFavTitle.setText(R.string.empty_favourites_title)
            sheetBinding.tvEmptyFavDesc.setText(R.string.empty_favourites_desc)
            sheetBinding.layoutEmptyFavourites.visibility = View.VISIBLE
            sheetBinding.rvFavourites.visibility = View.GONE
        } else if (filtered.isEmpty()) {
            sheetBinding.tvEmptyFavTitle.setText(R.string.empty_favourites_filtered_title)
            sheetBinding.tvEmptyFavDesc.setText(R.string.empty_favourites_filtered_desc)
            sheetBinding.layoutEmptyFavourites.visibility = View.VISIBLE
            sheetBinding.rvFavourites.visibility = View.GONE
        } else {
            sheetBinding.layoutEmptyFavourites.visibility = View.GONE
            sheetBinding.rvFavourites.visibility = View.VISIBLE
        }
    }

    private fun showFavouriteItemOptions(
        favourite: Favourite,
        anchorView: View,
        onUpdated: () -> Unit
    ) {
        val popup = PopupMenu(this, anchorView)
        popup.menuInflater.inflate(R.menu.menu_favourite_item, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_fav_open -> {
                    openFavourite(favourite)
                    true
                }
                R.id.action_fav_copy_link -> {
                    ClipboardHelper.copyText(this, "Clean Link", favourite.url, platformManager.isClipboardProtectionEnabled())
                    Toast.makeText(this, R.string.toast_clean_link_copied, Toast.LENGTH_SHORT).show()
                    true
                }
                R.id.action_fav_share -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, favourite.url)
                        if (favourite.title.isNotBlank()) {
                            putExtra(Intent.EXTRA_SUBJECT, favourite.title)
                        }
                    }
                    startActivity(Intent.createChooser(shareIntent, getString(R.string.share_link_chooser_title)))
                    true
                }
                R.id.action_fav_edit_title -> {
                    showEditFavouriteDialog(favourite) {
                        onUpdated()
                    }
                    true
                }
                R.id.action_fav_delete -> {
                    favouritesManager.removeFavourite(favourite.id)
                    Toast.makeText(this, R.string.toast_favourite_removed, Toast.LENGTH_SHORT).show()
                    onUpdated()
                    updateFavouriteButtonState()
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun showEditFavouriteDialog(
        favourite: Favourite,
        onSaved: (() -> Unit)? = null
    ) {
        val dialogBinding = DialogEditFavouriteBinding.inflate(layoutInflater)
        dialogBinding.etFavTitle.setText(favourite.title)
        dialogBinding.tvFavUrlPreview.text = favourite.url

        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.dialog_edit_fav_title)
            .setView(dialogBinding.root)
            .setNegativeButton(R.string.btn_cancel, null)
            .setPositiveButton(R.string.btn_save) { _, _ ->
                val newTitle = dialogBinding.etFavTitle.text?.toString()?.trim().orEmpty()
                if (newTitle.isNotBlank()) {
                    favouritesManager.updateTitle(favourite.id, newTitle)
                    Toast.makeText(this, R.string.toast_favourite_updated, Toast.LENGTH_SHORT).show()
                    onSaved?.invoke()
                }
            }
            .show()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (isFullScreenMode || customView != null) {
            binding.cardFullScreenControls.translationX = 0f
            binding.cardFullScreenControls.translationY = 0f
        }
    }

    override fun onResume() {
        super.onResume()
        if (platformManager.isBiometricLockEnabled() && isVaultLocked) {
            checkVaultLock()
        }
        AppShortcutHelper.updateDynamicShortcuts(this, platformManager.getAllPlatforms())
        tabManager.activeTab?.webView?.onResume()
        CookieManager.getInstance().flush()
    }

    override fun onStop() {
        super.onStop()
        if (platformManager.isBiometricLockEnabled()) {
            isVaultLocked = true
        }
    }

    override fun onPause() {
        super.onPause()
        if (!platformManager.isBackgroundAudioEnabled()) {
            tabManager.activeTab?.webView?.onPause()
        }
        CookieManager.getInstance().flush()
    }

    private fun updateClipboardProtectionListener(enabled: Boolean) {
        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        clipboardListener?.let {
            clipboard.removePrimaryClipChangedListener(it)
            clipboardListener = null
        }
        if (enabled) {
            val listener = ClipboardManager.OnPrimaryClipChangedListener {
                if (hasWindowFocus()) {
                    ClipboardHelper.handleExternalPrimaryClipChange(applicationContext)
                }
            }
            clipboardListener = listener
            clipboard.addPrimaryClipChangedListener(listener)
        } else {
            ClipboardHelper.cancelPendingClear()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        updateClipboardProtectionListener(false)
        tabManager.closeAllTabs()
        CookieManager.getInstance().flush()
    }
}
