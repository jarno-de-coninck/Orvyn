package com.glasslauncher.data.repository

import androidx.compose.runtime.Immutable
import com.glasslauncher.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton

@Immutable
data class UpdateInfo(
    val latestVersion: String,
    val currentVersion: String,
    val releaseNotes: String,
    val apkDownloadUrl: String?,
    val releasePageUrl: String,
    val isUpdateAvailable: Boolean
)

@Singleton
class UpdateRepository @Inject constructor() {

    suspend fun checkForUpdates(): UpdateInfo? = withContext(Dispatchers.IO) {
        val repo = BuildConfig.GITHUB_REPO
        val current = BuildConfig.VERSION_NAME
        runCatching {
            val conn = (URL("https://api.github.com/repos/$repo/releases/latest").openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 4000
                readTimeout = 4000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "GlassLauncher/$current")
            }
            try {
                if (conn.responseCode != 200) return@withContext null
                val json = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val tag = json.optString("tag_name").trim().removePrefix("v").removePrefix("V")
                if (tag.isBlank()) return@withContext null
                val pageUrl = json.optString("html_url").ifBlank { "https://github.com/$repo/releases/latest" }
                val notes = json.optString("body").trim().take(280)

                var apkUrl: String? = null
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            apkUrl = asset.optString("browser_download_url").takeIf { it.isNotBlank() }
                            break
                        }
                    }
                }

                UpdateInfo(
                    latestVersion = tag,
                    currentVersion = current,
                    releaseNotes = notes,
                    apkDownloadUrl = apkUrl,
                    releasePageUrl = pageUrl,
                    isUpdateAvailable = isNewerVersion(tag, current)
                )
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    private fun isNewerVersion(latest: String, current: String): Boolean {
        val lParts = latest.split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val cParts = current.split('.').map { it.filter(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(lParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val l = lParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (l != c) return l > c
        }
        return false
    }
}
