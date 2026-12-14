package com.glasslauncher.data.repository

import android.content.Context
import android.net.Uri
import com.glasslauncher.data.local.FavoriteAppDao
import com.glasslauncher.data.local.HiddenAppDao
import com.glasslauncher.data.local.SettingsDataStore
import com.glasslauncher.data.model.FavoriteAppEntity
import com.glasslauncher.data.model.HiddenAppEntity
import com.glasslauncher.data.model.LauncherSettings
import com.glasslauncher.data.model.LauncherSettingsSnapshot
import com.glasslauncher.data.model.MediaPlayerStyle
import com.glasslauncher.data.model.applyTo
import com.glasslauncher.data.model.toSnapshot
import com.glasslauncher.system.IconPackManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class BackupFavoriteDto(
    val componentKey: String,
    val position: Int,
    val customLabel: String? = null,
    val folderItemsJson: String = "[]"
)

@Serializable
data class LauncherBackupDto(
    val version: Int = 2,
    // Legacy v1 top-level fields kept with defaults for backwards compatibility
    val wallpaperDimAlpha: Float = 0.14f,
    val parallaxEnabled: Boolean = true,
    val glassBlurRadiusDp: Float = 10f,
    val glassTintAlpha: Float = 0.10f,
    val specularBorderAlpha: Float = 0.52f,
    val widgetStackHeightDp: Int = 92,
    val mediaPlayerStyle: String = MediaPlayerStyle.VINYL_STRIP.name,
    val iconPackPackage: String? = null,
    val autoHideAlphabet: Boolean = true,
    // Full v2 settings snapshot shared with SavedThemeRepository / SettingsDataStore.applySettings()
    val settings: LauncherSettingsSnapshot? = null,
    val favorites: List<BackupFavoriteDto> = emptyList(),
    val hiddenKeys: List<String> = emptyList()
)

private val backupJson = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
}

internal fun createBackupDto(
    settings: LauncherSettings,
    favorites: List<BackupFavoriteDto>,
    hiddenKeys: List<String>
): LauncherBackupDto = LauncherBackupDto(
    version = 2,
    wallpaperDimAlpha = settings.wallpaperDimAlpha,
    parallaxEnabled = settings.parallaxEnabled,
    glassBlurRadiusDp = settings.glassBlurRadiusDp,
    glassTintAlpha = settings.glassTintAlpha,
    specularBorderAlpha = settings.specularBorderAlpha,
    widgetStackHeightDp = settings.widgetStackHeightDp,
    mediaPlayerStyle = settings.mediaPlayerStyle.name,
    iconPackPackage = settings.iconPackPackage,
    autoHideAlphabet = settings.autoHideAlphabet,
    settings = settings.toSnapshot(),
    favorites = favorites,
    hiddenKeys = hiddenKeys
)

internal fun encodeBackup(dto: LauncherBackupDto): String = backupJson.encodeToString(dto)

internal fun decodeBackup(raw: String): LauncherBackupDto = backupJson.decodeFromString(raw)

/**
 * Restores a [LauncherBackupDto] (either v1 or v2) onto [base].
 * v2 backups restore all user settings via [LauncherSettingsSnapshot.applyTo];
 * v1 backups fall back to the legacy 9 top-level fields without clobbering newer defaults.
 */
internal fun LauncherBackupDto.restoreSettings(base: LauncherSettings): LauncherSettings {
    if (settings != null) {
        return settings.applyTo(base, visualOnly = false)
    }
    val legacyMedia = runCatching { MediaPlayerStyle.valueOf(mediaPlayerStyle) }
        .getOrDefault(base.mediaPlayerStyle)
    return base.copy(
        wallpaperDimAlpha = wallpaperDimAlpha,
        parallaxEnabled = parallaxEnabled,
        glassBlurRadiusDp = glassBlurRadiusDp,
        glassTintAlpha = glassTintAlpha,
        specularBorderAlpha = specularBorderAlpha,
        widgetStackHeightDp = widgetStackHeightDp,
        mediaPlayerStyle = legacyMedia,
        iconPackPackage = iconPackPackage,
        autoHideAlphabet = autoHideAlphabet
    )
}

@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore,
    private val favoriteAppDao: FavoriteAppDao,
    private val hiddenAppDao: HiddenAppDao,
    private val iconPackManager: IconPackManager
) {
    suspend fun exportToUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val s = settingsDataStore.settingsFlow.first()
            val favs = favoriteAppDao.getAll().map {
                BackupFavoriteDto(it.componentKey, it.position, it.customLabel, it.folderItemsJson)
            }
            val hidden = hiddenAppDao.observeAll().first().map { it.componentKey }
            val dto = createBackupDto(settings = s, favorites = favs, hiddenKeys = hidden)
            val payload = encodeBackup(dto)
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(payload.toByteArray(Charsets.UTF_8))
            } ?: return@withContext false
            true
        }.getOrDefault(false)
    }

    suspend fun importFromUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                ?: return@withContext false
            val dto = decodeBackup(raw)
            val current = settingsDataStore.settingsFlow.first()
            val restored = dto.restoreSettings(current)

            settingsDataStore.applySettings(restored)
            iconPackManager.loadIconPack(restored.iconPackPackage)

            if (dto.favorites.isNotEmpty()) {
                val existing = favoriteAppDao.getAll()
                existing.forEach { favoriteAppDao.delete(it.componentKey) }
                favoriteAppDao.upsertAll(
                    dto.favorites.map {
                        FavoriteAppEntity(it.componentKey, it.position, it.customLabel, it.folderItemsJson)
                    }
                )
            }
            hiddenAppDao.deleteAll()
            dto.hiddenKeys.forEach { key ->
                hiddenAppDao.insert(HiddenAppEntity(key))
            }
            true
        }.getOrDefault(false)
    }
}
