package com.basketbol.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong

data class ReleaseInfo(
    val versionName: String,
    val releaseNotes: String,
    val apkUrl: String,
    val apkFileName: String,
    val apkSizeBytes: Long
)

sealed class UpdateState {
    data object Idle : UpdateState()
    data object Checking : UpdateState()
    data class UpToDate(val currentVersion: String) : UpdateState()
    data class Available(val release: ReleaseInfo) : UpdateState()
    data class Downloading(
        val release: ReleaseInfo,
        val downloadedBytes: Long,
        val totalBytes: Long,
        val speedBytesPerSec: Long
    ) : UpdateState()

    data class ReadyToInstall(val apkFile: File, val versionName: String) : UpdateState()
    data class Error(val message: String) : UpdateState()
}

private data class GitHubReleaseResponse(
    @SerializedName("tag_name") val tagName: String? = null,
    @SerializedName("body") val body: String? = null,
    @SerializedName("assets") val assets: List<GitHubAsset> = emptyList()
)

private data class GitHubAsset(
    @SerializedName("name") val name: String? = null,
    @SerializedName("size") val size: Long = 0L,
    @SerializedName("browser_download_url") val browserDownloadUrl: String? = null
)

internal fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
    fun parseSegments(raw: String): List<Int> {
        val clean = raw.trim().removePrefix("v").removePrefix("V").substringBefore("-")
        return clean.split(".").map { it.toIntOrNull() ?: 0 }
    }

    val remote = parseSegments(remoteTag)
    val current = parseSegments(currentVersion)
    val maxLen = maxOf(remote.size, current.size)
    for (i in 0 until maxLen) {
        val r = remote.getOrElse(i) { 0 }
        val c = current.getOrElse(i) { 0 }
        if (r > c) return true
        if (r < c) return false
    }
    return false
}

internal fun extractTagFromReleaseUrl(url: String): String? {
    val marker = "/releases/tag/"
    val idx = url.indexOf(marker)
    if (idx == -1) return null
    val raw = url.substring(idx + marker.length)
        .substringBefore("?")
        .substringBefore("#")
        .trimEnd('/')
    return raw.ifEmpty { null }
}

internal fun extractApkPathFromExpandedAssets(html: String): String? {
    val regex = Regex("""href="(/[^"]+/releases/download/[^"]+\.apk)"""")
    return regex.find(html)?.groupValues?.getOrNull(1)
}

internal fun extractReleaseNotesFromHtml(html: String): String {
    val bodyRegex = Regex("""<div[^>]*class="[^"]*markdown-body[^"]*"[^>]*>([\s\S]*?)</div>""")
    val raw = bodyRegex.find(html)?.groupValues?.getOrNull(1) ?: return ""
    return raw
        .replace(Regex("""(?i)<li[^>]*>"""), "• ")
        .replace(Regex("""(?i)</li>|</p>|<br\s*/?>"""), "\n")
        .replace(Regex("""<[^>]+>"""), "")
        .replace("&amp;", "&")
        .replace("&lt;", "<")
        .replace("&gt;", ">")
        .replace("&quot;", "\"")
        .replace("&#39;", "'")
        .lines()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .joinToString("\n")
}

class GitHubUpdater(private val context: Context) {

    private val gson = Gson()
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun checkForUpdate(repo: String, currentVersion: String): UpdateState =
        withContext(Dispatchers.IO) {
            if (repo.isBlank() || repo == "owner/repo") {
                return@withContext UpdateState.Error("Configure GITHUB_REPO in app/build.gradle.kts")
            }

            try {
                checkViaWebRedirect(repo, currentVersion)?.let { return@withContext it }

                val request = Request.Builder()
                    .url("https://api.github.com/repos/$repo/releases/latest")
                    .header("Accept", "application/vnd.github+json")
                    .header("User-Agent", "Basketbol-Android")
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.code == 403 || response.code == 429) {
                        return@withContext UpdateState.Error("GitHub rate limit reached; try again shortly")
                    }
                    if (!response.isSuccessful) {
                        return@withContext UpdateState.Error("GitHub returned HTTP ${response.code}")
                    }
                    val body = response.body?.string().orEmpty()
                    val parsed = gson.fromJson(body, GitHubReleaseResponse::class.java)
                    val tag = parsed.tagName.orEmpty().trim()
                    if (tag.isEmpty()) {
                        return@withContext UpdateState.Error("Invalid release tag from GitHub")
                    }

                    if (!isNewerVersion(tag, currentVersion)) {
                        return@withContext UpdateState.UpToDate(currentVersion)
                    }

                    val apkAsset = parsed.assets.firstOrNull { asset ->
                        asset.name.orEmpty().endsWith(".apk", ignoreCase = true) &&
                            !asset.browserDownloadUrl.isNullOrBlank()
                    } ?: return@withContext UpdateState.Error("No APK found in latest release")

                    val cleanVersion = tag.removePrefix("v").removePrefix("V")
                    UpdateState.Available(
                        ReleaseInfo(
                            versionName = cleanVersion,
                            releaseNotes = parsed.body.orEmpty().trim(),
                            apkUrl = apkAsset.browserDownloadUrl.orEmpty(),
                            apkFileName = apkAsset.name ?: "basketbol-$cleanVersion.apk",
                            apkSizeBytes = apkAsset.size
                        )
                    )
                }
            } catch (e: Exception) {
                UpdateState.Error(e.message ?: "Unable to check for updates")
            }
        }

    private fun checkViaWebRedirect(repo: String, currentVersion: String): UpdateState? {
        return runCatching {
            val latestRequest = Request.Builder()
                .url("https://github.com/$repo/releases/latest")
                .header("User-Agent", "Basketbol-Android")
                .build()

            var releaseHtml = ""
            val tag = client.newCall(latestRequest).execute().use { response ->
                if (!response.isSuccessful) return null
                releaseHtml = response.body?.string().orEmpty()
                extractTagFromReleaseUrl(response.request.url.toString())
            } ?: return null

            if (!isNewerVersion(tag, currentVersion)) {
                return UpdateState.UpToDate(currentVersion)
            }

            val releaseNotes = extractReleaseNotesFromHtml(releaseHtml)

            val assetsRequest = Request.Builder()
                .url("https://github.com/$repo/releases/expanded_assets/$tag")
                .header("User-Agent", "Basketbol-Android")
                .build()

            val apkPath = client.newCall(assetsRequest).execute().use { response ->
                if (!response.isSuccessful) return null
                val html = response.body?.string().orEmpty()
                extractApkPathFromExpandedAssets(html)
            } ?: return null

            val apkUrl = "https://github.com$apkPath"
            val apkFileName = apkPath.substringAfterLast("/").ifEmpty { "basketbol-$tag.apk" }
            val apkSize = runCatching {
                val sizeReq = Request.Builder()
                    .url(apkUrl)
                    .head()
                    .header("User-Agent", "Basketbol-Android")
                    .build()
                client.newCall(sizeReq).execute().use { probe ->
                    probe.header("Content-Length")?.toLongOrNull() ?: 0L
                }
            }.getOrDefault(0L)

            val cleanVersion = tag.removePrefix("v").removePrefix("V")
            UpdateState.Available(
                ReleaseInfo(
                    versionName = cleanVersion,
                    releaseNotes = releaseNotes,
                    apkUrl = apkUrl,
                    apkFileName = apkFileName,
                    apkSizeBytes = apkSize
                )
            )
        }.getOrNull()
    }

    suspend fun downloadApkFast(
        release: ReleaseInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long, speedBytesPerSec: Long) -> Unit
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            updatesDir.listFiles()?.forEach { oldFile -> oldFile.delete() }
            val targetFile = File(updatesDir, release.apkFileName)

            val probeRequest = Request.Builder()
                .url(release.apkUrl)
                .head()
                .header("User-Agent", "Basketbol-Android")
                .build()

            var supportsRanges = false
            var contentLength = release.apkSizeBytes

            runCatching {
                client.newCall(probeRequest).execute().use { probe ->
                    if (probe.isSuccessful) {
                        supportsRanges = probe.header("Accept-Ranges")
                            ?.contains("bytes", ignoreCase = true) == true
                        val headerLen = probe.header("Content-Length")?.toLongOrNull() ?: 0L
                        if (headerLen > 0L) contentLength = headerLen
                    }
                }
            }

            try {
                if (supportsRanges && contentLength >= MIN_PARALLEL_BYTES) {
                    downloadParallel(
                        url = release.apkUrl,
                        targetFile = targetFile,
                        totalBytes = contentLength,
                        chunkCount = PARALLEL_CHUNKS,
                        onProgress = onProgress
                    )
                } else {
                    downloadSingleStream(
                        url = release.apkUrl,
                        targetFile = targetFile,
                        knownTotalBytes = contentLength,
                        onProgress = onProgress
                    )
                }
                targetFile
            } catch (e: Exception) {
                targetFile.delete()
                throw e
            }
        }
    }

    private suspend fun downloadParallel(
        url: String,
        targetFile: File,
        totalBytes: Long,
        chunkCount: Int,
        onProgress: (Long, Long, Long) -> Unit
    ) {
        RandomAccessFile(targetFile, "rw").use { raf ->
            raf.setLength(totalBytes)
        }

        val downloaded = AtomicLong(0L)
        val startTime = System.currentTimeMillis()
        val lastReportTime = AtomicLong(startTime)
        val chunkSize = totalBytes / chunkCount

        coroutineScope {
            (0 until chunkCount).map { idx ->
                val start = idx * chunkSize
                val end = if (idx == chunkCount - 1) totalBytes - 1 else (start + chunkSize - 1)

                async(Dispatchers.IO) {
                    val request = Request.Builder()
                        .url(url)
                        .header("Range", "bytes=$start-$end")
                        .header("User-Agent", "Basketbol-Android")
                        .build()

                    client.newCall(request).execute().use { response ->
                        if (!response.isSuccessful) {
                            error("Chunk download failed: HTTP ${response.code}")
                        }
                        val stream = response.body?.byteStream() ?: error("Empty response stream")
                        val buffer = ByteArray(BUFFER_SIZE)
                        var offset = start

                        RandomAccessFile(targetFile, "rw").use { raf ->
                            raf.seek(offset)
                            stream.use { input ->
                                while (true) {
                                    val read = input.read(buffer)
                                    if (read == -1) break
                                    raf.write(buffer, 0, read)
                                    offset += read
                                    val totalDownloaded = downloaded.addAndGet(read.toLong())
                                    val now = System.currentTimeMillis()
                                    val prev = lastReportTime.get()
                                    if (now - prev >= 120L && lastReportTime.compareAndSet(prev, now)) {
                                        val elapsedSec = ((now - startTime).coerceAtLeast(1L)) / 1000.0
                                        val speed = (totalDownloaded / elapsedSec).toLong()
                                        onProgress(totalDownloaded, totalBytes, speed)
                                    }
                                }
                            }
                        }
                    }
                }
            }.awaitAll()
        }

        val elapsedSec = ((System.currentTimeMillis() - startTime).coerceAtLeast(1L)) / 1000.0
        onProgress(totalBytes, totalBytes, (totalBytes / elapsedSec).toLong())
    }

    private fun downloadSingleStream(
        url: String,
        targetFile: File,
        knownTotalBytes: Long,
        onProgress: (Long, Long, Long) -> Unit
    ) {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", "Basketbol-Android")
            .build()

        val startTime = System.currentTimeMillis()
        var lastReportTime = startTime

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                error("Download failed: HTTP ${response.code}")
            }
            val body = response.body ?: error("Empty download body")
            val totalBytes = if (body.contentLength() > 0L) body.contentLength() else knownTotalBytes
            val buffer = ByteArray(BUFFER_SIZE)
            var downloaded = 0L

            FileOutputStream(targetFile).use { output ->
                body.byteStream().use { input ->
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        val now = System.currentTimeMillis()
                        if (now - lastReportTime >= 120L) {
                            lastReportTime = now
                            val elapsedSec = ((now - startTime).coerceAtLeast(1L)) / 1000.0
                            val speed = (downloaded / elapsedSec).toLong()
                            onProgress(downloaded, totalBytes, speed)
                        }
                    }
                }
            }

            val elapsedSec = ((System.currentTimeMillis() - startTime).coerceAtLeast(1L)) / 1000.0
            onProgress(downloaded, totalBytes, (downloaded / elapsedSec).toLong())
        }
    }

    fun installApk(activityContext: Context, apkFile: File): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !activityContext.packageManager.canRequestPackageInstalls()
        ) {
            val permissionIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${activityContext.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            activityContext.startActivity(permissionIntent)
            return false
        }

        val apkUri = FileProvider.getUriForFile(
            activityContext,
            "${activityContext.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        activityContext.startActivity(installIntent)
        return true
    }

    companion object {
        private const val PARALLEL_CHUNKS = 4
        private const val MIN_PARALLEL_BYTES = 1_048_576L
        private const val BUFFER_SIZE = 32 * 1024
    }
}
