<p align="center">
  <img src="docs/images/banner-v149.png" alt="Orvyn Launcher" width="100%" />
</p>

<p align="center">
  <a href="https://github.com/jarno-de-coninck/Orvyn/releases/latest">
    <img src="https://img.shields.io/github/v/release/jarno-de-coninck/Orvyn?style=flat-square&color=38bdf8&label=release" alt="Latest Release" />
  </a>
  <img src="https://img.shields.io/badge/Android-13%2B%20(API%2033%2B)-22c55e?style=flat-square" alt="Android 13+" />
  <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7f52ff?style=flat-square" alt="Kotlin Jetpack Compose" />
  <img src="https://img.shields.io/badge/Languages-EN%20%7C%20NL%20%7C%20FR%20%7C%20DE-f59e0b?style=flat-square" alt="4 Languages" />
  <a href="LICENSE">
    <img src="https://img.shields.io/github/license/jarno-de-coninck/Orvyn?style=flat-square&color=64748b" alt="MIT License" />
  </a>
</p>

<p align="center">
  <b>Orvyn</b> is a calm, one-handed Android launcher built around frosted glass, your own wallpaper, and fast thumb gestures. No ads, no accounts, no bloat.
</p>

[Install](#install) · [Gestures](docs/GUIDE.md#gestures) · [FAQ](docs/GUIDE.md#faq) · [Roadmap](docs/ROADMAP.md) · [Living wallpapers](#living-wallpapers) · [Live Studio](#live-studio) · [Permissions and privacy](#permissions--privacy) · [Changelog](CHANGELOG.md)

## 46 Built-In Themes

<p align="center">
  <img src="docs/images/koi-pond.png" alt="Koi Pond with the Runway clock and clover icons" width="31%" />
  <img src="docs/images/orbital-dawn.png" alt="Orbital Dawn with the Orbit clock and octagon icons" width="31%" />
  <img src="docs/images/sakura-tram.png" alt="Sakura Tram with the Flip clock and ticket icons" width="31%" />
</p>

Every theme pairs its own wallpaper, clock style, font, palette, and icon look. Open **Live Studio > Look > Themes** and turn off "Use theme wallpaper" to keep your photo or live wallpaper.

To share a look, open **Settings > Themes** and tap the share icon on a saved theme. Send the JSON file through Android’s share menu. The recipient can choose **Import theme** to preview it before applying it. Photos, wallpaper files, external icon packs, app lists and gestures stay on your device.

The **Illustrated** category includes Koi Pond, Orbital Dawn, Sakura Tram, Signal Peak, Deco Nocturne and Citrus Press. Pick a whole theme or borrow just its clock, icons, glass, layout, font or media player. When applying the wallpaper, choose Home, Lock screen, both or neither.

### Living wallpapers

The play badge means a wallpaper supports animation. **Koi Pond** also responds to touch. Tap an empty spot on Home to make ripples. Orbital Dawn, Sakura Tram and Signal Peak animate on their own.

1. Hold an empty spot on Home and open **Live Studio > Look > Themes**.
2. Choose **Living** from the category menu. Leave **Use theme wallpaper** on and apply a theme to **Home**.
3. Open **Look > Motion**, turn on **Animate on Home**, then tap **Done**.

**Still seeing a static image?** Check that Battery Saver is off. If you set the wallpaper before this update, reapply it from Orvyn so the launcher can identify it. Motion runs inside Orvyn. The lock screen always shows a still image.

### Live Studio

- Expand **Look > Glass > Custom colors** to edit the accent or glass tint. Drag a slider to preview changes and release to save, or enter a six-digit hex code.
- Open **Home > Spaces** to switch between Personal, Work, Gaming and Sleep. Each starts as a copy of your current Home. Switching saves the layout, favorites and built-in cards. Android widgets stay shared. You can also restore each space’s built-in Home wallpaper.
- Open **Widgets > Widget stack** to pin a card above the clock and arrange the stack below it. Tap World clocks on Home to cycle between city groups.

Three more looks pair a clock with artwork drawn on your device.

- **Solar Drift** pairs an outline clock with a sunset over plum dunes.
- **Jade Contours** puts a monospaced clock above mint contour lines and two columns of apps.
- **Lunar Tide** pairs a serif clock with moonlight on an indigo sea.

<p align="center">
  <img src="docs/images/themes-gallery.png" alt="Orvyn Launcher Themes Gallery" width="100%" />
</p>

## Daily Tools & Popups

<p align="center">
  <img src="docs/images/showcase-v148.png" alt="Orvyn Launcher Real Screenshots" width="100%" />
</p>

## Why Orvyn

Most Android launchers either clutter your screen with pages of icons or strip away everything useful. Orvyn keeps your daily apps, calendar, weather, and music within easy thumb reach on one clean screen, while letting you customize every detail visually with live mini Home previews before you pick it.

## Highlights

### Home & Gestures
- **One-handed list**: pin your favorite apps (or switch to automatic Most Used Apps), hold and drag to reorder, and fine-tune padding with a live drag-to-adjust Spacing Editor.
- **Pop-up folders & inline notifications**: swipe right on any folder or app with an active notification to peek inside, reply inline, or use app shortcuts. Swipe left to clear notifications or launch your swipe-left shortcut.
- **Custom gestures**: swipe up for the search drawer, swipe down for notifications/search/lock, optional swipe left and right shortcuts, double-tap to lock, and hold empty space to open Settings.
- **Quick app menu**: long-press any app on Home or in the drawer to pin, add to a folder, rename in place, pick a custom icon photo, hide, or uninstall.

### Themes, Clock & Icons
- **46 built-in themes & wallpapers**: every theme has its own wallpaper, clock font, palette, and icon look. Preview every theme, clock, icon style, shape, and font as a grid of live mini Home screens using your real apps. Save your own looks (with their wallpaper) anytime.
- **Your wallpaper, your colors**: Orvyn uses your native Android wallpaper and can automatically adapt its accent and glass tint from it. Includes a pinch-to-zoom wallpaper crop editor (Home, Lock, or Both) and one-tap wallpaper history.
- **Depth-Effect & Bold Clock**: choose from 13 clock styles (`Orbit`, `Flip`, `Dot matrix`, `Runway`, `Minimal`, `Bold`, `Stacked`, `Mono`, `Serif`, `Split`, `Neon`, `Outline`, `Words`), toggle **Bold clock** on any style, or enable **Depth effect** to tuck the clock behind your wallpaper's foreground subject on-device.
- **Icon engine** supports 14 shapes, 26 styles and third-party icon packs. Try Arch, Ticket, Clover or Octagon.

### Weather, Calendar & Media
- **Day-grouped Calendar popup**: upcoming events over the next 7 days grouped under tappable day headers, with live "Now" highlights for ongoing events, locations, and a `+` quick-add button.
- **Calm Weather popup**: 24-hour and 7-day forecast using Open-Meteo, powered by approximate location (~1 km, stays accurate on a VPN) or any fixed city/postcode you pick.
- **Seven music players** include Minimal with just album art and playback buttons, and Minimal Wave with a seekable waveform.
- **Floating vinyl media player & widget stack**: spinning album art with hold-and-drag scrubbing, AGSL dissolve transitions on track changes, and stackable Android widgets in matching glass cards.

### Fast Search Drawer
- **Private first**: apps that start with what you type rank first, followed by word matches, substring matches, and small typos. Nothing is sent online while a local app or contact matches.
- **Built-in tools**: offline math and unit conversions, live currency rates, tap-to-copy answers, local contact quick call/WhatsApp, flashlight/sound toggles, and exact-name launch for hidden apps.

### Languages, Backups & Updates
- **4 languages**: English, Nederlands, Français, and Deutsch (follows your phone language or pick one inside **Settings > Backup & About > Language**).
- **JSON backups** include the active Home layout, visual settings, gestures, weather location, favorites and hidden apps. Other Spaces stay on this device. Keep backups private and use **Share theme** to send someone your look.
- **In-app GitHub updates**: checks GitHub Releases in the background and installs signed updates directly from inside Settings.

## Install

1. Download the latest `Orvyn-v*.apk` from [Releases](https://github.com/jarno-de-coninck/Orvyn/releases/latest).
2. Install the APK on any Android 13+ (API 33+) device.
3. Set **Orvyn** as your default Home app and walk through the quick setup guide.

## Permissions & privacy

Orvyn stores your layout on your device. It has no accounts or analytics. Some features use the internet.

- **Weather** sends city searches and forecast coordinates to Open-Meteo. If you have no fixed city and device location is unavailable, Orvyn can use ipwho.is to estimate your city from your IP address.
- **Online search** can send unmatched queries to Google Suggest, Wikipedia or DuckDuckGo. Currency conversions send the amount and currency codes to Frankfurter.
- **Update checks** contact GitHub Releases to find the latest version.

### Android permissions

- **Query all packages** lets Orvyn list installed apps and icon packs.
- **Internet** lets Orvyn contact the services listed above.
- **Calendar** *(optional)*: reads upcoming events and locations from Android's local CalendarProvider.
- **Contacts** *(optional)*: searches local contacts in the app drawer.
- **Location** *(optional)*: approximate location only (~1 km) for local weather. Set a fixed city instead and location is never read.
- **Notification Access** *(optional)*: powers the media player controls and inline notification previews/quick-reply.
- **Accessibility Service** *(optional)*: used only to lock the screen with a gesture.

## Build from source

Requires JDK 17 and Android SDK 34.

```bash
./gradlew :app:testDebugUnitTest :app:assembleRelease
```

The release APK is written to `app/build/outputs/apk/release/app-release.apk`. Without a release signing configuration, Gradle uses your local debug key. Android requires the same signing key to update an existing installation.

## Notes

Built as a personal project using Kotlin, Jetpack Compose, and AI-assisted development tools, with all design decisions, on-device testing, and releases managed directly on Android 14 hardware.

## License

[MIT](LICENSE)
