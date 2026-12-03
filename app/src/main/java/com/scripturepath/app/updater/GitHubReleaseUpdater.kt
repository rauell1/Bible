package com.scripturepath.app.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.scripturepath.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.util.concurrent.TimeUnit

@Serializable
data class GitHubRelease(
    @SerialName("tag_name") val tagName: String = "",
    val name: String = "",
    val body: String = "",
    @SerialName("html_url") val htmlUrl: String = "",
    val assets: List<GitHubAsset> = emptyList()
)

@Serializable
data class GitHubAsset(
    val name: String = "",
    @SerialName("browser_download_url") val downloadUrl: String = "",
    val size: Long = 0L
)

sealed class UpdateCheckResult {
    data class UpdateAvailable(
        val latestVersion: String,
        val releaseNotes: String,
        val apkDownloadUrl: String?,
        val releasePageUrl: String
    ) : UpdateCheckResult()

    data class UpToDate(val currentVersion: String) : UpdateCheckResult()
    data class Error(val message: String) : UpdateCheckResult()
}

class GitHubReleaseUpdater(private val context: Context) {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun checkForUpdate(): UpdateCheckResult = withContext(Dispatchers.IO) {
        val owner = BuildConfig.GITHUB_OWNER
        val repo = BuildConfig.GITHUB_REPO
        if (owner == "YOUR_GITHUB_USERNAME" || owner.isBlank()) {
            return@withContext UpdateCheckResult.Error(
                "GitHub repository is not configured yet. Build via GitHub Actions or set githubOwner in gradle.properties."
            )
        }

        val url = "https://api.github.com/repos/$owner/$repo/releases/latest"
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/vnd.github+json")
            .build()

        runCatching {
            client.newCall(request).execute().use { response ->
                if (response.code == 404) {
                    return@withContext UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
                }
                if (!response.isSuccessful) {
                    return@withContext UpdateCheckResult.Error("GitHub API returned HTTP ${response.code}")
                }
                val body = response.body?.string() ?: return@withContext UpdateCheckResult.Error("Empty response")
                val release = json.decodeFromString<GitHubRelease>(body)
                val latestClean = release.tagName.trimStart('v', 'V')
                val currentClean = BuildConfig.VERSION_NAME.trimStart('v', 'V')

                if (isNewerVersion(latestClean, currentClean)) {
                    val apkAssets = release.assets.filter { it.name.endsWith(".apk", ignoreCase = true) }
                    val apkAsset = apkAssets.firstOrNull {
                        it.name.contains("universal", ignoreCase = true) &&
                            !it.name.contains("unsigned", ignoreCase = true)
                    } ?: apkAssets.firstOrNull {
                        it.name.contains("universal", ignoreCase = true)
                    } ?: apkAssets.firstOrNull {
                        !it.name.contains("unsigned", ignoreCase = true)
                    } ?: apkAssets.firstOrNull()

                    UpdateCheckResult.UpdateAvailable(
                        latestVersion = release.tagName,
                        releaseNotes = release.body.ifBlank { "New version available on GitHub Releases." },
                        apkDownloadUrl = apkAsset?.downloadUrl,
                        releasePageUrl = release.htmlUrl
                    )
                } else {
                    UpdateCheckResult.UpToDate(BuildConfig.VERSION_NAME)
                }
            }
        }.getOrElse { e ->
            UpdateCheckResult.Error(e.localizedMessage ?: "Failed to check for updates")
        }
    }

    suspend fun downloadAndInstallApk(downloadUrl: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                !context.packageManager.canRequestPackageInstalls()
            ) {
                val settingsIntent = Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:${context.packageName}")
                ).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(settingsIntent)
                return@runCatching
            }

            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(updatesDir, "scripturepath-update.apk")
            val request = Request.Builder().url(downloadUrl).build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("Download failed: HTTP ${response.code}")
                val body = response.body ?: error("Empty APK body")
                apkFile.outputStream().use { out ->
                    body.byteStream().copyTo(out)
                }
            }

            val uri = FileProvider.getUriForFile(
                context,
                "${BuildConfig.APPLICATION_ID}.fileprovider",
                apkFile
            )
            val installIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(installIntent)
        }
    }

    companion object {
        fun isNewerVersion(latest: String, current: String): Boolean {
            val lParts = latest.split(".").mapNotNull { it.toIntOrNull() }
            val cParts = current.split(".").mapNotNull { it.toIntOrNull() }
            val maxLen = maxOf(lParts.size, cParts.size)
            for (i in 0 until maxLen) {
                val l = lParts.getOrElse(i) { 0 }
                val c = cParts.getOrElse(i) { 0 }
                if (l > c) return true
                if (l < c) return false
            }
            return false
        }
    }
}
