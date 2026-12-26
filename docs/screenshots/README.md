# Listing screenshots — capture guide

How to produce the real device screenshots for the README and store listings
(F-Droid / Play). This guide exists because the only device screenshots taken
so far show **protection off** on every screen — honest, but a bad first
impression for a firewall listing. No device capture has been faked to fill
the gap; the placeholders below stay empty until real captures replace them.

## Honesty rules (non-negotiable)

1. **Real device, real state.** Every listing screenshot is an unedited
   capture from a physical device running a released (or release-candidate)
   build. No mockups, no composited frames with invented UI, no edited
   numbers, toggles, or status pills.
2. **Protection ON in the hero shots.** The Dashboard and Apps shots must
   show protection actually running, with at least one real app blocked.
   A protection-off shot may only appear if it is captioned as such.
3. **Component screenshots are labelled as component screenshots.** Images
   from `app/src/test/screenshots/` are renders from the screenshot test
   suite with test data — they may be shown, but never presented as device
   captures.
4. **No personal data.** No phone numbers, account names, notification
   content, or private app usage in frame. Check the status bar and any
   visible log rows before publishing.
5. **Numbers must agree.** If a stat on screen contradicts another stat on
   the same screen, fix the app first — do not crop around it.

## Shot list

Capture these six, in this order. Filenames are exact — the README
placeholder table and the store metadata reference them.

| # | File (`docs/screenshots/device/`) | Screen | Required state |
|---|---|---|---|
| 1 | `01-dashboard-protection-on-light.png` | Dashboard | Protection **ON**, light mode, ≥1 app blocked, blocked-today count > 0 from real traffic |
| 2 | `02-dashboard-protection-on-dark.png` | Dashboard | Same state as #1, dark mode |
| 3 | `03-apps-blocked-app-light.png` | Apps | User-apps view, one recognisable app visibly **Blocked**, light mode |
| 4 | `04-app-detail-blocked-light.png` | App detail sheet | The same blocked app from #3, rule controls visible, light mode |
| 5 | `05-connections-log-light.png` | Connections / Logs | Real blocked entries from the blocked app's traffic, light mode |
| 6 | `06-privacy-dns-light.png` | Privacy | Protection ON, DNS status active (not the saved/stopped state), light mode |

Optional, if time allows: Settings (light), Quick Settings tiles pulled
down with the NetGuardian tile visible, onboarding first screen.

## Preparation (once, before capturing)

- [ ] Install the exact build the listing describes; note the version.
- [ ] Pick **one non-essential app you own** to be the blocked demo app
      (something recognisable but not private — not banking, messaging, or
      anything showing your name/photo). Block it on Wi-Fi + mobile data.
- [ ] Turn protection **ON** and confirm the status pill/hero says so.
- [ ] Generate real traffic: open the blocked app, let it fail to connect,
      wait a minute. Confirm the Dashboard blocked count moved and the
      Connections log has real entries. If the log is empty, the shot
      list is not ready — do not capture around it.
- [ ] Clean status bar: Do Not Disturb on, notifications cleared, battery
      comfortably above low-battery warnings, no VPN/other-app icons you
      would not want in a listing.
- [ ] Default font size (not enlarged), portrait, full-screen capture —
      no cropping, no device frame added afterwards.
- [ ] Light mode first for shots 1, 3–6; switch to dark only for shot 2,
      then switch back.

## Capture

- Android: Power + Volume Down, or `adb exec-out screencap -p > <file>.png`
  for exact filenames with no gallery recompression.
- Keep the original PNG resolution. Do not resize, annotate, or add
  captions onto the image itself; captions live in the README/store text.
- Strip EXIF/metadata if your capture path adds any
  (`exiftool -all= <file>.png` or equivalent) — screenshots should carry
  no device identifiers beyond what is visible.

## After capture — QC each shot at 100% zoom

- [ ] Protection state reads ON wherever the shot claims it.
- [ ] The blocked app in #3 is the same app in #4, and its traffic is what
      #5 shows.
- [ ] No number on screen contradicts another number on screen.
- [ ] No personal data, notification text, or private app names visible.
- [ ] Text is sharp, nothing clipped, status bar clean.
- [ ] Dark shot (#2) is genuinely dark mode, not a dimmed light shot.

## Publishing checklist

- [ ] Copy the six PNGs into `docs/screenshots/device/` with the exact
      filenames above; delete nothing else in that folder except updating
      its README status table.
- [ ] In the root `README.md` Screenshots section, replace each
      "⏳ To capture" placeholder row with the real image and a one-line
      caption naming the state shown (e.g. "Dashboard — protection on,
      light mode"). Keep the component-screenshot table and its label.
- [ ] For F-Droid, also copy the shots (same order) to
      `fastlane/metadata/android/en-US/images/phoneScreenshots/`
      as `1.png` … `6.png`. For Play, upload the same files in the same
      order. One set of captures, three listings — never re-stage per store.
- [ ] Re-capture after any UI redesign or when a shown feature changes;
      stale screenshots are a listing bug. Note the app version captured
      in `docs/screenshots/device/README.md`.
