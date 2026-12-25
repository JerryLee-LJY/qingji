package com.example.memo.update

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import androidx.core.content.pm.PackageInfoCompat
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** 来自 GitHub Release 的一次可用更新。 */
data class UpdateInfo(
    val versionName: String,
    val tag: String,
    val notes: String,
    val apkUrl: String?,
    val apkName: String,
    val sha256: String?,
    val releaseUrl: String?,
)

sealed interface UpdateCheckResult {
    data object UpToDate : UpdateCheckResult
    data class Available(val info: UpdateInfo) : UpdateCheckResult
    data class Failed(val reason: String) : UpdateCheckResult
}

/** 更新页的下载/安装状态。 */
sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState
    data class Downloading(val percent: Int?) : UpdateDownloadState
    data class Ready(val file: File) : UpdateDownloadState
    data class Failed(val message: String) : UpdateDownloadState
}

/**
 * 检查 GitHub 上最新的正式 Release。
 *
 * 发布新版本时：把版本号写在 Release 的 tag 中（例如 v1.2），附上 APK，
 * 并在 Release 说明中写本次更新内容。只要版本号比已安装的 versionName 大，就会提示更新。
 */
object UpdateChecker {
    private const val API_URL = "https://api.github.com/repos/JerryLee-LJY/qingji/releases/latest"

    fun currentVersionName(context: Context): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull().orEmpty().ifBlank { "0" }

    suspend fun fetchLatest(context: Context): UpdateCheckResult = withContext(Dispatchers.IO) {
        try {
            val json = JSONObject(httpGetText(API_URL))
            val tag = json.optString("tag_name").trim()
            val name = json.optString("name").trim()
            val remoteVersion = extractVersion(tag) ?: extractVersion(name)
                ?: return@withContext UpdateCheckResult.Failed("无法识别新版本号")
            if (compareVersions(remoteVersion, currentVersionName(context)) <= 0) {
                return@withContext UpdateCheckResult.UpToDate
            }

            var apkUrl: String? = null
            var apkName = ""
            var sha256: String? = null
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val assetName = asset.optString("name")
                    if (!assetName.endsWith(".apk", ignoreCase = true)) continue
                    val url = asset.optString("browser_download_url").trim()
                    if (url.isBlank()) continue
                    apkUrl = url
                    apkName = assetName
                    sha256 = asset.optString("digest")
                        .trim()
                        .takeIf { it.startsWith("sha256:", ignoreCase = true) }
                        ?.substringAfter(':')
                        ?.takeIf { it.isNotBlank() }
                    break
                }
            }

            val notes = json.optString("body").trim().ifBlank { "本次更新说明暂未填写。" }
            val releaseUrl = json.optString("html_url").trim().takeIf { it.isNotBlank() }
            UpdateCheckResult.Available(
                UpdateInfo(
                    versionName = remoteVersion,
                    tag = tag.ifBlank { "v$remoteVersion" },
                    notes = notes,
                    apkUrl = apkUrl,
                    apkName = apkName,
                    sha256 = sha256,
                    releaseUrl = releaseUrl,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UpdateCheckResult.Failed(e.message ?: "网络异常")
        }
    }

    private fun httpGetText(url: String): String {
        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "Qingji-Android")
            setRequestProperty("X-GitHub-Api-Version", "2022-11-28")
        }
        try {
            val code = connection.responseCode
            if (code !in 200..299) throw IOException("服务器返回 $code")
            return connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun extractVersion(text: String): String? {
        if (text.isBlank()) return null
        return Regex("""(?i)(?:^|[^0-9])v?(\d+(?:\.\d+){0,3})(?=$|[^0-9])""")
            .find(text)
            ?.groupValues
            ?.getOrNull(1)
    }

    private fun compareVersions(a: String, b: String): Int {
        val left = a.split('.').map { it.toIntOrNull() ?: 0 }
        val right = b.split('.').map { it.toIntOrNull() ?: 0 }
        val size = maxOf(left.size, right.size)
        for (i in 0 until size) {
            val diff = (left.getOrElse(i) { 0 }).compareTo(right.getOrElse(i) { 0 })
            if (diff != 0) return diff
        }
        return 0
    }
}

/** 下载更新包到应用缓存目录，并在交给系统安装器之前校验文件。 */
object UpdateDownloader {
    suspend fun download(
        context: Context,
        info: UpdateInfo,
        onProgress: (Int?) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val url = info.apkUrl ?: throw IOException("这个版本没有提供 APK 下载")
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        val safeVersion = info.versionName.replace(Regex("[^0-9A-Za-z._-]"), "_")
        val target = File(dir, "qingji-$safeVersion.apk")
        val part = File(dir, "qingji-$safeVersion.apk.part")
        if (part.exists()) part.delete()

        val connection = openFollowing(url)
        try {
            val total = connection.contentLengthLong
            val digest = MessageDigest.getInstance("SHA-256")
            var downloaded = 0L
            var lastPercent = -1
            connection.inputStream.use { input ->
                part.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        output.write(buffer, 0, count)
                        digest.update(buffer, 0, count)
                        downloaded += count
                        if (total > 0) {
                            val percent = ((downloaded * 100) / total).toInt().coerceIn(0, 100)
                            if (percent != lastPercent) {
                                lastPercent = percent
                                withContext(Dispatchers.Main) { onProgress(percent) }
                            }
                        }
                    }
                }
            }
            if (total > 0 && downloaded != total) throw IOException("下载不完整，请重试")

            val expected = info.sha256?.trim()?.removePrefix("sha256:")?.takeIf { it.isNotBlank() }
            if (expected != null) {
                val actual = digest.digest().joinToString("") { "%02x".format(it) }
                if (!actual.equals(expected, ignoreCase = true)) {
                    throw IOException("更新包校验失败，请重试")
                }
            }
            validateUpdatePackage(context, part)
            if (target.exists()) target.delete()
            if (!part.renameTo(target)) throw IOException("无法保存更新包")
            withContext(Dispatchers.Main) { onProgress(100) }
            target
        } catch (e: Exception) {
            part.delete()
            throw e
        } finally {
            connection.disconnect()
        }
    }

    private fun openFollowing(url: String): HttpURLConnection {
        var current = URL(url)
        repeat(6) {
            val connection = (current.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 30_000
                instanceFollowRedirects = false
                setRequestProperty("User-Agent", "Qingji-Android")
                setRequestProperty("Accept", "application/vnd.android.package-archive, application/octet-stream, */*")
            }
            val code = connection.responseCode
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                val location = connection.getHeaderField("Location")
                connection.disconnect()
                if (location.isNullOrBlank()) throw IOException("下载地址跳转失败")
                current = URL(current, location)
                return@repeat
            }
            if (code !in 200..299) {
                connection.disconnect()
                throw IOException("下载失败（服务器返回 $code）")
            }
            return connection
        }
        throw IOException("下载地址跳转次数过多")
    }

    private fun validateUpdatePackage(context: Context, file: File) {
        val pm = context.packageManager
        @Suppress("DEPRECATION")
        val archive = pm.getPackageArchiveInfo(file.absolutePath, 0)
            ?: throw IOException("更新包无法解析")
        if (archive.packageName != context.packageName) throw IOException("更新包不是轻记")
        val current = pm.getPackageInfo(context.packageName, 0)
        val newCode = PackageInfoCompat.getLongVersionCode(archive)
        val currentCode = PackageInfoCompat.getLongVersionCode(current)
        if (newCode <= currentCode) throw IOException("更新包版本号不高于当前版本")
    }
}

/** 调起系统安装器，必要时先引导用户允许轻记安装未知应用。 */
object UpdateInstaller {
    fun canInstall(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

    fun unknownSourcesIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        return Intent(
            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
            Uri.parse("package:${context.packageName}"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    fun openInstaller(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW)
            .setDataAndType(uri, "application/vnd.android.package-archive")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.clipData = ClipData.newRawUri("update_apk", uri)
        context.startActivity(intent)
    }
}

/**
 * 记住已下载的更新包，以及“等待用户在系统设置里允许安装”的状态。
 * 这样即使从系统设置页返回时 Activity 被重建，也能继续安装流程。
 */
object UpdatePendingStore {
    private const val PREFS = "memo_update"
    private const val KEY_FILE = "downloaded_apk_path"
    private const val KEY_VERSION = "downloaded_apk_version"
    private const val KEY_WAITING = "waiting_install_permission"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun recordDownloaded(context: Context, info: UpdateInfo, file: File) {
        prefs(context).edit()
            .putString(KEY_FILE, file.absolutePath)
            .putString(KEY_VERSION, info.versionName)
            .apply()
    }

    fun readyFile(context: Context, versionName: String): File? {
        val prefs = prefs(context)
        if (prefs.getString(KEY_VERSION, null) != versionName) return null
        val path = prefs.getString(KEY_FILE, null) ?: return null
        return File(path).takeIf { it.exists() && it.length() > 0 }
    }

    fun markWaitingForPermission(context: Context) {
        prefs(context).edit().putBoolean(KEY_WAITING, true).apply()
    }

    fun isWaitingForPermission(context: Context): Boolean =
        prefs(context).getBoolean(KEY_WAITING, false)

    fun clearWaitingForPermission(context: Context) {
        prefs(context).edit().putBoolean(KEY_WAITING, false).apply()
    }

    fun clearDownloaded(context: Context) {
        prefs(context).edit().remove(KEY_FILE).remove(KEY_VERSION).putBoolean(KEY_WAITING, false).apply()
    }
}

/**
 * 从系统的“允许安装未知应用”设置页返回时调用（MainActivity.onResume）。
 * 如果用户已允许安装且更新包还在，就直接继续拉起系统安装器。
 */
object UpdateInstallResume {
    /** 返回需要提示用户的错误；无需提示（没在等待，或已成功拉起安装器）时返回 null。 */
    fun resumeIfWaiting(context: Context): String? {
        if (!UpdatePendingStore.isWaitingForPermission(context)) return null
        if (!UpdateInstaller.canInstall(context)) return null
        val prefs = context.getSharedPreferences("memo_update", Context.MODE_PRIVATE)
        val path = prefs.getString("downloaded_apk_path", null) ?: run {
            UpdatePendingStore.clearWaitingForPermission(context)
            return "更新包记录丢失，请在设置里重新检查更新"
        }
        val file = File(path)
        if (!file.exists() || file.length() == 0L) {
            UpdatePendingStore.clearWaitingForPermission(context)
            return "更新包已不存在，请在设置里重新检查更新"
        }
        UpdatePendingStore.clearWaitingForPermission(context)
        return runCatching { UpdateInstaller.openInstaller(context, file) }
            .exceptionOrNull()
            ?.let { "无法打开系统安装界面：${it.message ?: "未知错误"}" }
    }
}
