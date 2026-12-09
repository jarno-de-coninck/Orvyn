package com.glasslauncher.data.repository

import android.content.Context
import android.net.Uri
import com.glasslauncher.data.local.FavoriteAppDao
import com.glasslauncher.data.local.HiddenAppDao
import com.glasslauncher.data.local.SettingsDataStore
import com.glasslauncher.data.model.FavoriteAppEntity
import com.glasslauncher.data.model.HiddenAppEntity
import com.glasslauncher.data.model.MediaPlayerStyle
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
    val version: Int = 1,
    val wallpaperDimAlpha: Float,
    val parallaxEnabled: Boolean,
    val glassBlurRadiusDp: Float,
    val glassTintAlpha: Float,
    val specularBorderAlpha: Float,
    val widgetStackHeightDp: Int,
    val mediaPlayerStyle: String,
    val iconPackPackage: String? = null,
    val autoHideAlphabet: Boolean,
    val favorites: List<BackupFavoriteDto> = emptyList(),
    val hiddenKeys: List<String> = emptyList()
)

@Singleton
class BackupRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsDataStore: SettingsDataStore,
    private val favoriteAppDao: FavoriteAppDao,
    private val hiddenAppDao: HiddenAppDao
) {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    suspend fun exportToUri(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val s = settingsDataStore.settingsFlow.first()
            val favs = favoriteAppDao.getAll().map {
                BackupFavoriteDto(it.componentKey, it.position, it.customLabel, it.folderItemsJson)
            }
            val hidden = hiddenAppDao.observeAll().first().map { it.componentKey }
            val dto = LauncherBackupDto(
                wallpaperDimAlpha = s.wallpaperDimAlpha,
                parallaxEnabled = s.parallaxEnabled,
                glassBlurRadiusDp = s.glassBlurRadiusDp,
                glassTintAlpha = s.glassTintAlpha,
                specularBorderAlpha = s.specularBorderAlpha,
                widgetStackHeightDp = s.widgetStackHeightDp,
                mediaPlayerStyle = s.mediaPlayerStyle.name,
                iconPackPackage = s.iconPackPackage,
                autoHideAlphabet = s.autoHideAlphabet,
                favorites = favs,
                hiddenKeys = hidden
            )
            val payload = json.encodeToString(dto)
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
            val dto = json.decodeFromString<LauncherBackupDto>(raw)

            settingsDataStore.updateGlassStyle(
                blurDp = dto.glassBlurRadiusDp,
                tintAlpha = dto.glassTintAlpha,
                specularAlpha = dto.specularBorderAlpha,
                wallpaperDim = dto.wallpaperDimAlpha,
                widgetHeightDp = dto.widgetStackHeightDp
            )
            settingsDataStore.updateParallax(dto.parallaxEnabled)
            settingsDataStore.updateAutoHideAlphabet(dto.autoHideAlphabet)
            settingsDataStore.updateIconPack(dto.iconPackPackage)
            runCatching { MediaPlayerStyle.valueOf(dto.mediaPlayerStyle) }
                .getOrNull()
                ?.let { settingsDataStore.updateMediaPlayerStyle(it) }

            if (dto.favorites.isNotEmpty()) {
                val existing = favoriteAppDao.getAll()
                existing.forEach { favoriteAppDao.delete(it.componentKey) }
                favoriteAppDao.upsertAll(
                    dto.favorites.map {
                        FavoriteAppEntity(it.componentKey, it.position, it.customLabel, it.folderItemsJson)
                    }
                )
            }
            dto.hiddenKeys.forEach { key ->
                hiddenAppDao.insert(HiddenAppEntity(key))
            }
            true
        }.getOrDefault(false)
    }
}
