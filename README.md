<p align="center">
  <img src="docs/images/orvyn-preview.png" width="100%" alt="Orvyn, a one-handed Android launcher. Preview of Orbital Dawn, Koi Pond and Sakura Tram." />
</p>

<p align="center">
  <a href="https://github.com/jarno-de-coninck/Orvyn/releases/download/v1.4.8/Orvyn-v1.4.8.apk"><img src="docs/images/download.svg" width="292" alt="Download the stable Orvyn v1.4.8 APK" /></a>
</p>

<p align="center">
  Android 13+ · 5.2 MB · <a href="https://github.com/jarno-de-coninck/Orvyn/releases/tag/v1.4.8">Release notes</a> · <a href="#install">Install guide</a>
</p>

<p align="center">
  <a href="#living-wallpapers">Motion</a> · <a href="#live-studio">Live Studio</a> · <a href="docs/THEMES.md">46 palettes</a> · <a href="docs/GUIDE.md">Gestures &amp; FAQ</a> · <a href="#permissions--privacy">Privacy</a> · <a href="CHANGELOG.md">Changelog</a>
</p>

Orvyn keeps your pinned apps within thumb reach. Swipe up to search, swipe right to peek at a notification, or hold an app to change its name and icon.

> **Preview of v1.4.9** · This version is still in development. The images on this page show the preview. The download installs the stable v1.4.8 release.

## Living wallpapers

<p align="center">
  <img src="docs/images/living-gallery.gif" width="100%" alt="Koi Pond ripples when tapped, a moon orbits in Orbital Dawn, and petals fall in Sakura Tram." />
</p>

Tap the water in **Koi Pond** to send ripples across Home. Watch the moon drift in **Orbital Dawn** or petals fall in **Sakura Tram**. A fourth scene, **Signal Peak**, brings a flock of birds to the mountains.

<details>
<summary>How to turn on motion in the preview build</summary>

The play badge marks animated wallpapers. Only Koi Pond responds to taps.

1. Hold an empty spot on Home and open **Live Studio > Look > Themes**.
2. Choose **Living** from the category menu. Leave **Use theme wallpaper** on and apply a theme to **Home**.
3. Open **Look > Motion**, turn on **Animate on Home**, then tap **Done**.

**Still seeing a static image?** Check that Battery Saver is off. If you set the wallpaper before this update, reapply it from Orvyn so the launcher can identify it. Motion runs inside Orvyn. The lock screen always shows a still image.

</details>

## Live Studio

<p align="center">
  <img src="docs/images/studio-gallery.png" width="100%" alt="Live Studio with Koi Pond themes, Orbital Dawn layout options and Sakura Tram RGB sliders." />
</p>

Hold an empty spot on Home and open **Live Studio**. Start with one of **46 themes** or borrow just the clock, icons, glass, layout, font or music player. Turn off **Use theme wallpaper** to keep your photo.

- Expand **Look > Glass > Custom colors** to edit the accent or glass tint. Drag a slider to preview changes and release to save, or enter a six-digit hex code.
- Open **Home > Spaces** to switch between Personal, Work, Gaming and Sleep. Each starts as a copy of your current Home. Switching saves the layout, favorites and built-in cards. Android widgets stay shared. You can also restore each space’s built-in Home wallpaper.
- Open **Widgets > Widget stack** to pin a card above the clock and arrange the stack below it. Tap World clocks on Home to cycle between city groups.

[Open full-size controls](docs/GUIDE.md#live-studio-controls)

## Find your colors

<p align="center">
  <a href="docs/THEMES.md"><img src="docs/images/themes-gallery.png" width="100%" alt="Signal Peak with a dot matrix clock, Deco Nocturne with a serif clock, and Citrus Press with a flip clock." /></a>
</p>

Try the warm orange from Signal Peak against the dark green glass from Deco Nocturne. [Browse all 46 palettes](docs/THEMES.md) for the exact hex codes.

**Share your look** by opening **Settings > Themes** and tapping the share icon on a saved theme. Your friend can preview the JSON file with **Import theme**. Photos, wallpaper files, external icon packs, app lists and gestures stay on your device.

## Everyday shortcuts

<p align="center">
  <img src="docs/images/daily-gallery.png" width="100%" alt="The Chrome app menu, hourly weather forecast and a calculation in drawer search." />
</p>

Hold an app to pin or hide it. Tap the weather to see the next 24 hours. Swipe up and enter `48*16` to get an instant answer in the app drawer.

[Gesture guide](docs/GUIDE.md#gestures) · [Common questions](docs/GUIDE.md#faq) · [Roadmap](docs/ROADMAP.md)

## Install

1. Download [Orvyn v1.4.8](https://github.com/jarno-de-coninck/Orvyn/releases/download/v1.4.8/Orvyn-v1.4.8.apk) on a phone running Android 13 or later.
2. Open the APK and follow the Android installation prompts.
3. Open Orvyn and choose it as your default Home app. You can switch back in Android’s default app settings.

<details>
<summary>Verify the v1.4.8 APK with SHA-256</summary>

```text
8cd5450ffaafb4fe1993cdde4980f7c5bfe1d3b28846a1928efaff32c7ad2780
```

</details>

<details>
<summary>Explore all features in the v1.4.9 development branch</summary>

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

</details>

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

## License

[MIT](LICENSE)
