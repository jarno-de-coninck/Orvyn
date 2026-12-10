# Orvyn Launcher

A minimal, one-handed Android home screen launcher built with Jetpack Compose, Haze blur, and custom AGSL shaders.

Runs on Android 13 and 14+ (API 33+).

## What it does

- **Single-handed home layout**: vertical favorites (or Most Used Apps) list, right-edge parabolic alphabet scrubber, swipe-right pop-up folders with app shortcuts, and a live drag-to-adjust Home Spacing Editor.
- **3D parallax wallpaper & Liquid Glass UI**: use your default Android wallpaper, a 3D gyroscope parallax photo, or 16 built-in procedural full-screen themes (with saved custom themes & snapshots). Gyroscope parallax pauses immediately when not on Home.
- **Floating media & stacked widgets**: spinning vinyl media player with hold-and-drag circular rim seeking (with magnetic snap-back) and an AGSL burn-dissolve transition on track changes. Stack third-party Android `AppWidget`s cleanly.
- **Live weather, rain forecast & calendar**: clean clock/weather header (Top Right or inline With Date) with a scrollable 24-hour & 7-day forecast, plus a smart-shortened next-meeting line with room/location.
- **Fast search drawer**: swipe up anywhere for instant search across apps, contacts (call/WhatsApp), quick toggles (flashlight/sound), offline math & unit conversions, live currency rates, and Wikipedia summaries.
- **Studio-grade icon engine**: Android 13+ monochrome/foreground glyph extraction across 6 shapes (`Pebble`, `Squircle`, `Circle`, `Rounded`, `Square`, `Teardrop`) and 7 built-in styles (`Liquid Glass`, `Original`, `Monochrome`, `Keycap`, `Cyber Neon`, `Game Boy`, `CRT`) plus full third-party icon pack support.
- **In-app auto-updater & backups**: automatic 30-minute update checks against GitHub Releases with direct in-app APK installation, plus JSON settings backup/import.

## Install

1. Grab the latest `Orvyn-v*.apk` from [Releases](https://github.com/jarno-de-coninck/GlassLauncher/releases/latest).
2. Install the APK on your Android 13+ device.
3. Set **Orvyn** as your default Home app and follow the short intro guide.

Updates are checked automatically against GitHub Releases (also available manually under **Settings → Backup, Updates & System → Check for Updates**).

## Permissions & privacy

Everything stays on your device. There is no analytics SDK, no account, and no backend server.

- **Query all packages**: required for any Android launcher to list installed apps and icon packs.
- **Internet**: used only for optional features you trigger (Open-Meteo weather, Google Suggest, Frankfurter currency rates, Wikipedia cards, and checking GitHub Releases for updates).
- **Calendar** *(optional)*: reads upcoming events and room locations from Android's local CalendarProvider.
- **Contacts** *(optional)*: searches local contacts in the app drawer.
- **Notification Access** *(optional)*: reads active media sessions and inline notification previews/quick-reply.
- **Accessibility Service** *(optional)*: used strictly for the swipe-down notification shade gesture.

## Build from source

Requires JDK 17 and Android SDK 34.

```bash
./gradlew :app:assembleRelease
```

The built APK is written to `app/build/outputs/apk/release/app-release.apk`.

To publish a new signed release automatically via GitHub Actions, push a version tag:

```bash
git tag v1.0.1
git push origin v1.0.1
```

## License

[MIT](LICENSE)
