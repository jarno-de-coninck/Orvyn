<p align="center">
  <img src="docs/images/banner.png" alt="Orvyn Launcher" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/jarno-de-coninck/Orvyn/releases/latest">
    <img src="https://img.shields.io/github/v/release/jarno-de-coninck/Orvyn?style=flat-square&color=38bdf8&label=release" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-13%2B%20(API%2033%2B)-22c55e?style=flat-square" alt="Android 13+" />
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7f52ff?style=flat-square" alt="Kotlin Jetpack Compose" />
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/jarno-de-coninck/Orvyn?style=flat-square&color=64748b" alt="MIT License" />
  </a>
</p>

<p align="center">
  A minimal, one-handed Android launcher built with Jetpack Compose, Haze blur, and custom AGSL shaders.
</p>

<p align="center">
  <img src="docs/images/showcase.png" alt="Orvyn Launcher Screenshots" width="100%" />
</p>

## Features

- **One-handed home layout**: vertical favorites (or automatic Most Used Apps) list, right-edge alphabet scrubber, swipe-right pop-up folders with app shortcuts, hold and drag to reorder, and a live drag-to-adjust Spacing Editor with exact `0dp` rulers.
- **Long-press menu**: pin, folder, hide, app info and uninstall in one row. Tap the icon to give any app or folder a custom picture, or the name to rename it in place.
- **Your wallpaper, your colors**: Orvyn always shows your Android wallpaper and takes its accent and glass tint from it. Set a photo for Home, Lock or both with a zoom and position editor, and restore any recent wallpaper in one tap.
- **Themes**: 16 built-in themes and your own saved looks, each previewed as a mini Home screen with its clock font, colors and icon style.
- **Floating vinyl media player & widgets**: spinning vinyl art with hold-and-drag timeline scrubbing (including magnetic snap-back) and an AGSL dissolve transition on track changes. Stack third-party Android widgets alongside it.
- **Weather, rain forecast & calendar**: clean clock/weather header with a 24-hour and 7-day forecast. Choose what shows next to the temperature (rain, feels like, wind or nothing), and use your approximate location or a fixed city.
- **Fast search drawer**: swipe up anywhere to search apps, contacts (call/WhatsApp), quick toggles (flashlight/sound), offline math and unit conversions, live currency rates, and Wikipedia summaries. Apps that start with what you type come first, and nothing is sent online while an app matches.
- **Gestures**: swipe down for notifications, search or lock; optional swipe left and right to open any app; double-tap to lock; hold empty space for Settings.
- **Icon engine**: Android 13+ monochrome/foreground glyph extraction across 6 shapes (`Pebble`, `Squircle`, `Circle`, `Rounded`, `Square`, `Teardrop`) and 7 built-in styles (`Liquid Glass`, `Original`, `Monochrome`, `Keycap`, `Cyber Neon`, `Game Boy`, `CRT`), plus third-party icon pack support.
- **In-app updates & backups**: checks GitHub Releases automatically in the background with direct in-app APK installation, plus JSON export/import for settings.

## Install

1. Download the latest `Orvyn-v*.apk` from [Releases](https://github.com/jarno-de-coninck/Orvyn/releases/latest).
2. Install the APK on any Android 13+ device.
3. Set **Orvyn** as your default Home app and walk through the quick setup guide.

Updates are checked automatically against GitHub Releases (and can be checked manually in **Settings > Backup, Updates & System > Check for Updates**).

## Permissions & privacy

Everything stays local on your phone. No analytics, no accounts, no tracking server.

- **Query all packages**: required for any Android launcher to list installed apps and icon packs.
- **Internet**: used only for optional features (Open-Meteo weather, Google Suggest, Frankfurter currency rates, Wikipedia cards, and GitHub Releases update checks).
- **Calendar** *(optional)*: reads upcoming events and locations from Android's local CalendarProvider.
- **Contacts** *(optional)*: searches local contacts in the app drawer.
- **Location** *(optional)*: approximate location only, rounded to about 1 km, for local weather. Set a fixed city instead and it is never read.
- **Notification Access** *(optional)*: powers the media player controls and inline notification previews/quick-reply.
- **Accessibility Service** *(optional)*: used only to lock the screen with a gesture.

## Build from source

Requires JDK 17 and Android SDK 34.

```bash
./gradlew :app:testDebugUnitTest :app:assembleRelease
```

The signed release APK is written to `app/build/outputs/apk/release/app-release.apk`.

To publish a release automatically via GitHub Actions, push a version tag:

```bash
git tag v1.4.0
git push origin v1.4.0
```

## Notes

Built as a personal project using Kotlin, Jetpack Compose, and AI-assisted development tools, with all design decisions, on-device testing, and releases managed directly on Android 14 hardware.

## License

[MIT](LICENSE)
