package com.glasslauncher.data.repository

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Immutable
import androidx.core.content.FileProvider
import com.glasslauncher.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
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
class UpdateRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun checkForUpdates(): UpdateInfo? = withContext(Dispatchers.IO) {
        val repo = BuildConfig.GITHUB_REPO
        val current = BuildConfig.VERSION_NAME
        runCatching {
            val conn = (URL("https://api.github.com/repos/$repo/releases/latest").openConnection() as HttpURLConnection).apply {
                instanceFollowRedirects = true
                connectTimeout = 4000
                readTimeout = 4000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Orvyn/$current")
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
                            val url = asset.optString("browser_download_url").takeIf { it.isNotBlank() }
                            if (name.startsWith("Orvyn", ignoreCase = true)) {
                                apkUrl = url
                                break
                            } else if (apkUrl == null) {
                                apkUrl = url
                            }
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

    /**
     * Downloads the release APK straight into app cache and launches Android's native
     * PackageInstaller via FileProvider (no browser redirect needed).
     */
    suspend fun downloadAndInstallApk(
        apkUrl: String,
        onProgress: (Float) -> Unit
    ): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.cacheDir, "updates").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() }
            val outFile = File(dir, "launcher_update.apk")

            // Follow GitHub release redirects cleanly across hosts
            var currentUrl = apkUrl
            var conn: HttpURLConnection
            var hops = 0
            while (true) {
                conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 10000
                    readTimeout = 20000
                    setRequestProperty("User-Agent", "Orvyn/${BuildConfig.VERSION_NAME}")
                }
                val code = conn.responseCode
                if (code in 301..308 && hops < 5) {
                    val loc = conn.getHeaderField("Location") ?: break
                    conn.disconnect()
                    currentUrl = loc
                    hops++
                } else {
                    break
                }
            }

            try {
                if (conn.responseCode != 200) return@withContext false
                val total = conn.contentLengthLong.coerceAtLeast(1L)
                var downloaded = 0L
                val buf = ByteArray(16 * 1024)
                conn.inputStream.use { input ->
                    FileOutputStream(outFile).use { output ->
                        while (true) {
                            val read = input.read(buf)
                            if (read <= 0) break
                            output.write(buf, 0, read)
                            downloaded += read
                            onProgress((downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                }
            } finally {
                conn.disconnect()
            }

            val apkUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(apkUri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
            true
        }.getOrDefault(false)
    }

    companion object {
        internal fun isNewerVersion(latest: String, current: String): Boolean {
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
}
