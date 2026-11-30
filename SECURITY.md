# Security Policy

The SocialVault project takes the privacy and security of users seriously. SocialVault is an open-source, hardened web vault and sandboxed wrapper designed to isolate platform access, prevent cross-site tracking, strip metadata, and protect user data across social networks and e-commerce marketplaces.

---

## Supported Versions

Only the latest release versions receive security patches and updates. We recommend always running the latest version available on GitHub Releases.

| Version | Supported |
| :--- | :--- |
| `1.1.x` | :white_check_mark: |
| `1.0.x` | :white_check_mark: |
| `< 1.0.0` | :x: |

---

## Reporting a Vulnerability

If you discover a security vulnerability, sandbox escape, tracker leakage, or credential exposure issue in SocialVault, please report it responsibly so that a fix can be developed and released before details are publicly disclosed.

### Preferred Reporting Method

- **GitHub Private Vulnerability Reporting:**  
  Please report vulnerabilities via GitHub's [Private Vulnerability Reporting](https://github.com/GabryDX/SocialVault/security/advisories/new). This ensures the report is shared only with project maintainers in an encrypted, confidential workspace.

### Alternative Contact

If you cannot submit a report through GitHub Advisories, you may contact the maintainer directly via email:
- **Email:** `gabrydx@hotmail.com`
- **Subject:** `[SECURITY] SocialVault Vulnerability Report`

### What to Include in Your Report

To help us investigate and reproduce the issue quickly, please include:
1. **Description:** A detailed explanation of the vulnerability and its potential privacy/security impact.
2. **Steps to Reproduce / PoC:** Clear, step-by-step instructions or proof-of-concept URL / link payload.
3. **Affected Versions:** The version of SocialVault and Android OS version / API level tested.
4. **Expected vs. Actual Behavior:** What should have occurred versus what actually happened.

### Response & Disclosure Process

- **Acknowledgement:** We will acknowledge receipt of your report within 48 hours.
- **Triage & Remediation:** We will assess severity, verify reproduction, and work on a fix in a private branch.
- **Release & Disclosure:** Once a fix is verified, a patch will be tagged and released on GitHub. An advisory acknowledging your responsible disclosure will be published upon mutual agreement.

---

## Core Security & Privacy Principles

SocialVault adheres to the **Principle of Least Privilege** and defensive engineering:

1. **Zero Dangerous Permissions & Biometric Vault Lock:** SocialVault declares only `android.permission.INTERNET` access. No camera, microphone, contacts, location, or storage permissions are declared. Favourites backup import and export leverage Android's system Storage Access Framework (SAF) document pickers. The optional Biometric Vault Lock utilizes the Android framework's `KeyguardManager.createConfirmDeviceCredentialIntent` to require biometric authentication (fingerprint/face) or device PIN/pattern on app resume and launch—without requesting dangerous biometric permissions.
2. **Chromium Multi-Profile & Ephemeral Burner Isolation:** Each platform runs in a hermetic, segregated Chromium `Profile` container (`WebViewFeature.MULTI_PROFILE`). Cookies, LocalStorage, IndexedDB, and CacheStorage are physically separated between platforms. Users can launch **Ephemeral Burner Tabs** (`sv_profile_burner_<uuid>`) where all profile data is permanently shredded upon tab closure.
3. **Safe Browsing & Engine-Level Hardening:** Actively intercepts malicious phishing and malware threats via `onSafeBrowsingHit` with `backToSafety(true)`. WebView engines enforce `saveFormData = false` (blocking credential/autofill data caching) and `setGeolocationEnabled(false)`. Insecure `http://` schemes are automatically upgraded to `https://` pre-flight.
4. **Real-Time In-Flight Tracker Blocking & Live Privacy Shield (`TrackerBlocker`):** Intercepts network requests in real time to drop known third-party tracking beacons, analytics scripts, and ad networks (Google Analytics/Ads, Meta Pixel, TikTok Analytics, Criteo, Hotjar, Clarity, AppsFlyer, etc.). Dropped trackers are tallied in a live subtitle counter badge (`🛡️ X blocked`), with an inspection bottom sheet detailing dropped domains. Users can additionally specify persistent **Custom Tracker Domains** to expand blocking rules.
5. **Granular Per-Platform Data Wiping & Auto-Wipe on Tab Close:** Users can surgically purge session cookies, LocalStorage, IndexedDB, and HTTP caches per platform. When enabled, **Auto-Wipe on Tab Close** immediately shreds platform data as soon as its tab is closed.
6. **Privacy by Default (`FLAG_SECURE`, GPC & DNT):** Protects against shoulder surfing and prevents task switcher thumbnail leaks in the Android recent apps overview (`FLAG_SECURE`). Automatically injects `Sec-GPC: 1` (Global Privacy Control) and `DNT: 1` (Do Not Track) into DOM environments.
7. **Renderer Crash Resilience (`onRenderProcessGone`):** Gracefully isolates and recovers from WebView renderer process terminations across all active platform tabs and modal downloaders, preventing application denial of service.
8. **Automatic EXIF Metadata Scrubbing:** Automatically scrubs GPS coordinates, hardware serial numbers, and timestamps from media before upload while normalizing image orientation.
9. **Pre-Execution URL Polishing:** Automatically strips tracking tokens (`igsh`, `_t`, `_r`, `si`, `s`, `t`, `mibextid`, `fbclid`, `utm_*`) and e-commerce affiliate/tracking parameters (`tag`, `ref`, `qid`, `mkcid`, `aff_*`, `wmc`, `affid`, etc.) from incoming deep links, pasted URLs, and outgoing shares.
10. **SAF Backup Input Hardening:** Private bookmark backups imported via SAF are bounded by a 5MB size guard to prevent OOM DoS and enforce strict HTTP/HTTPS scheme validation to prevent Stored XSS or Local File Inclusion.
11. **External Link Confirmation & Browser Disambiguation:** External link navigation outside platform boundaries prompts user confirmation, allowing selection between Standard Browser, Incognito / Private Browser (with multi-engine private browsing flags or privacy browser handoff), or an in-app Ephemeral Burner Tab, preventing inadvertent browser handoff or cross-app tracking.
12. **No Cloud Synchronization & Backup:** Android Auto-Backup (`android:allowBackup="false"`) and ADB extraction (`android:fullBackupContent="false"`) are explicitly disabled in the manifest.
13. **Local Distraction-Free Reader & Zero-Dependency QR Sharing:** Distraction-Free Reader Mode extracts text and article structures directly from active DOMs without transmitting page content to remote cloud proxies, stripping ads and tracking scripts. Link sharing QR codes are generated purely locally on-device using custom ISO 18004 algorithms without third-party web APIs or tracking services.

---

## Detailed Audits & Documentation

For complete technical specifications, threat model analysis, WebView sandboxing, and compliance documentation, please see:

- 🛡️ **[Comprehensive Security & Privacy Audit](docs/SECURITY_AUDIT.md)**: Deep dive into the threat model, WebView multi-profile sandboxing, real-time tracker blocking, GPC/DNT injection, SAF backup hardening, renderer resilience, and OWASP MASVS compliance.
- ⚖️ **[FOSS Compliance Audit](docs/FOSS_AUDIT.md)**: Full verification of 100% Free and Open Source dependencies, GPL-3.0 compatibility (`NewPipeExtractor`), zero binary blobs, and asset licensing.
