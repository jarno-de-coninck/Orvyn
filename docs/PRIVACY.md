# Privacy Policy for Orvyn Launcher

**Effective date:** December 19, 2026  
**App:** Orvyn Launcher (`com.glasslauncher`)  
**Contact:** [orvynlauncher@gmail.com](mailto:orvynlauncher@gmail.com)

Orvyn Launcher is built to work privately on your phone. It does not require an account, does not show ads, does not include analytics or tracking SDKs, and does not run any developer-owned backend server.

## 1. Data that stays on your device

All launcher configuration and personal data remain stored locally on your device in Android DataStore, Room, and app-private storage:

- Installed app lists, pinned favorites, folders, hidden apps, custom app names, and custom icon photos
- Home screen layouts, spacing, widget configurations, gestures, and Spaces (Personal, Work, Gaming, Sleep)
- Saved themes, custom colors, wallpaper crops, and wallpaper history
- Calendar events, contacts, notifications, media playback state, and app usage stats read from Android system providers
- **On-device Depth-Effect Clock:** Subject segmentation uses Google ML Kit locally on your device to place the clock behind your wallpaper's foreground subject. Your wallpaper image is processed on-device and is never uploaded.

If you export a full **JSON backup**, it is written only to the file location you choose and contains your active layout, gestures, favorites, hidden apps, and weather location. Keep full backups private. When you use **Share theme**, only visual styling settings are included; personal photos, external icon packs, app lists, hidden apps, and gestures stay on your device.

## 2. Optional online services

Orvyn has no developer servers. When you use certain optional features, the app connects directly from your device to the third-party service needed for that feature:

| Feature | Service | What is sent | When it runs |
| --- | --- | --- | --- |
| Weather forecast & city search | [Open-Meteo](https://open-meteo.com/) | Approximate coordinates (~1 km) or the city/postcode you search | When refreshing weather or searching a city |
| IP city fallback | [ipwho.is](https://ipwho.is/) | Your IP address (standard HTTPS request) | Only if no fixed city is set and device location is unavailable |
| Drawer search suggestions | [Google Suggest](https://www.google.com/) | Your search text | Only when typing in the app drawer and no local app or contact matches |
| Instant knowledge cards | [Wikipedia](https://www.wikipedia.org/) & [DuckDuckGo](https://duckduckgo.com/) | Your search text | Only for unmatched queries in drawer search |
| Currency conversion | [Frankfurter](https://www.frankfurter.app/) | Amount and currency codes (for example `100`, `USD`, `EUR`) | Only when you type a currency conversion in drawer search |
| In-app update check (GitHub APK build) | [GitHub Releases](https://github.com/jarno-de-coninck/Orvyn/releases) | Standard HTTPS request for the latest release metadata | Background check in the direct-download APK build (not used in Google Play builds) |

If your media player supplies an HTTPS artwork URL for the currently playing track, Orvyn may fetch that cover image to display on the Home music card.

You can avoid location and IP weather lookups by picking a fixed city in **Settings > Clock & Header > Weather Location**, and you can stay completely offline while launching local apps, running math or unit conversions, or searching local contacts.

## 3. Android permissions and how they are used

Orvyn requests only the permissions required for a Home screen launcher and its optional features:

- **Query All Packages (`QUERY_ALL_PACKAGES`):** Core launcher permission used to list your installed apps, app shortcuts, and third-party icon packs in the Home screen and App Drawer. This list is never transmitted off your device.
- **Notification Access (`BIND_NOTIFICATION_LISTENER_SERVICE`, optional):** Used to show notification badges, swipe-right notification previews, inline quick-reply, swipe-left dismissal, and live media controls. Notification contents are kept in memory only and never logged or sent off-device.
- **Calendar (`READ_CALENDAR`, optional):** Reads upcoming events and locations from Android's local CalendarProvider to show your next event and 7-day agenda popup.
- **Approximate Location (`ACCESS_COARSE_LOCATION`, optional):** Reads coarse location (~1 km accuracy, never precise GPS) to fetch local weather from Open-Meteo. Never accessed if you set a fixed city.
- **Contacts (`READ_CONTACTS`, optional):** Lets you search local contacts in the App Drawer to call or open WhatsApp. Contact data never leaves your device.
- **Usage Access (`PACKAGE_USAGE_STATS`, optional):** Reads local weekly app usage counts solely to power the optional "Most Used Apps" Home screen mode.
- **Accessibility Service (`BIND_ACCESSIBILITY_SERVICE`, optional):** Orvyn's `LauncherAccessibilityService` is strictly opt-in, declares `canRetrieveWindowContent="false"`, listens to zero accessibility events, and reads no screen content or user input. It is used solely to perform system global actions when you trigger a Home gesture: locking the screen (`GLOBAL_ACTION_LOCK_SCREEN`) on double-tap or swipe-down, and expanding the notification shade (`GLOBAL_ACTION_NOTIFICATIONS`).
- **Set Wallpaper (`SET_WALLPAPER`):** Applies a chosen theme illustration or cropped photo as your Android Home or Lock screen wallpaper.
- **Expand Status Bar (`EXPAND_STATUS_BAR`) & Uninstall Packages (`REQUEST_DELETE_PACKAGES`):** Opens the notification shade on swipe-down and opens Android's uninstall confirmation dialog from the app long-press menu.
- **Internet (`INTERNET`):** Used exclusively for the optional online services listed in Section 2.

## 4. Data retention and deletion

Because Orvyn does not collect or store your data on external servers, you have full control over all data on your device:

- Revoke any optional permission at any time in Android Settings.
- Clear all locally stored settings, themes, and layouts via **Android Settings > Apps > Orvyn > Storage > Clear storage**, or by uninstalling Orvyn.

## 5. Children's privacy

Orvyn Launcher does not knowingly collect personal information from anyone, including children under 13.

## 6. Changes to this policy

If Orvyn's data practices change in a future release, this page will be updated with a new effective date before the update is published.

## 7. Contact

If you have questions about this Privacy Policy or Orvyn Launcher, email [orvynlauncher@gmail.com](mailto:orvynlauncher@gmail.com).
