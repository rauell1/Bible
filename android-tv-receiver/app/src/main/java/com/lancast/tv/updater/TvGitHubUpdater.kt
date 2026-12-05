package com.lancast.tv.updater

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.lancast.tv.BuildConfig
import org.json.JSONArray
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors

class TvGitHubUpdater(private val activity: Activity, private val status: (String) -> Unit) : AutoCloseable {
    private val executor = Executors.newSingleThreadExecutor()
    @Volatile private var busy = false
    private fun read(url: String, limit: Long, sink: (ByteArray, Int) -> Unit) {
        require(url.startsWith("https://")) { "HTTPS required" }
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.setRequestProperty("User-Agent", "LanCast-TV/${BuildConfig.VERSION_NAME}")
        connection.connectTimeout = 15_000; connection.readTimeout = 20_000
        try {
            check(connection.responseCode == 200) { "GitHub HTTP ${connection.responseCode}" }
            connection.inputStream.use { input ->
                val buffer = ByteArray(16384); var total = 0L
                while (true) {
                    if (Thread.currentThread().isInterrupted) throw java.io.InterruptedIOException("Update cancelled")
                    val count = input.read(buffer); if (count < 0) break
                    total += count; check(total <= limit) { "Download exceeds limit" }; sink(buffer, count)
                }
            }
        } finally { connection.disconnect() }
    }
    private fun text(url: String, limit: Long): String {
        val output = java.io.ByteArrayOutputStream()
        read(url, limit) { bytes, count -> output.write(bytes, 0, count) }
        return output.toString("UTF-8")
    }
    fun check() {
        if (busy) return
        busy = true
        executor.execute {
            try {
                status("Checking GitHub Releases…")
                val releases = JSONArray(text("https://api.github.com/repos/${BuildConfig.RELEASE_REPO}/releases?per_page=20", 2_000_000))
                val release = (0 until releases.length()).map { releases.getJSONObject(it) }.firstOrNull { r ->
                    !r.optBoolean("prerelease") && (0 until r.getJSONArray("assets").length()).any {
                        r.getJSONArray("assets").getJSONObject(it).getString("name").startsWith("LanCast-TV-")
                    }
                } ?: error("No LanCast release available")
                val assets = release.getJSONArray("assets")
                val all = (0 until assets.length()).map { assets.getJSONObject(it) }
                val abi = if (Build.SUPPORTED_ABIS.contains("arm64-v8a")) "arm64-v8a" else "armeabi-v7a"
                val asset = all.firstOrNull { it.getString("name") == "LanCast-TV-$abi.apk" }
                    ?: all.first { it.getString("name") == "LanCast-TV-universal.apk" }
                val checksums = all.first { it.getString("name") == "SHA256SUMS.txt" }
                val name = asset.getString("name")
                val expected = text(checksums.getString("browser_download_url"), 65536).lineSequence()
                    .map { it.trim().split(Regex("\\s+"), limit = 2) }
                    .first { it.size == 2 && it[1].removePrefix("*") == name }[0]
                val directory = File(activity.cacheDir, "updates").apply { mkdirs() }
                val file = File(directory, "LanCast-TV.apk")
                status("Downloading $name…")
                val digest = MessageDigest.getInstance("SHA-256")
                file.outputStream().use { output -> read(asset.getString("browser_download_url"), 150_000_000) { bytes, count ->
                    output.write(bytes, 0, count); digest.update(bytes, 0, count)
                } }
                check(digest.digest().joinToString("") { "%02x".format(it) }.equals(expected, true)) { "Checksum mismatch" }
                @Suppress("DEPRECATION")
                val info = activity.packageManager.getPackageArchiveInfo(file.path, 0) ?: error("Invalid APK")
                check(info.packageName == BuildConfig.APPLICATION_ID) { "Unexpected application" }
                @Suppress("DEPRECATION")
                val newer = if (Build.VERSION.SDK_INT >= 28) info.longVersionCode > BuildConfig.VERSION_CODE else info.versionCode > BuildConfig.VERSION_CODE
                if (!newer) { status("You’re up to date (${BuildConfig.VERSION_NAME})"); file.delete() }
                else activity.runOnUiThread {
                    if (activity.isFinishing || activity.isDestroyed) return@runOnUiThread
                    runCatching {
                        if (Build.VERSION.SDK_INT >= 26 && !activity.packageManager.canRequestPackageInstalls()) {
                            status("Allow updates from LanCast, then check again")
                            activity.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:${activity.packageName}")))
                        } else {
                            val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.files", file)
                            activity.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(uri, "application/vnd.android.package-archive")
                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
                            status("Confirm the update in Android’s installer")
                        }
                    }.onFailure { status("Installer: ${it.message}") }
                }
            } catch (e: Exception) { status("Update: ${e.message}") }
            finally { busy = false }
        }
    }
    override fun close() { executor.shutdownNow() }
}
