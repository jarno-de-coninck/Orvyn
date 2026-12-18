package com.glasslauncher

import com.glasslauncher.ui.settings.ThemePart
import com.glasslauncher.ui.settings.applyTo
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.SwipeDownAction
import com.glasslauncher.data.model.WeatherPosition
import com.glasslauncher.data.repository.InstantAnswerRepository
import com.glasslauncher.data.repository.UpdateRepository
import com.glasslauncher.data.repository.isUserUninstallable
import com.glasslauncher.system.GestureNavContractHandler
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.model.CalendarEventInfo
import com.glasslauncher.data.model.ClockStyle
import com.glasslauncher.data.model.GlassPalette
import com.glasslauncher.data.model.HomeAlignment
import com.glasslauncher.data.model.HomeLayoutStyle
import com.glasslauncher.data.model.IconFilterStyle
import com.glasslauncher.data.model.IconShapeStyle
import com.glasslauncher.data.model.LauncherFont
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.model.applyTo
import com.glasslauncher.data.repository.BackupFavoriteDto
import com.glasslauncher.data.repository.SavedTheme
import com.glasslauncher.data.repository.parseSharedTheme
import com.glasslauncher.data.repository.shareJson
import com.glasslauncher.data.repository.visualSettings
import com.glasslauncher.data.repository.createBackupDto
import com.glasslauncher.data.repository.decodeBackup
import com.glasslauncher.data.repository.decodeSavedThemes
import com.glasslauncher.data.repository.encodeBackup
import com.glasslauncher.data.repository.encodeSavedThemes
import com.glasslauncher.data.repository.isValidDepthCutout
import com.glasslauncher.data.repository.restoreSettings
import com.glasslauncher.data.repository.toVisualSnapshot
import com.glasslauncher.ui.glass.GlassDialogTokens
import com.glasslauncher.data.repository.parseGeocodingResults
import com.glasslauncher.data.repository.roundCoordinate
import com.glasslauncher.ui.drawer.computeDrawerScrollEnabled
import com.glasslauncher.ui.drawer.rankAppMatches
import com.glasslauncher.ui.home.shouldQueryOnline
import com.glasslauncher.ui.home.windowBlurRadiusPx
import com.glasslauncher.ui.home.weatherExtraLabel
import com.glasslauncher.ui.home.reorderSteps
import com.glasslauncher.system.customIconFileName
import com.glasslauncher.system.fallbackBrandColor
import com.glasslauncher.data.repository.paletteFromWallpaperColors
import com.glasslauncher.data.repository.luminanceOf
import com.glasslauncher.data.repository.LiveWeatherInfo
import com.glasslauncher.data.model.WeatherDetail
import com.glasslauncher.ui.wallpaper.wallpaperCropBox
import com.glasslauncher.ui.wallpaper.clampWallpaperOffset
import com.glasslauncher.data.repository.historyFileName
import com.glasslauncher.data.repository.parseHistoryFile
import com.glasslauncher.data.repository.keysToClear
import com.glasslauncher.ui.home.clockTimeText
import com.glasslauncher.ui.home.clockWords
import com.glasslauncher.ui.home.resolveClockWeight
import com.glasslauncher.data.model.applyTo
import com.glasslauncher.data.model.toSnapshot
import com.glasslauncher.ui.settings.PresetArtwork
import com.glasslauncher.data.model.DateStyle
import com.glasslauncher.ui.glass.glassBaseAlpha
import com.glasslauncher.ui.home.CHANGELOG_ENTRIES
import com.glasslauncher.ui.home.RowHorizontalSwipeAction
import com.glasslauncher.ui.home.cleanCalendarTitle
import com.glasslauncher.ui.home.computeDepthWallpaperPlacement
import com.glasslauncher.ui.home.groupCalendarEventsByDay
import com.glasslauncher.ui.home.isEventOngoing
import com.glasslauncher.ui.home.isFramelessFolderStyle
import com.glasslauncher.ui.home.resolveHomeRowHorizontalSwipe
import com.glasslauncher.ui.settings.LOOK_PRESETS
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class LauncherCoreTests {

    private val instant = InstantAnswerRepository()

    // --- 1. Instant Answer Conversions & Math ---

    @Test
    fun `height conversions accept all shorthand formats`() {
        val a = instant.computeLocalAnswer("5'1ft in cm")
        assertNotNull(a)
        assertEquals("154.94 cm", a!!.title)

        val b = instant.computeLocalAnswer("whats 5'11 in cm")
        assertNotNull(b)
        assertEquals("180.34 cm", b!!.title)

        val c = instant.computeLocalAnswer("6'0\"")
        assertNotNull(c)
        assertEquals("182.88 cm", c!!.title)
    }

    @Test
    fun `speed and typo-tolerant units convert accurately`() {
        val a = instant.computeLocalAnswer("whats 5mp in kmh")
        assertNotNull(a)
        assertEquals("8.05 km/h", a!!.title)

        val b = instant.computeLocalAnswer("100 kmh to mph")
        assertNotNull(b)
        assertEquals("62.14 mph", b!!.title)
    }

    @Test
    fun `temperature, time, and percentage math work offline`() {
        assertEquals("22.22 °C", instant.computeLocalAnswer("72 f in c")?.title)
        assertEquals("150 min", instant.computeLocalAnswer("2.5 hrs in mins")?.title)
        assertEquals("30", instant.computeLocalAnswer("20% of 150")?.title)
        assertEquals("68", instant.computeLocalAnswer("15% off 80")?.title)
        assertEquals("= 60", instant.computeLocalAnswer("(12 + 8) * 3")?.title)
    }

    // --- 2. Public Release Privacy & Defaults ---

    @Test
    fun `default LauncherSettings contain zero personal data and sensible defaults`() {
        val defaults = LauncherSettings()
        assertNull("Default wallpaper should use System Android Wallpaper", defaults.wallpaperFilePath)
        assertNull("Default clock should use system AlarmClock intent", defaults.clockLaunchPackage)
        assertNull("Default icon pack should be null", defaults.iconPackPackage)
        assertTrue("Parallax should be enabled by default", defaults.parallaxEnabled)
        assertFalse("Onboarding should be shown on fresh install", defaults.onboardingCompleted)
        assertEquals(WeatherPosition.RIGHT, defaults.weatherPosition)
        assertEquals(SwipeDownAction.NOTIFICATIONS, defaults.swipeDownAction)
        assertTrue("Clock top padding should allow 0dp collapse", defaults.clockTopPaddingDp >= 0)
        assertTrue("Widget gap should allow 0dp collapse", defaults.widgetGapDp >= 0)
        assertTrue("Home top spacer should allow 0dp collapse", defaults.homeTopSpacerDp >= 0)
    }

    // --- 3. Smart Calendar Title Shortener ---

    @Test
    fun `cleanCalendarTitle strips boilerplate prefixes, course codes, and suffixes`() {
        assertEquals("IT studio", cleanCalendarTitle("HZ+ : IT studio - Theorieles (CU75078V1 - 2026 - ICT2-NL)"))
        assertEquals("Algorithms", cleanCalendarTitle("[CS] Algorithms (2026-S1)"))
        assertEquals("Team Standup", cleanCalendarTitle("Team Standup"))
        assertEquals("Design Review", cleanCalendarTitle("ENG201: Design Review - Weekly Sync"))
    }

    // --- 4. OTA SemVer Comparison ---

    @Test
    fun `OTA updater semver comparison handles v prefixes, minor bumps, and downgrades`() {
        assertTrue(UpdateRepository.isNewerVersion("v1.4.0", "1.3.4"))
        assertTrue(UpdateRepository.isNewerVersion("2.0.0", "1.9.9"))
        assertTrue(UpdateRepository.isNewerVersion("1.4.1", "1.4"))
        assertFalse(UpdateRepository.isNewerVersion("v1.4.0", "1.4.0"))
        assertFalse(UpdateRepository.isNewerVersion("v1.3.9", "1.4.0"))
        assertFalse(UpdateRepository.isNewerVersion("1.4", "1.4.0"))
    }

    // --- 5. Look Presets Integrity ---

    @Test
    fun `all 16 Look Presets have unique names, valid glass ranges, and zero third-party mentions`() {
        assertTrue("Expected at least 16 presets", LOOK_PRESETS.size >= 16)
        val names = LOOK_PRESETS.map { it.name.trim() }
        assertEquals("Preset names must be unique", names.size, names.toSet().size)
        LOOK_PRESETS.forEach { preset ->
            assertTrue(preset.name.isNotBlank())
            assertTrue(preset.taglineRes != 0)
            assertTrue(preset.blurDp in 0f..40f)
            assertTrue(preset.tintAlpha in 0f..1f)
            assertTrue(preset.specularAlpha in 0f..1f)
            assertTrue(preset.dimAlpha in 0f..1f)
            assertFalse(preset.name.contains("niagara", ignoreCase = true))
        }
    }

    // --- 6. In-App Changelog Sync Guard ---

    @Test
    fun `in-app What's New changelog stays synced with BuildConfig VERSION_NAME`() {
        assertTrue("CHANGELOG_ENTRIES must not be empty", CHANGELOG_ENTRIES.isNotEmpty())
        val expectedTop = "v${BuildConfig.VERSION_NAME}"
        assertEquals(
            "Top entry in WhatsNewDialog.kt must match BuildConfig.VERSION_NAME ($expectedTop)",
            expectedTop,
            CHANGELOG_ENTRIES.first().version
        )
        CHANGELOG_ENTRIES.forEach { entry ->
            assertTrue("Changelog entry ${entry.version} must have highlights", entry.highlights.isNotEmpty())
            entry.highlights.forEach { line ->
                assertFalse("Changelog must not mention third-party launchers", line.contains("niagara", ignoreCase = true))
            }
        }
    }

    // --- 7. Parallax Low-Pass Filter Math ---

    @Test
    fun `parallax low pass filter stays bounded and smooth`() {
        var filtered = 0f
        val alpha = 0.09f
        repeat(40) {
            filtered += (1.0f - filtered) * alpha
        }
        assertTrue(filtered in 0.85f..1.0f)
    }

    // --- 8. Velocity-Sensitive Scrubbing + Magnetic Snap-Back Detent ---

    @Test
    fun `scrubbing magnetic detent snaps back within threshold`() {
        val origin = 0.40f
        val near = 0.42f
        val far = 0.55f
        val snappedNear = if (abs(near - origin) < 0.032f) origin else near
        val snappedFar = if (abs(far - origin) < 0.032f) origin else far
        assertEquals(origin, snappedNear, 0.0001f)
        assertEquals(far, snappedFar, 0.0001f)
    }

    // --- 9. App Drawer Scroll Hysteresis (No Scroll-On-Open, Smooth Drag-Down-To-Close) ---

    @Test
    fun `drawer scroll stays locked while opening and stays unlocked while dragging down to close`() {
        var enabled = false
        enabled = computeDrawerScrollEnabled(enabled, 0.0f)
        assertFalse(enabled)
        enabled = computeDrawerScrollEnabled(enabled, 0.55f)
        assertFalse("Should stay locked while opening", enabled)
        enabled = computeDrawerScrollEnabled(enabled, 0.99f)
        assertTrue("Should unlock once settled open", enabled)
        enabled = computeDrawerScrollEnabled(enabled, 0.65f)
        assertTrue("Must remain unlocked while dragging down to close", enabled)
        enabled = computeDrawerScrollEnabled(enabled, 0.01f)
        assertFalse("Should lock again once fully closed", enabled)
    }

    // --- 10. GestureNavContract Target Bounds Resolution ---

    @Test
    fun `GestureNavContract constants stay aligned with AOSP Launcher3 protocol`() {
        assertEquals("gesture_nav_contract_v1", GestureNavContractHandler.EXTRA_GESTURE_CONTRACT)
        assertEquals("gesture_nav_contract_icon_position", GestureNavContractHandler.EXTRA_ICON_POSITION)
        assertEquals("android.intent.extra.REMOTE_CALLBACK", GestureNavContractHandler.EXTRA_REMOTE_CALLBACK)
    }

    // --- Uninstall eligibility ---

    @Test
    fun `user installed apps can be uninstalled but system apps cannot`() {
        val flagSystem = android.content.pm.ApplicationInfo.FLAG_SYSTEM
        val flagUpdatedSystem = android.content.pm.ApplicationInfo.FLAG_UPDATED_SYSTEM_APP
        assertTrue(isUserUninstallable(0))
        assertFalse(isUserUninstallable(flagSystem))
        assertFalse(isUserUninstallable(flagSystem or flagUpdatedSystem))
    }

    // --- System wallpaper safety ---

    @Test
    fun `orvyn never draws its own wallpaper over the android one`() {
        assertNull(LauncherSettings().wallpaperFilePath)
    }

    // --- Drawer search ranking & privacy ---

    private fun app(label: String) = AppInfo(
        componentKey = label, packageName = "pkg.$label", className = "Main",
        userSerial = 0L, label = label, sortKey = label.first().uppercaseChar()
    )

    @Test
    fun `apps starting with the query rank above apps that only contain it`() {
        val apps = listOf(app("Calendar Store"), app("Fire"), app("Reddit"), app("YT Music"), app("Messenger"))
        val re = rankAppMatches(apps, "re").map { it.label }
        assertEquals("Reddit", re.first())
        assertTrue(re.containsAll(listOf("Calendar Store", "Fire")))

        assertEquals(listOf("YT Music"), rankAppMatches(apps, "mu").map { it.label })
        assertEquals("Messenger", rankAppMatches(apps, "msngr").firstOrNull()?.label)
        assertTrue(rankAppMatches(apps, "").isEmpty())
    }

    @Test
    fun `nothing is sent online while the query matches a local app or contact`() {
        assertFalse(shouldQueryOnline(true, "re", hasLocalAppMatch = true, hasContactMatch = false))
        assertFalse(shouldQueryOnline(true, "jan", hasLocalAppMatch = false, hasContactMatch = true))
        assertFalse(shouldQueryOnline(false, "weather paris", hasLocalAppMatch = false, hasContactMatch = false))
        assertFalse(shouldQueryOnline(true, "w", hasLocalAppMatch = false, hasContactMatch = false))
        assertTrue(shouldQueryOnline(true, "weather paris", hasLocalAppMatch = false, hasContactMatch = false))
    }

    @Test
    fun `weather coordinates are rounded to about one kilometre`() {
        assertEquals(51.05, roundCoordinate(51.054321), 1e-9)
        assertEquals(3.72, roundCoordinate(3.7174), 1e-9)
    }

    @Test
    fun `city search lists every match with region and country`() {
        val body = """{"results":[
            {"name":"Ghent","latitude":51.05,"longitude":3.71667,"admin1":"Flanders","country":"Belgium"},
            {"name":"Gendt","latitude":51.8775,"longitude":5.97083,"admin1":"Gelderland","country":"The Netherlands"},
            {"name":"Broken","country":"Nowhere"}
        ]}"""
        val cities = parseGeocodingResults(body)
        assertEquals(listOf("Ghent", "Gendt"), cities.map { it.name })
        assertEquals("Flanders, Belgium", cities[0].detail)
        assertEquals(51.05, cities[0].latitude, 1e-9)
        assertTrue(parseGeocodingResults("""{"generationtime_ms":0.5}""").isEmpty())
    }

    @Test
    fun `music player glass card is on by default`() {
        assertTrue(LauncherSettings().mediaCardBackground)
    }

    @Test
    fun `glass materials stay visibly different`() {
        val crystal = glassBaseAlpha(0.08f)
        val smoked = glassBaseAlpha(0.16f)
        val obsidian = glassBaseAlpha(0.26f)
        assertTrue(crystal < smoked && smoked < obsidian)
        assertTrue(obsidian - crystal > 0.1f)
        assertTrue(windowBlurRadiusPx(4f) < windowBlurRadiusPx(16f))
        assertTrue(windowBlurRadiusPx(16f) < windowBlurRadiusPx(28f))
    }

    @Test
    fun `weather line shows the chosen detail`() {
        val w = LiveWeatherInfo(tempC = 8, feelsLikeC = 5, windKmh = 21)
        assertNull(weatherExtraLabel(WeatherDetail.RAIN, w))
        assertEquals("Feels like 5°", weatherExtraLabel(WeatherDetail.FEELS_LIKE, w))
        assertEquals("Wind 21 km/h", weatherExtraLabel(WeatherDetail.WIND, w))
        assertEquals("", weatherExtraLabel(WeatherDetail.NONE, w))
        assertEquals("", weatherExtraLabel(WeatherDetail.FEELS_LIKE, LiveWeatherInfo()))
    }

    @Test
    fun `dragging an app moves it by whole rows`() {
        assertEquals(0, reorderSteps(20f, 100f))
        assertEquals(1, reorderSteps(60f, 100f))
        assertEquals(-2, reorderSteps(-190f, 100f))
        assertEquals(0, reorderSteps(500f, 0f))
    }

    @Test
    fun `custom icon file names are safe`() {
        val name = customIconFileName("com.app", "folder:My Stuff/1")
        assertTrue(name.endsWith(".png"))
        assertFalse(name.contains("/") || name.contains(":") || name.contains(" "))
    }

    @Test
    fun `wallpaper colors give a readable accent and a dark tint`() {
        val p = paletteFromWallpaperColors(primary = 0xFF203040.toInt(), secondary = 0xFF1E3A8A.toInt(), tertiary = null)
        assertTrue(luminanceOf(p.accentArgb.toInt()) >= 0.45)
        assertTrue(luminanceOf(p.tintArgb.toInt()) < 0.1)
    }

    @Test
    fun `new customization defaults keep things as they were`() {
        val s = LauncherSettings()
        assertEquals(WeatherDetail.RAIN, s.weatherDetail)
        assertNull(s.swipeLeftPackage)
        assertNull(s.swipeRightPackage)
        assertTrue(s.autoWallpaperColors)
    }

    @Test
    fun `wallpaper crop matches what the editor shows`() {
        // 2000x2000 photo on a 1000x2000 screen: covers by height, centered horizontally
        val c = wallpaperCropBox(2000f, 2000f, 1000f, 2000f, zoom = 1f, offsetX = 0f, offsetY = 0f)
        assertEquals(500f, c.left, 0.01f)
        assertEquals(0f, c.top, 0.01f)
        assertEquals(1000f, c.width, 0.01f)
        assertEquals(2000f, c.height, 0.01f)
        // Zoom 2x shows half as much
        val z = wallpaperCropBox(2000f, 2000f, 1000f, 2000f, zoom = 2f, offsetX = 0f, offsetY = 0f)
        assertEquals(500f, z.width, 0.01f)
        // Can't drag past the photo's edges
        val (x, y) = clampWallpaperOffset(2000f, 2000f, 1000f, 2000f, 1f, 9999f, 9999f)
        assertEquals(500f, x, 0.01f)
        assertEquals(0f, y, 0.01f)
    }

    @Test
    fun `wallpaper history remembers where each image went`() {
        val name = historyFileName(1700000000000L, home = true, lock = false)
        val item = parseHistoryFile(java.io.File(name))
        assertNotNull(item)
        assertTrue(item!!.home)
        assertFalse(item.lock)
        assertEquals(1700000000000L, item.appliedAt)
        assertTrue(parseHistoryFile(java.io.File(historyFileName(5L, true, true)))!!.lock)
        assertNull(parseHistoryFile(java.io.File("random.png")))
    }

    @Test
    fun `clearing a preview clears the whole app's notifications`() {
        val byApp = mapOf("chat.app" to listOf("k1", "k2", "summary"), "other.app" to listOf("x"))
        assertEquals(listOf("k1", "k2", "summary"), keysToClear("k1", "chat.app", byApp))
        assertEquals(listOf("solo"), keysToClear("solo", null, byApp))
    }

    @Test
    fun `clock text follows 12 and 24 hour settings`() {
        assertEquals("09:41", clockTimeText(9, 41, true))
        assertEquals("21:05", clockTimeText(21, 5, true))
        assertEquals("9:05", clockTimeText(21, 5, false))
        assertEquals("12:00", clockTimeText(0, 0, false))
        assertEquals("00:00", clockTimeText(0, 0, true))
    }

    @Test
    fun `words clock rounds to five minutes`() {
        assertEquals("nine" to "o'clock", clockWords(9, 1))
        assertEquals("quarter past" to "nine", clockWords(9, 14))
        assertEquals("half past" to "nine", clockWords(21, 30))
        assertEquals("twenty to" to "ten", clockWords(9, 41))
        assertEquals("ten" to "o'clock", clockWords(9, 58))
        assertEquals("twelve" to "o'clock", clockWords(23, 59))
    }

    @Test
    fun `date formats are valid patterns`() {
        val day = java.time.LocalDate.of(2026, 12, 10)
        DateStyle.entries.forEach { style ->
            val text = day.format(java.time.format.DateTimeFormatter.ofPattern(style.pattern, java.util.Locale.ENGLISH))
            assertTrue(text.isNotBlank())
        }
        assertEquals("10/12", day.format(java.time.format.DateTimeFormatter.ofPattern(DateStyle.NUMERIC.pattern)))
    }

    @Test
    fun `every built-in wallpaper has its own theme`() {
        assertEquals(46, PresetArtwork.entries.size)
        assertEquals(PresetArtwork.entries.size, LOOK_PRESETS.size)
        for (preset in LOOK_PRESETS) {
            val applied = preset.applyTo(com.glasslauncher.data.model.LauncherSettings())
            assertEquals(listOf(preset), LOOK_PRESETS.filter { it.applyTo(applied) == applied })
        }
        assertEquals(LOOK_PRESETS.size, LOOK_PRESETS.map { it.name }.toSet().size)
        assertEquals(PresetArtwork.entries.toSet(), LOOK_PRESETS.map { it.artwork }.toSet())
    }

    @Test
    fun `live studio exposes all visual customization tabs`() {
        val tabs = com.glasslauncher.ui.settings.StudioTab.entries
        assertEquals(10, tabs.size)
        assertEquals(tabs.size, tabs.map { it.labelRes }.toSet().size)
    }

    @Test
    fun `morphological glyph outline hollows solid icons and keeps edges crisp`() {
        val w = 24
        val h = 24
        val alpha = IntArray(w * h)
        // Solid 12x12 filled square centered at (6..17, 6..17)
        for (y in 6..17) {
            for (x in 6..17) {
                alpha[y * w + x] = 255
            }
        }
        val outline = com.glasslauncher.system.extractOutlineAlpha(alpha, w, h, radius = 2)
        // Deep center must be hollow (0)
        assertEquals(0, outline[12 * w + 12])
        // Far outside must remain transparent (0)
        assertEquals(0, outline[0])
        // Border pixel must be crisp opaque (255)
        assertEquals(255, outline[6 * w + 12])
        assertEquals(255, outline[12 * w + 6])
    }

    @Test
    fun `new icon styles, fine-tune settings, media styles, and widgets round-trip cleanly`() {
        assertEquals(7, com.glasslauncher.data.model.MediaPlayerStyle.entries.size)
        assertEquals(10, com.glasslauncher.data.model.WidgetType.entries.size)
        assertTrue(com.glasslauncher.data.model.IconFilterStyle.entries.containsAll(
            listOf(
                com.glasslauncher.data.model.IconFilterStyle.LUX_DARK,
                com.glasslauncher.data.model.IconFilterStyle.LINEBIT,
                com.glasslauncher.data.model.IconFilterStyle.PURE_LINE,
                com.glasslauncher.data.model.IconFilterStyle.PASTEL_SOFT
            )
        ))
        val custom = com.glasslauncher.data.model.LauncherSettings(
            iconFilterStyle = com.glasslauncher.data.model.IconFilterStyle.LUX_DARK,
            iconBgAlpha = 0.55f,
            iconGlyphScale = 1.15f,
            iconColorMode = com.glasslauncher.data.model.IconColorMode.ACCENT,
            appLabelBold = true,
            appLabelUppercase = true,
            mediaPlayerStyle = com.glasslauncher.data.model.MediaPlayerStyle.TAPE_DECK
        )
        val restored = custom.toSnapshot().applyTo(com.glasslauncher.data.model.LauncherSettings(), visualOnly = true)
        assertEquals(com.glasslauncher.data.model.IconFilterStyle.LUX_DARK, restored.iconFilterStyle)
        assertEquals(0.55f, restored.iconBgAlpha, 0.001f)
        assertEquals(1.15f, restored.iconGlyphScale, 0.001f)
        assertEquals(com.glasslauncher.data.model.IconColorMode.ACCENT, restored.iconColorMode)
        assertTrue(restored.appLabelBold)
        assertTrue(restored.appLabelUppercase)
        assertEquals(com.glasslauncher.data.model.MediaPlayerStyle.TAPE_DECK, restored.mediaPlayerStyle)
    }

    @Test
    fun `mixing a theme changes only the chosen group`() {
        val base = LauncherSettings(iconPackPackage = "custom", quickNote = "keep", appLabelBold = true)
        val theme = LOOK_PRESETS.first { it.artwork == PresetArtwork.ORBITAL_DAWN }
        assertEquals(base.copy(font = theme.font), theme.applyTo(base, ThemePart.FONT))
        assertEquals(base.copy(iconPackPackage = null, iconFilterStyle = theme.iconFilter,
            iconShape = theme.iconShape), theme.applyTo(base, ThemePart.ICONS))
        assertEquals(base.copy(clockStyle = theme.clockStyle, clockSizeScale = theme.clockSizeScale,
            clockAlignment = theme.clockAlignment, clockBold = theme.clockBold), theme.applyTo(base, ThemePart.CLOCK))
        ThemePart.entries.forEach { part ->
            val applied = theme.applyTo(base, part)
            assertEquals("keep", applied.quickNote)
            assertTrue(applied.appLabelBold)
            assertEquals(applied, theme.applyTo(applied, part))
        }
    }

    @Test
    fun `week strip follows local week boundaries across new year`() {
        val jan = java.time.LocalDate.of(2026, 1, 1)
        assertEquals(jan.minusDays(3), com.glasslauncher.ui.widgets.weekStart(jan, java.util.Locale.UK))
        assertEquals(jan.minusDays(4), com.glasslauncher.ui.widgets.weekStart(jan, java.util.Locale.US))
        assertEquals(jan.minusDays(4), com.glasslauncher.ui.widgets.weekStart(jan.minusDays(4), java.util.Locale.US))
    }

    @Test
    fun `both minimal players and new clock and shape settings survive sharing`() {
        for (player in listOf("MINIMAL", "MINIMAL_WAVE")) {
            val file = SavedTheme("id", "Night", 0L, clockStyle = "MATRIX",
                iconShape = "CLOVER", mediaPlayerStyle = player, homeTopSpacerDp = -12).shareJson()
            val restored = parseSharedTheme(file).visualSettings(LauncherSettings())
            assertEquals(player, restored.mediaPlayerStyle.name)
            assertEquals(ClockStyle.MATRIX, restored.clockStyle)
            assertEquals(IconShapeStyle.CLOVER, restored.iconShape)
            assertEquals(-12, restored.homeTopSpacerDp)
        }
    }

    @Test
    fun `themes use icons that match them`() {
        // No theme falls back to plain app icons, and no two themes share the same icon look
        assertTrue(LOOK_PRESETS.none { it.iconFilter == com.glasslauncher.data.model.IconFilterStyle.ORIGINAL })
        val looks = LOOK_PRESETS.map { it.iconFilter to it.iconShape }
        assertEquals(looks.size, looks.toSet().size)
    }

    // --- Translations ---

    private val supportedLanguages = listOf("nl", "fr", "de")

    /** name -> text for every <string>, <plurals> item and <string-array> item in one strings.xml. */
    private fun readStrings(folder: String): Map<String, String> {
        val file = java.io.File("src/main/res/$folder/strings.xml")
        assertTrue("missing $folder/strings.xml", file.exists())
        val doc = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
        val out = linkedMapOf<String, String>()
        val strings = doc.getElementsByTagName("string")
        for (i in 0 until strings.length) {
            val el = strings.item(i) as org.w3c.dom.Element
            if (el.getAttribute("translatable") == "false") continue
            out[el.getAttribute("name")] = el.textContent
        }
        for (tag in listOf("plurals", "string-array")) {
            val groups = doc.getElementsByTagName(tag)
            for (i in 0 until groups.length) {
                val el = groups.item(i) as org.w3c.dom.Element
                val items = el.getElementsByTagName("item")
                for (j in 0 until items.length) {
                    val item = items.item(j) as org.w3c.dom.Element
                    val qty = item.getAttribute("quantity").ifBlank { j.toString() }
                    out["${el.getAttribute("name")}#$qty"] = item.textContent
                }
            }
        }
        return out
    }

    private fun placeholders(text: String): List<String> =
        Regex("%\\d+\\$[sd]").findAll(text).map { it.value }.sorted().toList()

    @Test
    fun `every string is translated in every language`() {
        val english = readStrings("values").keys.filterNot { it.endsWith("#one") }.toSet()
        supportedLanguages.forEach { lang ->
            val translated = readStrings("values-$lang").keys.filterNot { it.endsWith("#one") || it.endsWith("#few") || it.endsWith("#many") }.toSet()
            assertEquals("values-$lang is missing: ${english - translated}", emptySet<String>(), english - translated)
            assertEquals("values-$lang has extra: ${translated - english}", emptySet<String>(), translated - english)
        }
    }

    @Test
    fun `translations keep the same placeholders`() {
        val english = readStrings("values")
        supportedLanguages.forEach { lang ->
            readStrings("values-$lang").forEach { (key, text) ->
                val base = english[key] ?: english[key.substringBefore("#") + "#other"] ?: return@forEach
                assertEquals("placeholders differ in values-$lang/$key", placeholders(base), placeholders(text))
            }
        }
    }

    @Test
    fun `words clock speaks dutch`() {
        val hours = listOf("twaalf", "een", "twee", "drie", "vier", "vijf", "zes", "zeven", "acht", "negen", "tien", "elf")
        val templates = listOf(
            "{h}|uur|0", "vijf over|{h}|0", "tien over|{h}|0", "kwart over|{h}|0", "tien voor half|{h}|1", "vijf voor half|{h}|1",
            "half|{h}|1", "vijf over half|{h}|1", "tien over half|{h}|1", "kwart voor|{h}|1", "tien voor|{h}|1", "vijf voor|{h}|1"
        )
        assertEquals("half" to "tien", clockWords(9, 30, hours, templates))
        assertEquals("kwart over" to "negen", clockWords(9, 15, hours, templates))
        assertEquals("tien" to "uur", clockWords(9, 59, hours, templates))
    }

    @Test
    fun `upcoming calendar events are grouped by day in chronological order`() {
        assertTrue(groupCalendarEventsByDay(emptyList()).isEmpty())

        val events = listOf(
            CalendarEventInfo(1L, "Standup", 1000L, 2000L, isToday = true, dayLabel = "Today", timeLabel = "09:00", metaLabel = "in 1h"),
            CalendarEventInfo(2L, "Lunch", 3000L, 4000L, isToday = true, dayLabel = "Today", timeLabel = "12:00", metaLabel = "in 4h"),
            CalendarEventInfo(3L, "Review", 5000L, 6000L, isToday = false, dayLabel = "Tomorrow", timeLabel = "10:00", metaLabel = "Tomorrow"),
            CalendarEventInfo(4L, "Demo", 7000L, 8000L, isToday = false, dayLabel = "Mon, 14 Dec", timeLabel = "14:00", metaLabel = "Mon, 14 Dec")
        )

        val groups = groupCalendarEventsByDay(events)
        assertEquals(listOf("Today", "Tomorrow", "Mon, 14 Dec"), groups.map { it.dayLabel })
        assertEquals(listOf(true, false, false), groups.map { it.isToday })
        assertEquals(listOf(1000L, 5000L, 7000L), groups.map { it.firstStartMillis })
        assertEquals(listOf(2, 1, 1), groups.map { it.events.size })
        assertEquals(listOf("Standup", "Lunch"), groups[0].events.map { it.title })

        // Ongoing event detection (inclusive start, exclusive end)
        assertFalse(isEventOngoing(events[0], 999L))
        assertTrue(isEventOngoing(events[0], 1000L))
        assertTrue(isEventOngoing(events[0], 1500L))
        assertFalse(isEventOngoing(events[0], 2000L))
    }

    @Test
    fun `backup v2 round-trips all user settings while preserving device flags`() {
        val custom = LauncherSettings(
            wallpaperDimAlpha = 0.25f,
            parallaxEnabled = false,
            parallaxIntensity = 0.4f,
            glassBlurRadiusDp = 18f,
            glassTintAlpha = 0.22f,
            specularBorderAlpha = 0.7f,
            widgetStackHeightDp = 110,
            mediaPlayerStyle = MediaPlayerStyle.ALBUM_BACKDROP,
            mediaCardBackground = false,
            font = LauncherFont.SPACE_GROTESK,
            clockStyle = ClockStyle.WORDS,
            clockSizeScale = 1.25f,
            use24HourClock = false,
            depthClockEnabled = true,
            clockBold = true,
            clockAlignment = HomeAlignment.CENTER,
            showDateInHeader = false,
            showWeatherInHeader = true,
            weatherPosition = WeatherPosition.INLINE,
            weatherDetail = WeatherDetail.WIND,
            dateStyle = DateStyle.NUMERIC,
            autoWallpaperColors = false,
            swipeLeftPackage = "com.example.camera",
            swipeRightPackage = "com.example.notes",
            weatherCityName = "Amsterdam",
            weatherCityLat = 52.3676,
            weatherCityLon = 4.9041,
            showStatusBar = false,
            clockLaunchPackage = "com.example.alarm",
            iconPackPackage = "com.example.icons",
            iconFilterStyle = IconFilterStyle.STICKER,
            iconShape = IconShapeStyle.HEXAGON,
            iconSizeDp = 44,
            appLabelSizeSp = 18,
            appListSpacingDp = 10,
            homeAlignment = HomeAlignment.CENTER,
            homeLayoutStyle = HomeLayoutStyle.TWO_COLUMN,
            clockTopPaddingDp = 52,
            widgetGapDp = 20,
            homeTopSpacerDp = 16,
            showAppLabels = false,
            showNotificationPreviews = false,
            hideMediaWhenIdle = false,
            hapticFeedbackEnabled = false,
            swipeDownAction = SwipeDownAction.LOCK_SCREEN,
            drawerAutoKeyboard = true,
            drawerShowRecents = false,
            drawerOnlineSearch = false,
            calendarPillEnabled = false,
            showNextAlarm = false,
            autoHideAlphabet = false,
            useMostUsedApps = true,
            doubleTapToLock = false,
            onboardingCompleted = false,
            lastSeenVersionCode = 1,
            palette = GlassPalette(tintArgb = 0xFF1A2230, accentArgb = 0xFFFF7A90, isDarkWallpaper = true)
        )

        val dto = createBackupDto(
            settings = custom,
            favorites = listOf(BackupFavoriteDto("pkg/cls", 0, "Phone")),
            hiddenKeys = listOf("pkg/hidden")
        )
        val decoded = decodeBackup(encodeBackup(dto))
        assertEquals(2, decoded.version)
        assertEquals(1, decoded.favorites.size)
        assertEquals(listOf("pkg/hidden"), decoded.hiddenKeys)

        val deviceBase = LauncherSettings(onboardingCompleted = true, lastSeenVersionCode = 18)
        val restored = decoded.restoreSettings(deviceBase)
        assertEquals(custom.copy(onboardingCompleted = true, lastSeenVersionCode = 18), restored)
    }

    @Test
    fun `backup v1 JSON still imports cleanly without wiping newer settings`() {
        val legacyJson = """
            {
              "version": 1,
              "wallpaperDimAlpha": 0.30,
              "parallaxEnabled": false,
              "glassBlurRadiusDp": 16.0,
              "glassTintAlpha": 0.18,
              "specularBorderAlpha": 0.60,
              "widgetStackHeightDp": 104,
              "mediaPlayerStyle": "CLASSIC_GLASS",
              "iconPackPackage": "com.legacy.pack",
              "autoHideAlphabet": false,
              "favorites": [],
              "hiddenKeys": ["pkg/a"]
            }
        """.trimIndent()

        val base = LauncherSettings(
            clockStyle = ClockStyle.NEON_GLOW,
            weatherCityName = "Ghent",
            swipeLeftPackage = "com.example.cam"
        )
        val restored = decodeBackup(legacyJson).restoreSettings(base)
        assertEquals(0.30f, restored.wallpaperDimAlpha, 0.001f)
        assertFalse(restored.parallaxEnabled)
        assertEquals(16f, restored.glassBlurRadiusDp, 0.001f)
        assertEquals(MediaPlayerStyle.CLASSIC_GLASS, restored.mediaPlayerStyle)
        assertEquals("com.legacy.pack", restored.iconPackPackage)
        assertFalse(restored.autoHideAlphabet)
        // Newer settings untouched by v1 backup stay intact
        assertEquals(ClockStyle.NEON_GLOW, restored.clockStyle)
        assertEquals("Ghent", restored.weatherCityName)
        assertEquals("com.example.cam", restored.swipeLeftPackage)
    }

    @Test
    fun `theme sharing excludes local files and preserves layout without changing gestures`() {
        val theme = SavedTheme(
            id = "private-id", name = "Coast", createdAt = 123L,
            wallpaperPath = "/photos/private.webp", iconPackPackage = "private.pack",
            clockTopPaddingDp = 60, widgetGapDp = 32, homeTopSpacerDp = 20,
            widgetStackHeightDp = 120, showDateInHeader = false, depthClockEnabled = true
        )
        val raw = theme.shareJson()
        assertFalse(raw.contains("private"))
        val imported = parseSharedTheme(raw)
        assertTrue(imported.id != theme.id)
        assertTrue(imported.id != parseSharedTheme(raw).id)
        val current = LauncherSettings(swipeRightPackage = "my.app")
        val restored = imported.visualSettings(current)
        assertEquals(60, restored.clockTopPaddingDp)
        assertEquals(32, restored.widgetGapDp)
        assertEquals(20, restored.homeTopSpacerDp)
        assertEquals(120, restored.widgetStackHeightDp)
        assertFalse(restored.showDateInHeader)
        assertTrue(restored.depthClockEnabled)
        assertEquals("my.app", restored.swipeRightPackage)
        val legacy = SavedTheme("old", "Old", 0L).visualSettings(restored)
        assertTrue(legacy.depthClockEnabled)
        assertEquals(60, legacy.clockTopPaddingDp)
    }

    @Test
    fun `invalid theme files cannot inject paths or unsafe dimensions`() {
        val theme = SavedTheme("id", "Sea", 0L)
        val raw = theme.shareJson()
        for (invalid in listOf(
            raw.replace("\"theme\":{", "\"theme\":{\"wallpaperPath\":\"/fake\","),
            theme.copy(iconSizeDp = -1).shareJson(),
            raw.replace("Version\":1", "Version\":2"),
            encodeSavedThemes(listOf(theme)), "x".repeat(17000)
        )) {
            assertTrue(runCatching { parseSharedTheme(invalid) }.isFailure)
        }
    }

    @Test
    fun `saved theme visual snapshot preserves behavior settings and handles legacy JSON`() {
        val theme = SavedTheme(
            id = "t1",
            name = "Night",
            createdAt = 123L,
            font = LauncherFont.JETBRAINS_MONO.name,
            clockStyle = ClockStyle.SPLIT_ACCENT.name,
            dateStyle = DateStyle.LONG.name,
            mediaCardBackground = false,
            iconFilterStyle = IconFilterStyle.DUOTONE.name,
            iconShape = IconShapeStyle.LEAF.name,
            homeAlignment = HomeAlignment.RIGHT.name,
            paletteTintArgb = 0xFF0A0F14,
            paletteAccentArgb = 0xFF38BDF8
        )
        val roundTripped = decodeSavedThemes(encodeSavedThemes(listOf(theme)))
        assertEquals(listOf(theme), roundTripped)
        assertTrue(decodeSavedThemes("not valid json {{{").isEmpty())

        val current = LauncherSettings(
            autoWallpaperColors = true,
            swipeLeftPackage = "com.example.cam",
            weatherCityName = "Utrecht",
            doubleTapToLock = false,
            onboardingCompleted = true
        )
        val applied = theme.toVisualSnapshot().applyTo(current, visualOnly = true)
        assertEquals(LauncherFont.JETBRAINS_MONO, applied.font)
        assertEquals(ClockStyle.SPLIT_ACCENT, applied.clockStyle)
        assertEquals(DateStyle.LONG, applied.dateStyle)
        assertFalse(applied.mediaCardBackground)
        assertEquals(IconFilterStyle.DUOTONE, applied.iconFilterStyle)
        assertEquals(IconShapeStyle.LEAF, applied.iconShape)
        assertEquals(HomeAlignment.RIGHT, applied.homeAlignment)
        assertFalse(applied.autoWallpaperColors)
        // Non-visual settings stay untouched
        assertEquals("com.example.cam", applied.swipeLeftPackage)
        assertEquals("Utrecht", applied.weatherCityName)
        assertFalse(applied.doubleTapToLock)
        assertTrue(applied.onboardingCompleted)
    }

    @Test
    fun `glass dialog tokens clamp extreme blur and tint values safely`() {
        val low = LauncherSettings(glassBlurRadiusDp = 0f, glassTintAlpha = 0f)
        val high = LauncherSettings(glassBlurRadiusDp = 50f, glassTintAlpha = 0.9f)
        assertEquals(8f, GlassDialogTokens.blurRadius(low).value, 0.01f)
        assertEquals(24f, GlassDialogTokens.blurRadius(high).value, 0.01f)
        assertEquals(0.16f, GlassDialogTokens.tintAlpha(low), 0.001f)
        assertEquals(0.44f, GlassDialogTokens.tintAlpha(high), 0.001f)
    }

    @Test
    fun `hidden apps only appear in drawer search on exact name match`() {
        val visible = listOf(
            AppInfo("pkg/notes", "pkg.notes", "Main", 0L, "Notes", 'N')
        )
        val hidden = listOf(
            AppInfo("pkg/vault", "pkg.vault", "Main", 0L, "Vault", 'V')
        )
        // Partial match must NOT reveal hidden app
        assertTrue(rankAppMatches(visible, "vau", hidden).isEmpty())
        assertTrue(rankAppMatches(visible, "vaul", hidden).isEmpty())
        // Exact match (case-insensitive, trimmed) reveals it cleanly
        val exact = rankAppMatches(visible, "  vault ", hidden)
        assertEquals(listOf("Vault"), exact.map { it.label })
    }

    @Test
    fun `home row horizontal swipe routes cleanly between folder, notification dismiss, and home gestures`() {
        // Folder row always opens folder on swipe right
        assertEquals(
            RowHorizontalSwipeAction.OPEN_FOLDER,
            resolveHomeRowHorizontalSwipe(100f, 68f, hasFolder = true, hasInlineNotification = false, hasHomeSwipeLeft = true, hasHomeSwipeRight = true)
        )
        // Row with an active notification opens its notification/popup sheet on swipe right even if Home swipe-right is set
        assertEquals(
            RowHorizontalSwipeAction.OPEN_FOLDER,
            resolveHomeRowHorizontalSwipe(100f, 68f, hasFolder = false, hasInlineNotification = true, hasHomeSwipeLeft = true, hasHomeSwipeRight = true)
        )
        // Quiet non-folder row delegates swipe right to Home swipe-right shortcut when configured
        assertEquals(
            RowHorizontalSwipeAction.HOME_SWIPE_RIGHT,
            resolveHomeRowHorizontalSwipe(100f, 68f, hasFolder = false, hasInlineNotification = false, hasHomeSwipeLeft = true, hasHomeSwipeRight = true)
        )
        // Non-folder row without Home swipe-right still opens popup folder sheet
        assertEquals(
            RowHorizontalSwipeAction.OPEN_FOLDER,
            resolveHomeRowHorizontalSwipe(100f, 68f, hasFolder = false, hasInlineNotification = false, hasHomeSwipeLeft = false, hasHomeSwipeRight = false)
        )
        // Swipe left dismisses inline notification first when present
        assertEquals(
            RowHorizontalSwipeAction.DISMISS_NOTIFICATION,
            resolveHomeRowHorizontalSwipe(-100f, 68f, hasFolder = false, hasInlineNotification = true, hasHomeSwipeLeft = true, hasHomeSwipeRight = false)
        )
        // Swipe left delegates to Home swipe-left shortcut when row has no inline notification
        assertEquals(
            RowHorizontalSwipeAction.HOME_SWIPE_LEFT,
            resolveHomeRowHorizontalSwipe(-100f, 68f, hasFolder = false, hasInlineNotification = false, hasHomeSwipeLeft = true, hasHomeSwipeRight = false)
        )
        // Small drag below threshold does nothing
        assertEquals(
            RowHorizontalSwipeAction.NONE,
            resolveHomeRowHorizontalSwipe(-30f, 68f, hasFolder = false, hasInlineNotification = true, hasHomeSwipeLeft = true, hasHomeSwipeRight = true)
        )
    }

    @Test
    fun `depth clock cutout validator rejects empty, solid, or bottom-only masks`() {
        // Normal foreground subject reaching into upper half
        assertTrue(isValidDepthCutout(opaqueFraction = 0.28f, topHalfOpaqueFraction = 0.08f))
        // Empty or near-empty mask
        assertFalse(isValidDepthCutout(opaqueFraction = 0.01f, topHalfOpaqueFraction = 0.01f))
        // Solid full-screen mask that would completely obscure the clock
        assertFalse(isValidDepthCutout(opaqueFraction = 0.92f, topHalfOpaqueFraction = 0.80f))
        // Subject only at the very bottom (never overlaps the clock)
        assertFalse(isValidDepthCutout(opaqueFraction = 0.25f, topHalfOpaqueFraction = 0.001f))
    }

    @Test
    fun `depth wallpaper placement centers Android wallpaper max scale`() {
        val (offset, size) = computeDepthWallpaperPlacement(
            screenSize = androidx.compose.ui.unit.IntSize(1080, 2400),
            wallpaperScale = 1.10f
        )
        assertEquals(1188, size.width)
        assertEquals(2640, size.height)
        assertEquals(-54, offset.x)
        assertEquals(-120, offset.y)
    }

    @Test
    fun `bold clock toggle upgrades weights across every clock style`() {
        assertEquals(androidx.compose.ui.text.font.FontWeight.Light, resolveClockWeight(androidx.compose.ui.text.font.FontWeight.Light, bold = false))
        assertEquals(androidx.compose.ui.text.font.FontWeight.Bold, resolveClockWeight(androidx.compose.ui.text.font.FontWeight.Light, bold = true))
        assertEquals(androidx.compose.ui.text.font.FontWeight.Bold, resolveClockWeight(androidx.compose.ui.text.font.FontWeight.SemiBold, bold = true))
        assertEquals(androidx.compose.ui.text.font.FontWeight.ExtraBold, resolveClockWeight(androidx.compose.ui.text.font.FontWeight.Bold, bold = true))
    }

    @Test
    fun `standalone folders match frameless Glyph and Sticker icon styles`() {
        assertTrue(isFramelessFolderStyle(IconFilterStyle.GLYPH))
        assertTrue(isFramelessFolderStyle(IconFilterStyle.STICKER))
        assertFalse(isFramelessFolderStyle(IconFilterStyle.GLASS))
        assertFalse(isFramelessFolderStyle(IconFilterStyle.KEYCAP))
        assertFalse(isFramelessFolderStyle(IconFilterStyle.DUOTONE))
    }

    @Test
    fun `built-in themes cover all 4 home layout styles and all 3 clock alignments`() {
        assertEquals(HomeLayoutStyle.entries.toSet(), LOOK_PRESETS.map { it.homeLayoutStyle }.toSet())
        assertEquals(HomeAlignment.entries.toSet(), LOOK_PRESETS.map { it.clockAlignment }.toSet())
    }

    @Test
    fun `procedural icon styles include new tactile looks and deterministic brand fallback colors`() {
        val required = setOf(
            IconFilterStyle.COLOR_GLASS,
            IconFilterStyle.LIGHTNING,
            IconFilterStyle.OIL_PAINT,
            IconFilterStyle.LIQUID_CHROME,
            IconFilterStyle.CLAY_3D,
            IconFilterStyle.HOLO_PRISM
        )
        assertTrue(IconFilterStyle.entries.containsAll(required))
        val c1 = fallbackBrandColor("com.example.alpha")
        val c2 = fallbackBrandColor("com.example.alpha")
        assertEquals(c1, c2)
        assertEquals(0xFF000000L, c1 and 0xFF000000L)
    }

    @Test
    fun `active wallpaper preview skips stale history for live or external wallpapers`() {
        assertTrue(com.glasslauncher.data.repository.shouldUseHistoryWallpaper(isLiveWallpaper = false, currentSystemWallpaperId = 42, lastAppliedWallpaperId = 42))
        // Live wallpaper active: never show old static history photo
        assertFalse(com.glasslauncher.data.repository.shouldUseHistoryWallpaper(isLiveWallpaper = true, currentSystemWallpaperId = 42, lastAppliedWallpaperId = 42))
        // System wallpaper changed outside Orvyn
        assertFalse(com.glasslauncher.data.repository.shouldUseHistoryWallpaper(isLiveWallpaper = false, currentSystemWallpaperId = 43, lastAppliedWallpaperId = 42))
        // No wallpaper applied via Orvyn yet
        assertFalse(com.glasslauncher.data.repository.shouldUseHistoryWallpaper(isLiveWallpaper = false, currentSystemWallpaperId = 42, lastAppliedWallpaperId = -1))
    }
}
