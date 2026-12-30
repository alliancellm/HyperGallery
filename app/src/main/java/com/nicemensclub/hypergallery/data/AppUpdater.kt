package com.nicemensclub.hypergallery.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext

data class AppUpdateInfo(
    val versionName: String,
    val tagName: String,
    val releaseNotes: String,
    val apkUrl: String,
    val apkFileName: String,
    val apkSizeBytes: Long,
    val htmlUrl: String,
)

object AppUpdater {
    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/alliancellm/HyperGallery/releases/latest"

    suspend fun checkForUpdate(currentVersion: String): AppUpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val conn = (URL(LATEST_RELEASE_API).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 8_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "HyperGallery-Android")
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching null
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                if (json.optBoolean("draft", false) || json.optBoolean("prerelease", false)) {
                    return@runCatching null
                }
                val tagName = json.optString("tag_name", "").trim()
                if (tagName.isBlank()) return@runCatching null
                val remoteVersion = tagName.removePrefix("v").removePrefix("V")
                if (compareVersions(remoteVersion, currentVersion) <= 0) {
                    return@runCatching null
                }

                val assets = json.optJSONArray("assets") ?: return@runCatching null
                var chosenUrl: String? = null
                var chosenName = "HyperGallery-$tagName.apk"
                var chosenSize = 0L

                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name", "")
                    val downloadUrl = asset.optString("browser_download_url", "")
                    if (name.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                        val isUnsigned = name.contains("unsigned", ignoreCase = true)
                        if (!isUnsigned || chosenUrl == null) {
                            chosenUrl = downloadUrl
                            chosenName = name
                            chosenSize = asset.optLong("size", 0L)
                            if (!isUnsigned) break
                        }
                    }
                }

                val apkUrl = chosenUrl ?: return@runCatching null
                AppUpdateInfo(
                    versionName = remoteVersion,
                    tagName = tagName,
                    releaseNotes = json.optString("body", "").trim(),
                    apkUrl = apkUrl,
                    apkFileName = chosenName,
                    apkSizeBytes = chosenSize,
                    htmlUrl = json.optString("html_url", "https://github.com/alliancellm/HyperGallery/releases"),
                )
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }

    suspend fun downloadApk(
        context: Context,
        update: AppUpdateInfo,
        onProgress: (Float) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
        // Clean previous cached APKs so cache doesn't grow
        updatesDir.listFiles()?.forEach { old ->
            if (old.name != update.apkFileName) old.delete()
        }

        val targetFile = File(updatesDir, update.apkFileName)
        val tempFile = File(updatesDir, "${update.apkFileName}.tmp")
        if (tempFile.exists()) tempFile.delete()

        var currentUrl = update.apkUrl
        var redirects = 0
        var conn: HttpURLConnection? = null
        try {
            while (redirects < 6) {
                conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    instanceFollowRedirects = false
                    connectTimeout = 12_000
                    readTimeout = 20_000
                    setRequestProperty("User-Agent", "HyperGallery-Android")
                }
                val code = conn.responseCode
                if (code in 300..399) {
                    val next = conn.getHeaderField("Location")
                        ?: throw IllegalStateException("Redirect missing Location header")
                    conn.disconnect()
                    currentUrl = next
                    redirects++
                } else if (code in 200..299) {
                    break
                } else {
                    throw IllegalStateException("Download failed with HTTP $code")
                }
            }

            val activeConn = conn ?: throw IllegalStateException("Unable to open download connection")
            val totalBytes = activeConn.contentLengthLong.takeIf { it > 0L } ?: update.apkSizeBytes
            activeConn.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    while (true) {
                        coroutineContext.ensureActive()
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0L) {
                            onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    output.flush()
                }
            }

            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            onProgress(1f)
            targetFile
        } catch (e: Throwable) {
            if (tempFile.exists()) tempFile.delete()
            throw e
        } finally {
            conn?.disconnect()
        }
    }

    fun canInstallPackages(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            context.packageManager.canRequestPackageInstalls()
        } else {
            true
        }
    }

    fun createInstallPermissionIntent(context: Context): Intent {
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        )
    }

    fun launchApkInstaller(context: Context, apkFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun compareVersions(v1: String, v2: String): Int {
        val p1 = v1.removePrefix("v").removePrefix("V").split(".", "-", "_")
            .mapNotNull { it.toIntOrNull() }
        val p2 = v2.removePrefix("v").removePrefix("V").split(".", "-", "_")
            .mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(p1.size, p2.size)
        for (i in 0 until maxLen) {
            val a = p1.getOrElse(i) { 0 }
            val b = p2.getOrElse(i) { 0 }
            if (a != b) return a.compareTo(b)
        }
        return 0
    }
}
