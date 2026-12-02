# AGENTS.md — VaultBrowse

Guidelines and architectural reference for AI coding agents working on **VaultBrowse** (`com.heronikostudios.vaultbrowse`).

---

## 1. Project Overview

**VaultBrowse** is a 100% Free and Open Source (FOSS) Android privacy-first vault browser (Apache 2.0 client source; GPL-3.0-or-later combined binaries due to `NewPipeExtractor`). It isolates social networks, e-commerce marketplaces, media portals, and custom web apps inside separate Chromium Multi-Profile containers (`ProfileStore`) and ephemeral Burner tabs.

- **Package / Application ID:** `com.heronikostudios.vaultbrowse`
- **Min / Target SDK:** API 24 (Android 7.0) / current target in `app/build.gradle`
- **Language:** Kotlin (ViewBinding, Material 3, AndroidX WebKit)

---

## 2. Build, Test & Lint Commands

Run from the repository root:

```bash
# Run unit tests (111 tests across 15 suites) and Android lint
./gradlew testDebugUnitTest lintDebug --no-daemon

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease
```

Always run `./gradlew testDebugUnitTest lintDebug --no-daemon` after code changes and confirm **0 lint errors** and **all unit tests passing** before committing.

---

## 3. Repository Structure (`app/src/main/java/com/heronikostudios/vaultbrowse/`)

| Component | Responsibility |
| :--- | :--- |
| `MainActivity.kt` | Single-activity UI, WebView lifecycle, `shouldOverrideUrlLoading`, `shouldInterceptRequest`, DOM privacy/zoom scripts, bottom sheets, Reader Mode, Find in Page |
| `Platform.kt` / `PlatformManager.kt` | Platform models, preset catalog, domain perimeter matching (`isDomainAllowed`), `SharedPreferences` (`vault_browse_platforms`) |
| `PlatformStorageManager.kt` | Chromium `ProfileStore` container isolation, ephemeral burner profile creation/deferred deletion, per-platform data/cache wipes |
| `Tab.kt` / `TabManager.kt` / `TabAdapter.kt` | Multi-tab state, thread-safe `ConcurrentHashMap<WebView, Tab>` lookup (`findTabByWebView`), background tab sleeping, immutable tab list snapshots |
| `TrackerBlocker.kt` | In-flight network tracker/beacon blocking + user custom blocklist |
| `UrlPolisher.kt` | Tracking parameter stripping before loading, sharing, or bookmarking |
| `DeepLinkHelper.kt` | Extracts embedded HTTP/HTTPS URLs from proprietary deep links (`aliexpress://`, `intent://`, etc.) |
| `ExternalBrowserHelper.kt` | Standard vs. Incognito/Private external browser intent builders |
| `DownloadHelper.kt` | `DownloadManager` integration, filename/path-traversal sanitization, DASH video+audio muxing (`MediaExtractor` + `MediaMuxer`), video keyframe extraction (`MediaMetadataRetriever`) |
| `ImageExtractorHelper.kt` | JS/React Fiber/Performance Timing media extraction for posts, carousels, and Stories |
| `YouTubeStreamHelper.kt` / `TwitterStreamHelper.kt` | Direct stream extraction helpers |
| `MetadataStripper.kt` | Strips EXIF/XMP/IPTC metadata via `androidx.exifinterface.media.ExifInterface` before upload |
| `ClipboardHelper.kt` | Optional sensitive-flagging (`EXTRA_IS_SENSITIVE`, API 33+) and 60s clipboard auto-clear |
| `FavouritesManager.kt` / `Favourite.kt` | Local anti-profiling bookmarks (`vault_browse_favourites`) + zero-permission SAF JSON import/export |
| `QrCodeGenerator.kt` / `AppShortcutHelper.kt` | Zero-dependency QR code generation and launcher dynamic shortcuts |

---

## 4. Non-Negotiable Security & FOSS Invariants

1. **100% FOSS Compliance:** Never introduce proprietary SDKs, closed-source binaries (`.jar`/`.aar`/`.so`), or analytics/crash-reporting libraries. Update `docs/FOSS_AUDIT.md` if any dependency changes.
2. **Zero Dangerous Permissions:** `AndroidManifest.xml` must declare **only** `android.permission.INTERNET`. Never add storage, camera, microphone, location, contacts, or `USE_BIOMETRIC` permissions (use SAF and `KeyguardManager` instead).
3. **WebView Hardening:**
   - Never add `@JavascriptInterface` bridges.
   - Keep `allowFileAccess = false`, `allowContentAccess = false`, `setGeolocationEnabled(false)`, `MIXED_CONTENT_NEVER_ALLOW`, and `android:usesCleartextTraffic="false"`.
   - Block `file:`, `content:`, `javascript:`, and `data:` in `shouldOverrideUrlLoading` before handling `about:`/`blob:` or non-gesture `https` subframes.
   - Always return `true` for unhandled custom app schemes so WebView never triggers `net::ERR_UNKNOWN_URL_SCHEME`.
4. **Thread Safety & Hot Paths:**
   - `shouldInterceptRequest` runs on a WebView IO thread: use `tabManager.findTabByWebView(view)` (never allocate/iterate UI-thread lists unsafely).
   - Keep `Regex` patterns and `OkHttpClient` instances as shared `private val` constants/singletons.
5. **Privacy Defaults & Sensitive Data:**
   - Never commit local machine paths, personal usernames, or signing keys/secrets.
   - Respect user-facing privacy defaults (e.g., `Auto-Dismiss Cookie Banners` defaults to `false`; `Block WebRTC IP Leaks` defaults to `true`; `Clipboard Auto-Clear & Sensitive Mode` defaults to `false`).

---

## 5. Git & Documentation Conventions

- Keep commits focused and separated by feature/fix using Conventional Commits (`feat(...)`, `fix(...)`, `perf(...)`, `security(...)`, `docs(...)`, `refactor(...)`).
- When adding or modifying unit tests, security controls, or dependencies, keep `README.md`, `docs/SECURITY_AUDIT.md`, and `docs/FOSS_AUDIT.md` in sync.
