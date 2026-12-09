# GlassLauncher

A minimal, one-handed Android home screen launcher inspired by Niagara Launcher, built with Jetpack Compose, Haze blur, and custom AGSL shaders.

Runs on Android 13 and 14+ (API 33+).

## What it does

- **Single-handed home layout**: vertical favorites list, right-edge parabolic alphabet scrubber (auto-hides until you drag), and swipe-right pop-up folders with app shortcuts.
- **In-app parallax wallpaper & glass UI**: pick any wallpaper via Android's native Photo Picker. Gyroscope parallax pauses immediately when the screen isn't on Home to keep battery impact negligible, and glass cards tint dynamically from your wallpaper palette with a 1dp AGSL specular border.
- **Floating media & stacked widgets**: spinning vinyl media player with circular rim progress and a custom AGSL burn-dissolve transition on track changes. Auto-hides when nothing is playing if Media is your only active widget, or stack third-party Android `AppWidget`s by long-pressing.
- **Live weather, rain forecast & calendar**: split clock/weather header showing upcoming rain timing and intensity (tap for a 6-hour rain forecast), plus a compact next-meeting line with room/location that stays synced with your calendar.
- **Fast search drawer**: swipe up anywhere for auto-focused search across apps, contacts (call/WhatsApp), quick toggles (flashlight/sound), offline math & unit conversions, live currency rates, and Wikipedia summaries.
- **Inline notifications & quick-reply**: see message previews under apps, swipe left to dismiss, or swipe right to reply directly.
- **Look Presets & backups**: 6 built-in presets with live home screen previews using your own wallpaper and apps, icon pack support, custom fonts, and JSON settings export/import.

## Install

1. Grab the latest `GlassLauncher-v*.apk` from [Releases](https://github.com/jarno-de-coninck/GlassLauncher/releases/latest).
2. Install the APK on your Android 13+ device.
3. Set **GlassLauncher** as your default Home app and follow the short intro guide.

Updates are checked against GitHub Releases (also available manually under **Settings → Gestures → Check for Updates**).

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
