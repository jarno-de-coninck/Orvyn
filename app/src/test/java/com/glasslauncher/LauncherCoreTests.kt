package com.glasslauncher

import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.SwipeDownAction
import com.glasslauncher.data.model.WeatherPosition
import com.glasslauncher.data.repository.InstantAnswerRepository
import com.glasslauncher.data.repository.UpdateRepository
import com.glasslauncher.data.repository.isUserUninstallable
import com.glasslauncher.system.GestureNavContractHandler
import com.glasslauncher.data.model.AppInfo
import com.glasslauncher.data.repository.parseGeocodingResults
import com.glasslauncher.data.repository.roundCoordinate
import com.glasslauncher.ui.drawer.computeDrawerScrollEnabled
import com.glasslauncher.ui.drawer.rankAppMatches
import com.glasslauncher.ui.home.shouldQueryOnline
import com.glasslauncher.ui.home.windowBlurRadiusPx
import com.glasslauncher.ui.home.weatherExtraLabel
import com.glasslauncher.ui.home.reorderSteps
import com.glasslauncher.system.customIconFileName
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
import com.glasslauncher.ui.settings.PresetArtwork
import com.glasslauncher.data.model.DateStyle
import com.glasslauncher.ui.glass.glassBaseAlpha
import com.glasslauncher.ui.home.CHANGELOG_ENTRIES
import com.glasslauncher.ui.home.cleanCalendarTitle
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
        assertEquals(25, PresetArtwork.entries.size)
        assertEquals(LOOK_PRESETS.size, LOOK_PRESETS.map { it.name }.toSet().size)
        assertEquals(PresetArtwork.entries.toSet(), LOOK_PRESETS.map { it.artwork }.toSet())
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
}
