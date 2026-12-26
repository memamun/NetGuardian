# NetGuardian

[![Release](https://img.shields.io/github/v/release/memamun/NetGuardian)](https://github.com/memamun/NetGuardian/releases)
[![License](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
[![API](https://img.shields.io/badge/API-24%2B%20(Android%207.0%2B)-brightgreen)](https://android-arsenal.com/api?level=24)

**A no-root, per-app Android firewall built on the local `VpnService` interface.**

[Website & documentation](https://memamun.github.io/NetGuardian/) ·
[Download latest APK](https://github.com/memamun/NetGuardian/releases/latest) ·
[Privacy policy](https://memamun.github.io/NetGuardian/privacy.html)

## What it does

NetGuardian lets you block individual apps from using Wi-Fi, mobile data, or
both, without root. It works as a **selective sinkhole**: only the apps you
block are routed into the local VPN tunnel, where their traffic is dropped and
logged. Apps you allow keep using the network directly and are not inspected.

Everything runs on-device. There is no remote relay server, no analytics SDK,
and no third-party tracker in the app.

### Features

- **Per-app rules** — independently allow or block Wi-Fi and mobile data for
  each installed app.
- **DNS filtering for tunnelled traffic** — configurable upstream DNS
  (Cloudflare `1.1.1.1`, Quad9 `9.9.9.9`, AdGuard `94.140.14.14`, or a custom
  server) with a built-in domain blocklist for known tracker/telemetry hosts.
- **Connection log** — blocked attempts and DNS queries are recorded locally
  in a Room database so you can see what was stopped.
- **Quick Settings tiles** — toggle the firewall, block-all, Wi-Fi-only, and
  mobile-data modes from the Android quick settings tray.
- **Material 3 UI** — Jetpack Compose, dynamic color, dark mode.
- **Boot restart** — optionally re-activate protection after a reboot.

## Screenshots

### Device screenshots

Real captures from a physical device, protection on. These are being
re-captured for the current UI — placeholders below are replaced one by one
as each shot is taken. Capture checklist and honesty rules:
[`docs/screenshots/`](docs/screenshots/README.md).

| Shot | Status |
| :--- | :--- |
| Dashboard — protection on, light mode | ⏳ To capture |
| Dashboard — protection on, dark mode | ⏳ To capture |
| Apps — a real app blocked, light mode | ⏳ To capture |
| App detail — blocked app's rule controls | ⏳ To capture |
| Connections log — real blocked entries | ⏳ To capture |
| Privacy — DNS filtering active | ⏳ To capture |

### UI components (test renders, not device captures)

Component screenshots from the project's screenshot test suite, shown with
test data. These are renders of individual UI components, **not** photos or
captures of the app running on a device:

| Firewall status card (dark) | Blocked app controls |
| :---: | :---: |
| ![Firewall active status card, component test render](app/src/test/screenshots/hero_status_dark.png) | ![Blocked app quick controls, component test render](app/src/test/screenshots/app_item_blocked.png) |

## Known limitations (honest list)

This is a young project. Current limits, tracked in
[`docs/PRODUCTION_READINESS_AUDIT.md`](docs/PRODUCTION_READINESS_AUDIT.md):

- **Allowed apps are not filtered.** Only blocked apps enter the tunnel, so
  their DNS and traffic are not inspected or logged. This is by design
  (battery-friendly selective sinkhole), but it is not device-wide filtering.
- **Newly installed apps are not auto-blocked or prompted yet** — you add
  rules manually.
- **Background-only blocking is not finished** — rules currently apply
  regardless of foreground/background state.
- **Stats are approximate** — counters come from tunnel packet labels, not
  exact per-app traffic accounting.
- Not yet verified: LAN bypass behaviour (API 33+), IPv6 handling, and
  always-on VPN mode.

## Permissions

| Permission | Why |
| :--- | :--- |
| `BIND_VPN_SERVICE` | Establishes the local VPN tunnel used to sinkhole blocked apps. No traffic leaves the device through a remote server. |
| `INTERNET` | Forwards permitted DNS queries to the upstream resolver you choose. |
| `ACCESS_NETWORK_STATE` | Detects Wi-Fi vs. mobile data so per-network rules apply correctly. |
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` | Keeps the firewall service running in the background (Android 14+ type declaration). |
| `POST_NOTIFICATIONS` | Shows the ongoing "firewall active" notification on Android 13+. |
| `RECEIVE_BOOT_COMPLETED` | Restarts protection after reboot, if you enable it. |
| `QUERY_ALL_PACKAGES` | Lists all installed apps so you can set a rule for any of them, including apps without a launcher icon. The list never leaves the device. |

NetGuardian does **not** request location, contacts, storage, or
battery-optimization-exemption permissions. Backups are disabled
(`allowBackup=false`) and cleartext traffic is off.

## Installation

Download the signed APK from
[GitHub Releases](https://github.com/memamun/NetGuardian/releases/latest) and
install it, or sideload with ADB:

```bash
adb install -r app-release.apk
```

Requires Android 7.0 (API 24) or newer.

## Building from source

Prerequisites: JDK 21, Android SDK (compile SDK 36, min SDK 24).

```bash
git clone https://github.com/memamun/NetGuardian.git
cd NetGuardian
./gradlew testReleaseUnitTest   # unit tests
./gradlew assembleDebug         # debug APK
```

Release builds are signed with the maintainer's keystore, supplied via
environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`,
`KEY_PASSWORD`). There is intentionally **no fallback password**: a release
build without these variables fails instead of signing with a known key.

## License

Copyright 2026 Mamun Abdullah and NetGuardian contributors.

Licensed under the Apache License, Version 2.0 — see [LICENSE](LICENSE).
