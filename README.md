# SocialVault 🛡️

[![License](https://img.shields.io/badge/License-Apache%202.0%20%2F%20GPL%203.0-blue.svg)](LICENSE)
[![FOSS Audit](https://img.shields.io/badge/FOSS%20Audit-100%25%20Compliant-brightgreen.svg)](docs/FOSS_AUDIT.md)
[![Security Audit](https://img.shields.io/badge/Security%20Audit-Hardened%20(93%2F93%20Tests)-blue.svg)](docs/SECURITY_AUDIT.md)
[![API](https://img.shields.io/badge/API-24%2B-brightgreen.svg?style=flat)](https://android-arsenal.com/api?level=24)

An open-source, privacy-first multi-platform vault and sandboxed web wrapper for Android — isolating social media, e-commerce marketplaces, and custom web apps.

---

## 📖 About

Native mobile applications often collect extensive device telemetry, access contacts and clipboard history, track location in the background, and persist unique hardware identifiers across sessions.

**SocialVault** isolates web applications inside a hardened, sandboxed web environment. It allows you to switch seamlessly between social networks, marketplaces, and custom web portals without installing bloated, invasive native apps or leaking tracking data across accounts.

---

## ✨ Features

### 🛍️ Multi-Platform Support & Preset Catalog
SocialVault starts with a clean slate by default, allowing you to curate only the services you use from a built-in catalog or add any custom website:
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

### 🔒 Strict Privacy Sandboxing & Container Segregation
- **Chromium Multi-Profile Isolation**: On Android 8.0+ / Chromium 88+, SocialVault leverages `WebViewFeature.MULTI_PROFILE` to assign dedicated, hermetic profile containers (`ProfileStore`) to each platform. Cookies, LocalStorage (LevelDB), IndexedDB, Service Workers, and HTTP caches are physically separated between platforms, preventing cross-site session leaking or tracking across tabs.
- **Ephemeral Burner Incognito Tabs**: Open any platform, custom website, or pasted link as an Ephemeral Burner Tab (`sv_profile_burner_<uuid>`). Upon closing the tab, the profile container, cookies, and local storage are **permanently shredded from disk**. Residual or interrupted burner sessions are automatically purged on next startup.
- **Safe Browsing Threat Interception**: Direct implementation of `onSafeBrowsingHit` with `backToSafety(true)` across all WebViews, automatically dropping navigation to malware, phishing, and deceptive sites.
- **Engine-Level Autofill & Geolocation Denial**: Explicitly disables form autofill caching (`saveFormData = false`) and engine-level geolocation (`setGeolocationEnabled(false)`).
- **Automatic Pre-Flight HTTPS Upgrading**: Enforces HTTPS upgrades across URL ingestion and in-container navigation, rewriting insecure `http://` schemes before opening connections.
- **Real-Time Tracker & Telemetry Blocking (`TrackerBlocker`)**: In-flight network request interception dropping cross-site ad networks, behavioral trackers, and telemetry beacons (Google Analytics/Ads, Meta Pixel cross-site, TikTok Analytics, Criteo, Taboola, Outbrain, Hotjar, Clarity, AppsFlyer, Adjust, etc.) returning empty responses. Toggleable via dashboard menu.
- **Global Privacy Control (GPC) & Do Not Track (DNT)**: Automatically injects `navigator.globalPrivacyControl = true` and `navigator.doNotTrack = '1'` into DOM environments to signal strict data protection preferences to web servers.
- **Screen & App Switcher Privacy (`FLAG_SECURE`)**: Protects against shoulder surfing, screen capture, and prevents leaks in Android's recent apps switcher / task thumbnail previews. Toggleable via dashboard menu.
- **Unconditional Hardware Sensor & Permission Denial**: Unconditionally rejects web geolocation requests (`onGeolocationPermissionsShowPrompt`) and denies camera, microphone, and sensor access requests (`onPermissionRequest`). Zero dangerous permissions declared.
- **Automatic EXIF Metadata Scrubbing**: Strips GPS coordinates, device identifiers, timestamps, and camera metadata from photos before uploading. Orientation is normalized so photos remain upright.
- **Whitelisted Domain Isolation & Customization**: Strict per-platform domain perimeters. Manage or extend allowed hostnames directly from each platform's settings. External links are safely routed to your system browser.
- **WebView Crash Resilience**: Full implementation of `onRenderProcessGone` across both main tabs and modal downloaders, preventing app termination in the event of renderer crashes.
- **Zero Cleartext Traffic**: Cleartext HTTP traffic completely blocked (`android:usesCleartextTraffic="false"`).
- **Anti-Backup Protection**: Cloud backups and ADB device extraction disabled.

### 🔖 Private Favourites (Anti-Profiling Bookmarks)
- **Local Anti-Profiling Storage**: Save links, articles, or products directly inside SocialVault without saving them on the remote platform—bypassing recommendation algorithms that profile user interests.
- **Search & Platform Filter Chips**: Search saved bookmarks by keyword or filter by platform with dynamic chip selectors.
- **Zero-Permission SAF Backup (Export & Import)**: Backup and restore your bookmarks to/from standard `.json` files using Android's Storage Access Framework (`CreateDocument` / `OpenDocument`). Offers **Merge** and **Replace All** modes with a 5MB memory guard and strict URL scheme validation (`http://` and `https://` only) to protect against Stored XSS.

### 🧹 Pre-Execution URL Polishing (Tracking & Telemetry Stripping)
- **Automatic Link Cleaning**: Incoming links (from messaging apps, system share sheets, or pasted in-app) are automatically sanitized before opening.
- **Social Media Tokens**: Strips `igsh` on Instagram, `_t`/`_r`/`sender_device` on TikTok, `si` on YouTube, `s`/`t` on X, `mibextid`/`fbclid` on Facebook, and more.
- **E-Commerce & Affiliate Tokens**: Strips `tag`, `ref`, `qid`, `sr` on Amazon; `mkcid`, `mkevt`, `_trkparms` on eBay; `aff_*`, `pdp_npi` on AliExpress; `wmc`, `opc` on Zalando; `affid`, `channelref` on ASOS.
- **Preserves Functional Parameters**: Safely protects video IDs (`v`), search queries (`k`, `q`, `_nkw`), product variants (`psc`), and pagination (`page`).
- **Outgoing Clean Link Sharing**: Share clean URLs stripped of tracking tokens directly with external apps.
- **In-App "Open Link"**: Quick-paste dialog with clipboard auto-detection and automatic link polishing.

### ⚡ Performance & UI Polish
- **Flicker-Free DiffUtil Adapters**: Efficient RecyclerView updates across platform lists, preset catalogs, favourites, and tabs.
- **In-Memory Host Resolution Cache**: Thread-safe `LruCache(256)` prevents repeated URI parsing and allocation spikes during navigation.
- **Zero Full-Screen GPU Overdraw**: Flattened view hierarchies and window background optimization for smooth rendering.
- **Gesture & 3-Button Navigation Insets**: Proper edge-to-edge window inset handling ensuring seamless scrolling without empty gaps on 3-button or gesture navigation.

### 📥 Rich Media, Video Extraction & Downloads
- **In-App Cobalt Downloader (`cobalt.tools`)**: Integrated privacy-friendly bottom sheet to download media without leaving SocialVault or redirecting to an external browser.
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
# Output: app/build/outputs/apk/debug/SocialVault-v1.0-debug.apk

# Release APK:
./gradlew assembleRelease
# Output: app/build/outputs/apk/release/SocialVault-v1.0.apk

# Run unit tests (93 tests across 11 suites) and lint:
./gradlew check lint
```

---

## 🛡️ Security, Privacy & Transparency

SocialVault is committed to transparency, verifiable privacy, and user trust:
- **[Security Policy](SECURITY.md)**: Vulnerability reporting procedures, supported versions, and responsible disclosure guidelines.
- **[Security & Privacy Audit](docs/SECURITY_AUDIT.md)**: OWASP Mobile Application Security Verification Standard (MASVS v2.0) audit covering WebView multi-profile sandboxing, real-time tracker blocking, GPC/DNT injection, `FLAG_SECURE` screen privacy, SAF backup hardening, intent sanitization, least privilege permissions, and data extraction protection.
- **[FOSS Compliance Audit](docs/FOSS_AUDIT.md)**: Independent repository inclusion audit covering dependencies, licensing (Free Software / GPLv3-compatible Apache 2.0), zero binary blobs, and zero telemetry trackers.

---

## APK Verification

To verify the authenticity and integrity of SocialVault APKs, you can use [AppVerifier](https://github.com/soupslurpr/AppVerifier).

- **Package Name:** `com.heronikostudios.socialvault`
- **SHA-256 Key:**  
  ```
  36:D6:9B:D7:8C:8A:44:90:C2:BC:3F:53:29:6A:BD:68:88:7E:2A:50:AD:9B:9D:A1:C3:6C:CC:D6:4E:96:AF:01
  ```

---

## 📄 License

SocialVault source code is licensed under the **Apache License 2.0** - see the [LICENSE](LICENSE) file for details.  
Compiled distribution binaries incorporating `NewPipeExtractor` are distributed under the terms of the **GNU General Public License v3.0 or later (GPL-3.0-or-later)**.
