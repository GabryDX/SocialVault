# VaultBrowse 🛡️

[![License](https://img.shields.io/badge/License-Apache%202.0%20%2F%20GPL%203.0-blue.svg)](LICENSE)
[![FOSS Audit](https://img.shields.io/badge/FOSS%20Audit-100%25%20Compliant-brightgreen.svg)](docs/FOSS_AUDIT.md)
[![Security Audit](https://img.shields.io/badge/Security%20Audit-Hardened%20(111%2F111%20Tests)-blue.svg)](docs/SECURITY_AUDIT.md)
[![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg?style=flat)](https://android-arsenal.com/api?level=24)

An open-source, privacy-first multi-platform vault and sandboxed web wrapper for Android — isolating social media, e-commerce marketplaces, and custom web apps.

---

## 📖 About

Native mobile applications often collect extensive device telemetry, access contacts and clipboard history, track location in the background, and persist unique hardware identifiers across sessions.

**VaultBrowse** isolates web applications inside a hardened, sandboxed web environment. It allows you to switch seamlessly between social networks, marketplaces, and custom web portals without installing bloated, invasive native apps or leaking tracking data across accounts.

---

## ✨ Features

### 🛍️ Multi-Platform Support & Preset Catalog
VaultBrowse starts with a clean slate by default, allowing you to curate only the services you use from a built-in catalog or add any custom website:
- **Social & Communities**:
  - Facebook
  - Instagram
  - TikTok
  - Reddit
  - X (Twitter)
  - Pinterest
  - LinkedIn
  - Threads
  - Bluesky
  - Mastodon
- **Video & Media**:
  - YouTube
  - Twitch
- **E-Commerce & Marketplaces**:
  - Amazon
  - Vinted
  - Wallapop
  - AliExpress
  - eBay
  - Zalando
  - ASOS
- **Custom Platforms**: Add any website or web application with a simple URL and custom name, managed with persistent local storage.
- **App Catalog Browser**: Fast bottom sheet catalog with instant search, category filtering, and visual "Added" badges.

### ⚙️ Unified Settings Dashboard
A centralized, Material 3 settings sheet organizes all customization and privacy toggles into five clean categories:
- **Appearance & Browsing**: Web Dark Mode, Desktop Site default preference, and Full Screen mode.
- **Privacy & Security**: Tracker Blocker, URL Polishing, Metadata Stripping, Secure Screen (`FLAG_SECURE`), Third-Party Cookies, Auto-Dismiss Cookie Banners, WebRTC IP Leak Shield, Clipboard Auto-Clear & Sensitive Mode, Biometric Vault Lock, Auto-Wipe on Tab Close, Confirm External Links, and Custom Tracker Blocklist editor.
- **Performance & Storage**: Background Tab Sleeping, Chromium Engine Pre-warming, Automatic Cache Hygiene, manual Clear All Platform Caches, and nuclear Wipe All Data.
- **Media Downloader**: Configurable Cobalt API instance URL (defaulting to `https://cobalt.tools`) with quick Reset Default and validation.
- **About VaultBrowse**: App version, license, and sandboxed architecture details.

### 🎨 Enhanced User Experience (UX) & Content Comfort
- **Distraction-Free Reader Mode**: Dedicated reader mode accessible from the 3-dot menu. Strips ads, navigation, banners, styles, and comments, presenting clean article typography with selectable themes (Light, Warm Sepia, and Dark), real-time font size adjustments (`A-` / `A+`), and clean link sharing.
- **Text Zoom & Web Font Scaling**: Granular text zoom slider (50% to 200%) in Settings for comfortable readability across mobile and desktop sites.
- **Auto-Dismiss Cookie Banners**: Automatically blocks and hides invasive cookie consent popups and dark-pattern overlays (OneTrust, Quantcast, TrustArc, Didomi, Cookiebot, etc.) without granting consent.
- **Background Audio Playback**: Dedicated media setting to keep podcasts, background audio, and video streams playing seamlessly when locking your screen or switching between applications.
- **Pull-to-Refresh & Haptic Polish**: Integrated pull-to-refresh with subtle, tactile haptic feedback (`HapticFeedbackConstants.CONFIRM`) and platform-themed accent spinners.
- **Bottom Bar Swipe Tab Switching**: Natural horizontal swipe gestures across the bottom navigation bar to effortlessly switch between adjacent tabs with haptic feedback.
- **Material You Dynamic Theming**: Adaptive color theming on Android 12+ (API 31+) via `DynamicColors`, harmonizing app surfaces with your system wallpaper palette.
- **Platform Accent Color Coding**: Per-platform brand accent colors dynamically tint progress bars, pull-to-refresh spinners, and tab switcher borders.
- **Launcher Dynamic Shortcuts**: Quick-access app shortcuts on your Android home screen launcher to open an ephemeral Burner Tab or jump straight into your top vault platforms.
- **Clean Link QR Code Sharing**: Self-contained, zero-dependency QR code generator that produces high-contrast QR codes of polished URLs for instant, private cross-device camera scanning.
- **Web Dark Mode**: Algorithmic darkening for modern Android (API 33+) via `WebViewFeature.ALGORITHMIC_DARKENING` and Force Dark fallback, providing eye comfort across all websites.
- **Pinch-to-Zoom Controls**: Smooth, native multi-touch zoom enabled across all web containers (`builtInZoomControls = true`) with clean UI display controls.
- **Desktop Site Mode**: Per-tab desktop user agent toggle available in the top menu, alongside a global default setting for users who prefer full desktop layouts.
- **Find in Page**: Floating search card featuring real-time query matching, match index counter (`current / total`), forward/backward navigation arrows, and keyboard auto-handling.
- **Quick Scroll-to-Top**: Tapping the top header title smoothly animates the active web view back to the top of the page.

### 🔒 Strict Privacy Sandboxing & Container Segregation
- **Chromium Multi-Profile Isolation**: On Android 8.0+ / Chromium 88+, VaultBrowse leverages `WebViewFeature.MULTI_PROFILE` to assign dedicated, hermetic profile containers (`ProfileStore`) to each platform. Cookies, LocalStorage (LevelDB), IndexedDB, Service Workers, and HTTP caches are physically separated between platforms, preventing cross-site session leaking or tracking across tabs.
- **Ephemeral Burner Incognito Tabs**: Open any platform, custom website, or pasted link as an Ephemeral Burner Tab (`sv_profile_burner_<uuid>`). Upon closing the tab, the profile container, cookies, and local storage are **permanently shredded from disk**. Residual or interrupted burner sessions are automatically purged on next startup.
- **External Link Confirmation & Browser Disambiguation**: Whenever a link leads outside a platform's allowed sandbox or via "Open in External Browser" from the menu, VaultBrowse displays an interactive bottom sheet with options to open the link in your **Standard Browser**, an **Incognito / Private Browser** (broadly supporting Chromium, Firefox, and Samsung private browsing flags, as well as installed privacy engines like DuckDuckGo and Firefox Focus), or inside an isolated **VaultBrowse Burner Tab** that self-destructs upon closing. Configurable via settings.
- **Biometric Vault Lock**: Optional app-level authentication leveraging Android's system `KeyguardManager` (Biometric fingerprint/face or device PIN/pattern fallback). Protects the vault whenever the app is backgrounded or launched, requiring **zero dangerous runtime permissions**!
- **Live Privacy Shield & Real-Time Tracker Counter**: In-flight network request drops increment a real-time blocked counter shown in the subtitle badge (`🛡️ X blocked`). Tapping the badge opens a dedicated Privacy Shield sheet displaying every blocked tracker domain with one-tap access to customize block rules.
- **Custom Tracker Blocklist**: Define and persist custom tracker domain rules that are instantly integrated into the real-time interception engine.
- **Auto-Wipe on Tab Close**: Optional toggle that automatically triggers surgical data wiping (cookies, Web SQL, LocalStorage, IndexedDB, and Cache) for a platform whenever its tab is closed.
- **Safe Browsing Threat Interception**: Direct implementation of `onSafeBrowsingHit` with `backToSafety(true)` across all WebViews, automatically dropping navigation to malware, phishing, and deceptive sites.
- **Engine-Level Autofill & Geolocation Denial**: Explicitly disables form autofill caching (`saveFormData = false`) and engine-level geolocation (`setGeolocationEnabled(false)`).
- **Automatic Pre-Flight HTTPS Upgrading**: Enforces HTTPS upgrades across URL ingestion and in-container navigation, rewriting insecure `http://` schemes before opening connections.
- **Real-Time Tracker & Telemetry Blocking (`TrackerBlocker`)**: In-flight network request interception dropping cross-site ad networks, behavioral trackers, and telemetry beacons (Google Analytics/Ads, Meta Pixel cross-site, TikTok Analytics, Criteo, Taboola, Outbrain, Hotjar, Clarity, AppsFlyer, Adjust, etc.) returning empty responses. Toggleable via dashboard and settings.
- **Global Privacy Control (GPC) & Do Not Track (DNT)**: Automatically injects `navigator.globalPrivacyControl = true` and `navigator.doNotTrack = '1'` into DOM environments to signal strict data protection preferences to web servers.
- **Screen & App Switcher Privacy (`FLAG_SECURE`)**: Protects against shoulder surfing, screen capture, and prevents leaks in Android's recent apps switcher / task thumbnail previews. Toggleable via dashboard menu and settings.
- **Unconditional Hardware Sensor & Permission Denial**: Unconditionally rejects web geolocation requests (`onGeolocationPermissionsShowPrompt`) and denies camera, microphone, and sensor access requests (`onPermissionRequest`). DOM sensor APIs (`DeviceOrientationEvent`, `DeviceMotionEvent`, `Accelerometer`, `Gyroscope`) are neutralized to prevent motion fingerprinting and side-channel telemetry. Zero dangerous permissions declared.
- **Deep Link & App Scheme Interception**: Automatically extracts embedded web destination URLs from proprietary deep links (e.g. `aliexpress://goto?url=...` or intent fallback URLs) while safely consuming application schemes, completely eliminating Chromium `net::ERR_UNKNOWN_URL_SCHEME` errors.
- **Automatic EXIF Metadata Scrubbing**: Strips GPS coordinates, device identifiers, timestamps, and camera metadata from photos before uploading. Orientation is normalized so photos remain upright.
- **Whitelisted Domain Isolation & Customization**: Strict per-platform domain perimeters. Manage or extend allowed hostnames directly from each platform's settings. External links are safely routed to your system browser.
- **WebView Crash Resilience**: Full implementation of `onRenderProcessGone` across both main tabs and modal downloaders, preventing app termination in the event of renderer crashes.
- **Zero Cleartext Traffic**: Cleartext HTTP traffic completely blocked (`android:usesCleartextTraffic="false"`).
- **Anti-Backup Protection**: Cloud backups and ADB device extraction disabled.

### 🔖 Private Favourites (Anti-Profiling Bookmarks)
- **Local Anti-Profiling Storage**: Save links, articles, or products directly inside VaultBrowse without saving them on the remote platform—bypassing recommendation algorithms that profile user interests.
- **Search & Platform Filter Chips**: Search saved bookmarks by keyword or filter by platform with dynamic chip selectors.
- **Zero-Permission SAF Backup (Export & Import)**: Backup and restore your bookmarks to/from standard `.json` files using Android's Storage Access Framework (`CreateDocument` / `OpenDocument`). Offers **Merge** and **Replace All** modes with a 5MB memory guard and strict URL scheme validation (`http://` and `https://` only) to protect against Stored XSS.

### 🧹 Pre-Execution URL Polishing (Tracking & Telemetry Stripping)
- **Automatic Link Cleaning**: Incoming links (from messaging apps, system share sheets, or pasted in-app) are automatically sanitized before opening.
- **Social Media Tokens**: Strips `igsh` on Instagram, `_t`/`_r`/`sender_device` on TikTok, `si` on YouTube, `s`/`t` on X, `mibextid`/`fbclid` on Facebook, and more.
- **E-Commerce & Affiliate Tokens**: Strips `tag`, `ref`, `qid`, `sr` on Amazon; `mkcid`, `mkevt`, `_trkparms` on eBay; `aff_*`, `pdp_npi` on AliExpress; `wmc`, `opc` on Zalando; `affid`, `channelref` on ASOS.
- **Preserves Functional Parameters**: Safely protects video IDs (`v`), search queries (`k`, `q`, `_nkw`), product variants (`psc`), and pagination (`page`).
- **Outgoing Clean Link Sharing**: Share clean URLs stripped of tracking tokens directly with external apps.
- **In-App "Open Link"**: Quick-paste dialog with clipboard auto-detection and automatic link polishing.

### ⚡ Advanced Performance & Memory Management
- **Background Tab Sleeping & Freezing**: Inactive tabs unload dormant DOMs and Chromium render resources while preserving URL and session state, cutting background memory footprint from hundreds of megabytes to under 1MB. Sleeping tabs display a `💤 Sleeping` badge in the tab switcher and wake up instantly when selected.
- **System Memory Trim Integration**: Hooks into Android's `onTrimMemory` to automatically freeze inactive background tabs when device RAM is low.
- **Engine Pre-warming & Asynchronous DNS Pre-resolution**: Warms up WebView provider components in the background on startup and resolves DNS queries ahead of time for the user's active platform origins.
- **Automatic Background Cache Hygiene**: Prunes stale HTTP cache files older than 7 days on startup without clearing authenticated session cookies.
- **Flicker-Free DiffUtil Adapters**: Efficient RecyclerView updates across platform lists, preset catalogs, favourites, and tabs.
- **In-Memory Host Resolution Cache**: Thread-safe `LruCache(256)` prevents repeated URI parsing and allocation spikes during navigation.
- **Zero Full-Screen GPU Overdraw**: Flattened view hierarchies and window background optimization for smooth rendering.
- **Gesture & 3-Button Navigation Insets**: Proper edge-to-edge window inset handling ensuring seamless scrolling without empty gaps on 3-button or gesture navigation.

### 📥 Rich Media, Video Extraction & Downloads
- **In-App Cobalt Downloader (`cobalt.tools`)**: Integrated privacy-friendly bottom sheet to download media without leaving VaultBrowse or redirecting to an external browser.
- **Native YouTube Video Extraction**: Direct extraction powered by `NewPipeExtractor` with quality and format selection dialog.
- **Native X (Twitter) Video Extraction**: Direct MP4 video stream extraction via syndication API with resolution selection dialog.
- **Download Images from Page & Bulk Carousel Download**: Dedicated menu action that scans posts and carousel albums, parses high-resolution candidates, and presents a multi-selection bottom sheet for downloading single images or all photos in bulk.
- **Overlay-Penetrating Long-Press**: Long-press photos or media to save them directly to your `Download/` folder, penetrating click-blocking overlays.
- **Safe Filename Resolution**: Automatic filename sanitization (`DownloadHelper`) preventing path traversal attacks (`../`) and inferring accurate MIME types.
- **Adaptive Fullscreen Video & Stories Orientation**: HTML5 video playback and stories adapt orientation intelligently: vertical-first platforms remain vertical in portrait, while landscape platforms rotate to landscape.

---

## 🚀 Building from Source

### Prerequisites
- JDK 17 or higher (tested with JDK 21)
- Android SDK (API 37)

### Build Commands
```bash
# Debug APK:
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/VaultBrowse-v1.0-debug.apk

# Release APK:
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/VaultBrowse-v1.0.apk

# Run unit tests (111 tests across 15 suites) and lint:
./gradlew check lint
```

---

## 🛡️ Security, Privacy & Transparency

VaultBrowse is committed to transparency, verifiable privacy, and user trust:
- **[Security Policy](SECURITY.md)**: Vulnerability reporting procedures, supported versions, and responsible disclosure guidelines.
- **[Security & Privacy Audit](docs/SECURITY_AUDIT.md)**: OWASP Mobile Application Security Verification Standard (MASVS v2.0) audit covering WebView multi-profile sandboxing, real-time tracker blocking, GPC/DNT injection, `FLAG_SECURE` screen privacy, SAF backup hardening, intent sanitization, least privilege permissions, and data extraction protection.
- **[FOSS Compliance Audit](docs/FOSS_AUDIT.md)**: Independent repository inclusion audit covering dependencies, licensing (Free Software / GPLv3-compatible Apache 2.0), zero binary blobs, and zero telemetry trackers.

---

## APK Verification

To verify the authenticity and integrity of VaultBrowse APKs, you can use [AppVerifier](https://github.com/soupslurpr/AppVerifier).

- **Package Name:** `com.heronikostudios.vaultbrowse`
- **SHA-256 Key:**  
  ```
  36:D6:9B:D7:8C:8A:44:90:C2:BC:3F:53:29:6A:BD:68:88:7E:2A:50:AD:9B:9D:A1:C3:6C:CC:D6:4E:96:AF:01
  ```

---

## 📄 License

VaultBrowse source code is licensed under the **Apache License 2.0** - see the [LICENSE](LICENSE) file for details.  
Compiled distribution binaries incorporating `NewPipeExtractor` are distributed under the terms of the **GNU General Public License v3.0 or later (GPL-3.0-or-later)**.
