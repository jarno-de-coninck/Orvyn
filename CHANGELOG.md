# Changelog

All notable changes to Orvyn Launcher are documented here.

## v1.4.6
- **Uninstall from Long-Press**: Long-press any app on the Home screen or in the App Drawer and tap **Uninstall** to remove it. System apps hide the button.
- **Native Wallpaper Only**: Orvyn now always shows your Android wallpaper and never draws its own art on top. A photo or theme you pick in Orvyn is set as your Android wallpaper. Switching parallax on no longer pushes an old saved image back.
- **Accurate Local Weather**: Weather now uses your approximate location (rounded to about 1 km) instead of guessing from your IP, so it stays right on a VPN. Grant it from onboarding or the weather popup.
- **Weather Location Picker**: Tap the location line in the weather popup, or Settings → Clock & Header → Weather Location, to search any city, town or postcode. Results show region and country so you pick the right place. Choose a fixed city and your location is never read.
- **Private Drawer Search**: Nothing you type is sent online while it still matches an app or contact. Google suggestions only appear for real web searches.
- **Smarter App Ranking**: Apps whose name starts with what you type come first, then word matches, then anywhere in the name, then small typos.
- **Bigger Vinyl Disc**: The music player disc is slightly larger.
- **Compact Long-Press Menu**: One row of equal round buttons (Pin, Folder, Hide, Info, Uninstall). Tap the app name to rename a favorite. Spacing and Home settings moved to small links at the bottom.
- **Matching Widget Cards**: The music player, weather, agenda and Android widgets share one glass card look. Turn it on or off with **Glass Card Behind Widgets** in Settings → Widgets & Media. Long artist lines now end with … instead of scrolling.
- **See-Through Pop-Ups Again**: Menus, folders and sheets are frosted and let your blurred wallpaper show through instead of a solid tint. Crystal, Smoked and Obsidian look clearly different again, and Glass Blur controls how strongly the wallpaper behind pop-ups is blurred.
- **Tutorial Blocks the Home Screen**: Swipes during the tutorial, What's New and other sheets no longer open the drawer or notification shade behind them.
- **Rename in Place**: Tap an app's icon or name in the long-press menu, or a folder's title in its pop-up, to rename it right there.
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
