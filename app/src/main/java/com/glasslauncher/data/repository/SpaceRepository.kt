package com.glasslauncher.data.repository

import android.content.Context
import androidx.room.withTransaction
import com.glasslauncher.data.local.LauncherDatabase
import com.glasslauncher.data.local.SettingsDataStore
import com.glasslauncher.data.model.*
import com.glasslauncher.system.IconPackManager
import com.glasslauncher.ui.settings.PresetArtwork
import com.glasslauncher.ui.wallpaper.PresetWallpaperRenderer
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

enum class HomeSpace { PERSONAL, WORK, PLAY, SLEEP }

@Serializable
internal data class SpaceSnapshot(
    val settings: LauncherSettingsSnapshot,
    val favorites: List<FavoriteAppEntity>,
    val cards: List<String>,
    val artwork: String? = null
) {
    // Device permissions, gestures, weather location and drawer behavior are shared.
    fun restore(base: LauncherSettings): LauncherSettings {
        val visual = settings.applyTo(base, visualOnly = true)
        val layout = settings.applyTo(base)
        return visual.copy(
            autoWallpaperColors = layout.autoWallpaperColors,
            clockTopPaddingDp = layout.clockTopPaddingDp, widgetGapDp = layout.widgetGapDp,
            homeTopSpacerDp = layout.homeTopSpacerDp, showDateInHeader = layout.showDateInHeader,
            widgetStackHeightDp = layout.widgetStackHeightDp, topWidget = layout.topWidget,
            hideMediaWhenIdle = layout.hideMediaWhenIdle, showStatusBar = layout.showStatusBar,
            livingEnabled = layout.livingEnabled, motionDetail = layout.motionDetail,
            motionSpeed = layout.motionSpeed, useMostUsedApps = layout.useMostUsedApps,
            showNotificationPreviews = layout.showNotificationPreviews
        )
    }

    // Android widget IDs stay bound to the host. Only built-in cards are profile-specific.
    fun stack(existing: List<WidgetStackItemEntity>, label: (WidgetType) -> String): List<WidgetStackItemEntity> {
        val android = existing.filter { it.type == WidgetType.APP_WIDGET }.iterator()
        val result = mutableListOf<WidgetStackItemEntity>()
        for (name in cards) {
            val type = WidgetType.entries.find { it.name == name } ?: continue
            if (type == WidgetType.APP_WIDGET) {
                if (android.hasNext()) result.add(android.next())
            } else {
                result.add(WidgetStackItemEntity(type = type, position = 0, label = label(type)))
            }
        }
        android.forEachRemaining { result.add(it) }
        return result.mapIndexed { i, item -> item.copy(position = i) }
    }
}

@Singleton
class SpaceRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val db: LauncherDatabase,
    private val store: SettingsDataStore,
    private val packs: IconPackManager,
    private val wallpapers: WallpaperRepository
) {
    private val prefs = context.getSharedPreferences("home_spaces", Context.MODE_PRIVATE)
    private val current = MutableStateFlow(HomeSpace.entries.find { it.name == prefs.getString("active", null) }
        ?: HomeSpace.PERSONAL)
    val active = current.asStateFlow()
    private val mutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    suspend fun switchTo(target: HomeSpace, includeArtwork: Boolean): Boolean = withContext(Dispatchers.IO) {
        mutex.withLock {
            val source = current.value
            if (source == target) return@withLock true
            val favorites = db.favoriteAppDao()
            val widgets = db.widgetStackDao()
            val base = store.settingsFlow.first()
            val stack = widgets.observeAll().first()
            val before = SpaceSnapshot(base.toSnapshot().copy(weatherCityName = null, weatherCityLat = null,
                weatherCityLon = null), favorites.getAll(), stack.map { it.type.name }, wallpapers.artwork.value?.name)
            val next = prefs.getString(target.name, null)?.let { json.decodeFromString<SpaceSnapshot>(it) }
            check(prefs.edit().putString(source.name, json.encodeToString(before)).commit())
            if (next != null) {
                val restored = next.restore(base)
                val cards = next.stack(stack) { context.getString(com.glasslauncher.ui.widgets.widgetNames.getValue(it)) }
                try {
                    db.withTransaction {
                        before.favorites.forEach { favorites.delete(it.componentKey) }
                        favorites.upsertAll(next.favorites)
                        stack.filter { it.type != WidgetType.APP_WIDGET }.forEach { widgets.delete(it.id) }
                        widgets.upsertAll(cards)
                        store.applySettings(restored)
                        check(prefs.edit().putString("active", target.name).commit())
                    }
                } catch (failure: Exception) {
                    prefs.edit().putString("active", source.name).commit()
                    store.applySettings(base)
                    throw failure
                }
                current.value = target
                packs.loadIconPack(restored.iconPackPackage)
                val art = PresetArtwork.entries.find { it.name == next.artwork }
                if (includeArtwork && art != null && art != wallpapers.artwork.value) {
                    val bitmap = PresetWallpaperRenderer.render(context, art)
                    try {
                        return@withLock wallpapers.applyBitmap(bitmap, home = true, lock = false, artwork = art)
                    } finally {
                        bitmap.recycle()
                    }
                }
            } else {
                // A new space starts as a copy. Nothing on Home needs rewriting.
                check(prefs.edit().putString("active", target.name).commit())
                current.value = target
            }
            true
        }
    }
}
