# Changelog

All notable changes to Orvyn Launcher are documented here.

## v1.4.9
- Share saved themes as JSON files and import them from Settings > Themes. Shared files exclude wallpapers and external icon packs.
- Saved themes now remember spacing, widget height, date visibility and depth clock settings. Older themes keep your current values for missing settings.
- Restoring a saved wallpaper now updates wallpaper history and the depth effect.
- Added Solar Drift, Jade Contours and Lunar Tide. Live Studio now lets you keep your wallpaper when applying a built-in theme.
- Fixed overlapping theme selections in Live Studio and matched the Dot Grid wallpaper glow to its preview.
- **Live Customize Studio (Orvyn Liquid Glass)**: A dedicated full-screen customizer (tap the live preview card or **Live Studio** in Settings) styled in Orvyn's frosted Liquid Glass, pinning a true 1:1 scaled interactive preview of your real Home screen directly over your live Android wallpaper while you edit Layout, live Spacing & Padding (clock top padding, widget gap, apps gap, row spacing, and 1-tap reset), Clock, Icons, Font, Glass, Media, and a lazy-loaded filterable 2-column Themes grid (with live Saved Theme previews and a dedicated Save button) below.
- **3 New Music Player Styles (6 Total) & Fixed Preview Taps**: Added **Floating Pill**, **Cassette Deck** (with album artwork printed across the cassette label behind dual spinning reels and tappable progress), and **Minimal Wave** (frameless rounded-square album cover on the left + interactive draggable equalizer waveform timeline), and fixed music player preview tiles so tapping anywhere on the preview selects the style.
- **3 New Built-In Liquid Glass Widgets**: Added **Battery** (live battery ring, charging indicator, temperature, and free storage), **Quick Note** (inline editable scratchpad persisted on Home), and **Focus Timer** (1-tap 25-minute countdown ring) to the Widget Stack.
- **Refined Icon Styles & Deeper Icon/Label Customizability**: Added **Lux Dark**, **Colored Line**, **White Line**, and **Soft Pastel** icon styles (26 total), refined **Lightning**, **Colorful Glass** (crisp colored outline inside pure frosted glass), **Oil Paint**, **Liquid Chrome**, **Holo Prism**, and **3D Clay**, and added live **Tile opacity**, **Symbol size**, **Symbol color** (Auto / App / Accent / White), **Bold app names**, and **Uppercase app names** controls (persisted in Saved Themes & Backup v2).
- **Clean Live Wallpaper Previews & Reliable Lock Screen Updates**: Settings live preview and saved themes now detect live wallpapers (`wallpaperInfo`) and external system wallpaper changes (`getWallpaperId`) so stale wallpaper history or radial orb backdrops never appear behind previews. Fixed Lock Screen wallpaper not updating on Android 14 OEM ROMs by writing `FLAG_SYSTEM` and `FLAG_LOCK` independently via JPEG `setStream` (with `setBitmap` fallback) and persisting the chosen Home/Lock target across the system photo picker with `rememberSaveable`.
- **Visual Layout Previews**: Settings → Layout now shows live visual mini-Home preview tiles for **Single list**, **Two columns**, **Icon dock**, and **Text only**, and the live Settings preview card renders your real current wallpaper.
- **6 New Realistic Atmospheric Themes & 6 Signature Themes (40 Total)**: Added **Alpine Twilight**, **Tokyo Rain Bokeh**, **Golden Hour Coast**, **Misty Pine Forest**, **Velvet Northern Sky**, and **Sunlit Travertine**, plus **Frutiger Aero**, **Liquid Mercury**, **High Voltage**, **Gallery Impasto**, **Soft Clay**, and **Cathedral Prism**, each with its own procedural wallpaper, unique icon look, and distinct Home layout.
- **4 Home App Layouts & Independent Clock Alignment**: Choose between **Single list**, **Two columns**, **Icon dock**, and **Text only** in Settings → Layout, plus independent **Left / Center / Right** clock alignment and clock sizes up to `185%`.
- **Structurally Distinct Built-In Themes & Accurate Theme Previews**: All 40 built-in themes pair genuinely different layouts, clock alignments, clock sizes, and media player styles, and both the full-screen swipeable Theme Preview and Saved Theme grid previews render each theme's exact layout and clock alignment.
- **Fixed Blur Behind Drawer & What's New Popups**: App Drawer and Settings sheets now blur smoothly (`14dp` hardware RenderEffect) behind the long-press action menu and What's New dialog, with a richer glass tint on What's New so text never bleeds through.

## v1.4.8
- **Depth-Effect Clock & Bold Clock Toggle**: Optional on-device ML Kit subject segmentation masks the Home clock seamlessly behind your wallpaper's foreground subject (using `BlendMode.DstOut` aligned to Android's system wallpaper scale), plus a new **Bold clock** toggle in Settings → Clock & Header that makes any clock style bold (and thickens Outline strokes).
- **Full Backup & Restore (v2)**: Backups now save and restore all visual, layout, gesture, weather location, and drawer settings through the same atomic `SettingsDataStore.applySettings` path used by Saved Themes, while keeping full backwards compatibility with v1 backups and cleanly replacing hidden apps on restore.
- **Clearer Day Separation, Live Now & Quick-Add in Calendar**: Upcoming events are grouped under tappable day header pills with full-width divider lines, live "Now" highlights for ongoing events, a `+` quick-add button in the header, event counts, and a 25-event cap across the next 7 days.
- **Calmer Weather Popup**: Redesigned the weather popup with a cleaner hero layout, inline stats, a compact tappable location pill, manual refresh button, and minimal 24-hour / 7-day forecast strips that hide 0% rain noise.
- **App Drawer Search QOL**: Auto-scrolls to the top when Google results or Instant Answers arrive, shows a "Copied" confirmation pill when tapping an Instant Answer to copy, and reveals hidden apps on exact-name search without unhiding them.
- **Reliable Home Swipe Left & Right**: Fixed pinned app rows swallowing horizontal swipes on Home. Swipe left now launches your Home swipe-left app whenever a row has no inline notification, swipe right launches your Home swipe-right app on non-folder rows (while folder rows and apps with active notifications still open their popup sheet), and cancelled drags always settle cleanly.
- **Consistent Folder Icon Styling**: Standalone folders now follow frameless icon styles (Glyph Only and Sticker) and neon/phosphor glow styles instead of falling back to a frosted glass tile.
- **Consistent Glass Popups & Refreshed Onboarding**: Unified scrim darkness, corner radius, blur/tint response, and close buttons across all glass popups and dialogs, and updated onboarding with live theme-accent styling and feature highlight chips (25 themes, custom icons, 4 languages).

## v1.4.7
- **Dutch, French and German**: Orvyn now speaks Nederlands, Français and Deutsch and follows your phone's language automatically, with English for any other language. Pick a different language for Orvyn only in Settings → Backup & About → Language (or Android's per-app language setting). Dates, times, weather words and the Words clock follow the language too.
- **Tidy Settings**: Settings is grouped into Look, Home and System, with ten clear pages that each show their current value. Lists use rows with the current value underneath, then sliders and switches.
- **See It Before You Pick It**: Every visual choice (themes, clock, music player, icon style, icon shape, font) is a grid of mini Home screens showing your real layout with that option applied. Your saved themes come first, then the built-in ones, the same as on the Wallpaper page.
- **More Themes**: 9 new themes (25 in total): Nebula Bloom, Ocean Rays, Peach Dusk, Mountain Mist, Dot Grid, Chrome Waves, City Night, Prism and Total Eclipse. Game Boy DMG is now Pocket Pixel, with its own pixel LCD wallpaper.
- **Renamed**: Liquid Glass icons are now Frosted Glass, Game Boy LCD is Pocket LCD, and Liquid Control is Glass Controls.
- **Every Theme Has Its Own Icons**: No theme uses plain app icons anymore, and no two themes share the same icon look.
- **Built-In Wallpapers**: All 25 wallpapers can be set on their own on Home, Lock or both from Settings → Wallpaper. They are drawn by the same code as the previews, so what you pick is what you get.
- **New Clock Styles**: Split, Neon, Outline and Words (the time written out, like "quarter past nine"), shown the same on Home and in every preview.
- **Date Formats**: Thu, 10 Dec · Thursday 10 December · Thursday · 10/12.
- **New Icon Shapes and Styles**: Hexagon, Diamond, Leaf and Flower shapes. New styles: Sticker (just the app's own colored artwork, nothing around it), Tinted Glass, Duotone and Outline (all three follow your accent color), Glyph Only, Paper, Rose Quartz, Aurora and Carbon.

## v1.4.6
- **Uninstall from Long-Press**: Long-press any app on the Home screen or in the App Drawer and tap **Uninstall** to remove it. System apps hide the button.
- **Native Wallpaper Only**: Orvyn now always shows your Android wallpaper and never draws its own art on top. A photo or theme you pick in Orvyn is set as your Android wallpaper. Switching parallax on no longer pushes an old saved image back.
- **Accurate Local Weather**: Weather now uses your approximate location (rounded to about 1 km) instead of guessing from your IP, so it stays right on a VPN. Grant it from onboarding or the weather popup.
- **Weather Location Picker**: Tap the location line in the weather popup, or Settings → Clock & Header → Weather Location, to search any city, town or postcode. Results show region and country so you pick the right place. Choose a fixed city and your location is never read.
- **Private Drawer Search**: Nothing you type is sent online while it still matches an app or contact. Google suggestions only appear for real web searches.
- **Smarter App Ranking**: Apps whose name starts with what you type come first, then word matches, then anywhere in the name, then small typos.
- **Bigger Vinyl Disc**: The music player disc is slightly larger.
- **Cleaner Long-Press Menu**: Three clear parts: the app (tap its icon or name to edit), one row of equal round actions with Uninstall last in red, and a single Home settings row. Move up/down is replaced by hold and drag. Hold empty Home space to open Settings too.
- **Matching Widget Cards**: The music player, weather, agenda and Android widgets share one glass card look. Turn it on or off with **Glass Card Behind Widgets** in Settings → Widgets & Media. Long artist lines now end with … instead of scrolling.
- **See-Through Pop-Ups Again**: Menus, folders and sheets are frosted and let your blurred wallpaper show through instead of a solid tint. Crystal, Smoked and Obsidian look clearly different again, and Glass Blur controls how strongly the wallpaper behind pop-ups is blurred.
- **Tutorial Blocks the Home Screen**: Swipes during the tutorial, What's New and other sheets no longer open the drawer or notification shade behind them.
- **Custom Icons**: Tap an app's icon in the long-press menu, or a folder's icon in its pop-up, to pick any picture as its icon. Reset icon brings back the original.
- **Hold and Drag to Reorder**: Hold an app on Home and drag it up or down to move it. The menu closes as soon as you start dragging.
- **Colors from Wallpaper**: Orvyn's accent and glass tint now follow your Android wallpaper and update when it changes. Picking an accent or theme yourself turns this off; switch it back on in Settings → Colors & Liquid Glass.
- **Themes Page**: A new Themes page in Settings shows Orvyn's built-in themes and your saved themes in one place.
- **Clearing Notifications Works**: Clearing a notification from an app's preview now removes all of that app's notifications from the shade, not just the newest one.
- **Tidier Settings**: Gestures, Widgets & Media and Home & Drawer each have their own page. Every gesture uses the same row: what you do, and what it does underneath.
- **Lock Gestures Explain Themselves**: If Orvyn's accessibility service is off, double-tap (or swipe down set to Lock) tells you and opens the page to turn it on, instead of doing nothing.
- **Swipe Down Fixed**: Swipe down on Home now opens the notification shade even when the Accessibility service is off.
- **Swipe Left and Right**: Optionally open any app by swiping left or right on empty Home space (Settings → Widgets, Gestures & Drawer).
- **Weather Line Options**: Choose what shows next to the temperature: rain, feels-like temperature, wind, or nothing.
- **Wallpaper Editor**: Settings → Wallpaper → Set Wallpaper Photo asks Home, Lock or Both, then lets you pinch to zoom and drag to place the photo before applying.
- **Wallpaper History**: Your recent wallpapers appear under the button. Tap one to put it back exactly as it was cropped, on the same screens; hold to remove it.
- **Theme Previews**: Built-in and saved themes show as mini Home screens with their clock font, colors, and your own apps in the theme's icon style.
- **Saved Themes Keep Their Wallpaper**: Saving a theme stores the last wallpaper you set through Orvyn, and applying the theme sets it again.
- **Rename in Place**: Tap an app's name in the long-press menu, or a folder's title in its pop-up, to rename it right there. The menu moves up above the keyboard while you type.
- **Frosted Widget Stack Sheet**: The widget manager now uses the same glass look as the rest of Orvyn.
- **Live Player Style Previews**: Settings → Widgets & Media has a swipeable live preview of the music player. Swipe left or right to switch styles.
- **Drawer Top Match**: The first search result is highlighted (Enter opens it), with a small note that nothing leaves your phone while an app matches.
- **App Drawer Long-Press Menu**: Long-pressing an app in the drawer now opens the full action menu (Favorite, Folder, Hide, App info, Uninstall) instead of instantly toggling Favorite.

## v1.4.5
- **Android GestureNavContract & Icon Source Bounds**: Implemented Android's `gesture_nav_contract_v1` handshake with live Home icon screen-bounds tracking and native `LauncherApps` icon source bounds on app launch so closing apps animate cleanly back toward their icon on Android 13, 14, 15, and 16+.
- **Faster App-Return Resume**: Removed the conflicting `overrideActivityTransition` call that triggered OxygenOS transition warnings and deferred widget host binding past Frame 0.

## v1.4.4
- **Smooth App Drawer Drag-Down & Hysteresis**: Fixed dragging the App Drawer down to close by using a hysteresis scroll lock (stays locked while sliding open to prevent accidental scroll, stays unlocked while dragging down so the drawer follows your finger 1:1).
- **OTA Updater & Release Workflow**: Updated OTA asset selection to always prefer `Orvyn-*.apk`.

## v1.4.3
- **Smoother App-Exit & Launch Transitions**: Added GPU-accelerated home-return spring settle on `ON_RESUME`, smooth scale/fade app launch animations, Android 14/15/16+ `overrideActivityTransition`, and native predictive-back manifest support (`enableOnBackInvokedCallback`).

## v1.4.2
- **Fixed App Drawer Scroll-On-Open**: Locked list scrolling until the drawer finishes opening (`> 98.5%`) and reset scroll position cleanly to the top on open/close so upward swipe momentum never accidentally scrolls down the app list.
- **Swipe-Down Notification Shade Fallback**: Added a `StatusBarManager` fallback when Accessibility Service is not yet bound so pulling down notifications is more resilient.
- **Set as Default Launcher Prompt & Banner**: Added a 1-tap `RoleManager` default launcher tile in onboarding and a dismissible Home banner whenever Orvyn is not set as the default Home app.

## v1.4.1
- **Updated App Icon**: Matched the Android adaptive and Material You monochrome launcher icon to the obsidian-blue Orvyn orbital-ring logo with cyan/indigo gradient ring and node spark.
- **Orvyn GitHub Repo Sync**: Updated in-app OTA updater repository URL to `jarno-de-coninck/Orvyn`.

## v1.4.0
- **Welcome to Orvyn Launcher**: Complete rebrand to **Orvyn** with a bespoke tilted orbital-ring adaptive & Material You monochrome vector app icon.
- **7-Category Drill-Down Settings**: Reorganized all settings into 7 clean, scannable categories with a live Home mini-preview and quick **Themes** & **Edit Spacing** hero buttons.
- **Silky Live Spacing Editor**: 1-tap `↕ Spacing` from any app's long-press menu with smooth screen-space drag physics and exact 1:1 `0dp` rulers.
- **Clock Tap App Picker**: Pick any alarm or clock app in Settings → Widgets, Gestures & Drawer → Clock Tap App.
- **Refreshed Onboarding & In-App Changelog**: Updated the 4-step interactive intro tutorial and in-app What's New sheet to match v1.4, backed by expanded unit tests (including an automated changelog-version sync guard).

## v1.3.2
- **Clean Smart-Shortener Header**: Automatically trims course-code prefixes/suffixes so your next class and classroom display cleanly (`13:00 IT studio · JRCZRC201`) with zero clutter.
- **Weather Position Setting**: Choose between **Top Right** or **With Date** in Settings → Layout → Clock & Header.
- **Automatic Background Update Checks**: Checks GitHub Releases automatically every 30 minutes when returning to Home so users get prompted without ever having to check manually.

## v1.3.1
- **Effortless Live Spacing Editor**: Added full-area touch-capture drag overlays (`↕ Drag Clock`, `↕ Drag Widget`, `↕ Drag Apps`) and taller `dp` ruler handles so dragging spacing works effortlessly with zero gesture conflict.
- **Real-Icon Built-In Style Picker**: Built-in style cards now preview 3 of your actual favorite app icons live.
- **Redesigned Launcher Studio Settings**: Live interactive Home mini-preview, 2×3 visual Clock cards, Typography cards, Home Alignment, Thumb Reach Offset, Immersive Status Bar toggle, and Customizable Swipe-Down Action.

## v1.3.0
- **16 Radically Distinct Themes Studio**: Full-screen procedural themes that also set Android's real system wallpaper (`WallpaperManager`), harmonizing glass surface tint, accent color, clock style, icon shape, and icon filter.
- **Redesigned 4-Tab Launcher Studio Settings**: Deep customization for Clock styles (6 styles + size + 12h/24h), Icon shapes (6 shapes), Icon size, Row spacing, Show/Hide app names, Accent swatches, Parallax depth, and third-party Icon Pack support.
- **Studio-Grade Glyph Extraction Engine**: Android 13+ native monochrome/foreground glyph extraction for crisp, consistent Liquid Glass, Keycap, Cyber Neon, Monochrome, Game Boy, and CRT icons across Home, Drawer, and Folders.
- **In-App APK Updater**: Home update prompt pill + live in-app APK downloader launching Android's native installer directly.
- **Reliable Clock Launch**: Tapping the clock now works across OnePlus/OxygenOS, Samsung, Pixel, and Xiaomi clock apps.

## v1.2.0
- **Restored Glass Blur on Pop-Ups**: Enabled Android 13/14 hardware window backdrop blur over live system wallpapers + Haze blurring of home icons behind every pop-up.
- **Smooth Hold-and-Drag Media Seeking**: Fixed gesture cancellation while playing and locked pager swipes during scrubbing, with velocity-sensitive precision/fast-forward.
- **Reliable Previous Song**: Automatically handles Spotify & YT Music's 3-second restart rule so tapping Previous actually goes to the previous track.
- **10 Redesigned Look Presets**: Expanded the Live Preview Studio to 10 distinct styles with custom atmospheric backdrops, clock weights, accent hues, and icon rims.
- **Zero-Warning Clean Build**: Cleaned up all deprecated Material icon imports and background edge cases.

## v1.1.0
- **Interactive Setup Guide**: Pick your home apps directly in the intro, see live permission status checkmarks, and choose between Favorites or Most Used Apps.
- **Most Used Apps Mode**: Optional smart home screen powered by Android Usage Stats that surfaces your top weekly apps automatically.
- **Double-Tap to Lock**: Double-tap empty space on your home screen to lock the screen instantly (via Accessibility Service).
- **Hold & Drag to Seek**: Hold anywhere on the floating Concept A vinyl player and drag left/right to scrub with a glowing rim progress ring.
- **Split Weather Header & 6-Hour Rain Forecast**: Clock on left, live temperature + alternating rain timing/intensity on right; tap for a 6-hour rain chart.
- **Inline Quick-Reply & Quick Contacts**: Reply to WhatsApp/Discord/Messages directly in the swipe-right pop-up, and search contacts (1-tap Call/WhatsApp) or toggle Flashlight/Sound right from the App Drawer.
- **What's New Dialog**: Automatically highlights new features after each update without re-running full onboarding.

## v1.0.0
- Initial public release for Android 13 & 14+ (API 33+).
- Liquid Glass UI with Haze blur, gyroscope-linked AGSL specular borders, and dynamic wallpaper tinting.
- Floating spinning vinyl media player with AGSL burn-dissolve track transitions and widget stacking.
- App Drawer with instant math, unit/currency conversions, and Wikipedia/DuckDuckGo knowledge cards.
- Live-synced Calendar pop-up with classroom/meeting locations, Look Presets live preview studio, and JSON settings backup/restore.
