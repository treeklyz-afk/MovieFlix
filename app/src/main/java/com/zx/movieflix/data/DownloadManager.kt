package com.zx.movieflix.data

import android.content.ContentValues
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.math.abs

class VideoDownloadManager(
    private val context: Context,
    private val store: LocalStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()
    // Supports up to 3 simultaneous high-speed downloads
    private val concurrencySemaphore = Semaphore(3)
    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .build()

    private val _downloads = MutableStateFlow(loadInitial())
    val downloads: StateFlow<Map<String, DownloadRecord>> = _downloads.asStateFlow()

    private val stagingDir: File by lazy {
        File(context.cacheDir, "dl_staging").apply { mkdirs() }
    }

    private fun notifId(key: String): Int = 1000 + (abs(key.hashCode()) % 7000)

    private fun sanitizeFileName(raw: String): String =
        raw.replace(Regex("[\\\\/:*?\"<>|\\s]+"), "_").trim('_').ifBlank { "video" }.take(64)

    private fun targetDisplayName(video: VideoItem): String {
        val ext = video.name.substringAfterLast(".", "mp4").lowercase().take(5).ifBlank { "mp4" }
        return "${sanitizeFileName(video.channelName)}_${sanitizeFileName(video.displayTitle)}.$ext"
    }

    private fun legacyZxDir(): File {
        val base = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val zx = File(base, "zx")
        if (!zx.exists()) zx.mkdirs()
        return zx
    }

    private fun loadInitial(): Map<String, DownloadRecord> {
        val raw = store.getDownloads().toMutableMap()
        var changed = false
        for ((k, rec) in raw.toMap()) {
            if (rec.status == DownloadStatus.DOWNLOADING) {
                raw[k] = rec.copy(status = DownloadStatus.PAUSED)
                changed = true
            }
            if (rec.status == DownloadStatus.COMPLETED && !recordStillExists(rec)) {
                raw.remove(k)
                changed = true
            }
        }
        if (changed) store.saveDownloads(raw)
        return raw
    }

    private fun recordStillExists(rec: DownloadRecord): Boolean {
        if (!rec.contentUri.isNullOrBlank()) {
            val ok = runCatching {
                context.contentResolver.openFileDescriptor(Uri.parse(rec.contentUri), "r")?.use { true } ?: false
            }.getOrDefault(false)
            if (ok) return true
        }
        return rec.localPath.isNotBlank() && File(rec.localPath).exists() && File(rec.localPath).length() > 0L
    }

    private fun stagingFileForKey(video: VideoItem): File {
        val digest = MessageDigest.getInstance("SHA-256").digest(video.key.toByteArray())
            .joinToString("") { "%02x".format(it) }.take(16)
        return File(stagingDir, "$digest.part")
    }

    private fun isWifiConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
            caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    @Synchronized
    private fun updateRecord(record: DownloadRecord) {
        val next = _downloads.value.toMutableMap()
        next[record.key] = record
        _downloads.value = next
        store.saveDownloads(next)
    }

    private fun saveToPublicZxFolder(partFile: File, displayName: String, mimeType: String): Pair<String, String?> {
        val safeMime = mimeType.ifBlank { "video/mp4" }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                put(MediaStore.Downloads.MIME_TYPE, safeMime)
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/zx")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        FileInputStream(partFile).use { input ->
                            val buf = ByteArray(128 * 1024)
                            while (true) {
                                val r = input.read(buf)
                                if (r == -1) break
                                out.write(buf, 0, r)
                            }
                        }
                    } ?: throw IllegalStateException("Cannot open destination stream")
                    val doneValues = ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }
                    resolver.update(uri, doneValues, null, null)
                    partFile.delete()
                    return Pair("Downloads/zx/$displayName", uri.toString())
                } catch (e: Exception) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw e
                }
            }
        }
        // Android 7–9 (or fallback) direct copy into public Downloads/zx/
        val outFile = runCatching {
            val dir = legacyZxDir()
            val target = File(dir, displayName)
            FileInputStream(partFile).use { input ->
                FileOutputStream(target).use { out ->
                    input.copyTo(out, 128 * 1024)
                }
            }
            partFile.delete()
            target
        }.getOrElse {
            val appFallback = File(context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir, "zx").apply { mkdirs() }
            val target = File(appFallback, displayName)
            partFile.copyTo(target, overwrite = true)
            partFile.delete()
            target
        }
        return Pair(outFile.absolutePath, null)
    }

    /** Returns false if blocked by Wi-Fi-only preference. */
    fun startOrResume(video: VideoItem, wifiOnly: Boolean = false): Boolean {
        if (wifiOnly && !isWifiConnected()) return false
        if (activeJobs.containsKey(video.key)) return true
        val existing = _downloads.value[video.key]
        if (existing?.status == DownloadStatus.COMPLETED && recordStillExists(existing)) return true

        val partFile = stagingFileForKey(video)
        val alreadyBytes = if (partFile.exists()) partFile.length() else 0L
        val displayName = targetDisplayName(video)
        val startRecord = DownloadRecord(
            key = video.key,
            title = video.displayTitle,
            channel = video.channelName,
            streamUrl = video.streamUrl,
            localPath = partFile.absolutePath,
            contentUri = null,
            totalBytes = maxOf(video.size, existing?.totalBytes ?: 0L),
            downloadedBytes = alreadyBytes,
            status = DownloadStatus.DOWNLOADING
        )
        updateRecord(startRecord)

        val nid = notifId(video.key)
        NotificationHelper.showDownloadProgress(context, nid, "${video.channelName} · ${video.displayTitle}", startRecord.progressPercent, "Queued...")

        val job = scope.launch {
            concurrencySemaphore.withPermit {
                try {
                    val reqBuilder = Request.Builder()
                        .url(video.streamUrl)
                        .header("User-Agent", "MovieFlix/1.3 (Android)")
                    val resumeFrom = if (partFile.exists() && partFile.length() > 0L) partFile.length() else 0L
                    if (resumeFrom > 0L) {
                        reqBuilder.header("Range", "bytes=$resumeFrom-")
                    }

                    client.newCall(reqBuilder.build()).execute().use { resp ->
                        if (!resp.isSuccessful && resp.code != 206) {
                            throw IllegalStateException("HTTP ${resp.code}")
                        }
                        val append = resp.code == 206 && resumeFrom > 0L
                        val bodyLen = resp.body?.contentLength() ?: -1L
                        val total = when {
                            append && bodyLen > 0L -> resumeFrom + bodyLen
                            bodyLen > 0L -> bodyLen
                            else -> startRecord.totalBytes
                        }
                        var downloaded = if (append) resumeFrom else 0L
                        var lastEmit = 0L
                        var lastNotif = 0L

                        val input = resp.body?.byteStream() ?: throw IllegalStateException("Empty body")
                        FileOutputStream(partFile, append).use { out ->
                            val buf = ByteArray(128 * 1024)
                            while (isActive) {
                                val read = input.read(buf)
                                if (read == -1) break
                                out.write(buf, 0, read)
                                downloaded += read
                                val now = System.currentTimeMillis()
                                if (now - lastEmit > 220L) {
                                    lastEmit = now
                                    val rec = startRecord.copy(
                                        totalBytes = maxOf(total, downloaded),
                                        downloadedBytes = downloaded,
                                        status = DownloadStatus.DOWNLOADING,
                                        updatedAt = now
                                    )
                                    updateRecord(rec)
                                    if (now - lastNotif > 900L) {
                                        lastNotif = now
                                        NotificationHelper.showDownloadProgress(
                                            context, nid,
                                            "${video.channelName} · ${video.displayTitle}",
                                            rec.progressPercent,
                                            "${formatBytes(downloaded)} / ${formatBytes(maxOf(total, downloaded))}"
                                        )
                                    }
                                }
                            }
                        }

                        if (isActive) {
                            val (finalPath, finalUri) = saveToPublicZxFolder(partFile, displayName, video.contentType)
                            updateRecord(
                                startRecord.copy(
                                    localPath = finalPath,
                                    contentUri = finalUri,
                                    totalBytes = maxOf(total, downloaded),
                                    downloadedBytes = downloaded,
                                    status = DownloadStatus.COMPLETED,
                                    errorMessage = null,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                            NotificationHelper.showDownloadComplete(
                                context, nid,
                                "Saved: ${video.displayTitle}",
                                "Stored in Downloads/zx/$displayName"
                            )
                        } else {
                            NotificationHelper.cancel(context, nid)
                            updateRecord(
                                startRecord.copy(
                                    totalBytes = maxOf(total, downloaded),
                                    downloadedBytes = downloaded,
                                    status = DownloadStatus.PAUSED,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        }
                    }
                } catch (e: Exception) {
                    NotificationHelper.cancel(context, nid)
                    val currBytes = if (partFile.exists()) partFile.length() else 0L
                    val status = if (!isActive) DownloadStatus.PAUSED else DownloadStatus.FAILED
                    updateRecord(
                        startRecord.copy(
                            downloadedBytes = currBytes,
                            status = status,
                            errorMessage = if (status == DownloadStatus.FAILED) e.message else null,
                            updatedAt = System.currentTimeMillis()
                        )
                    )
                } finally {
                    activeJobs.remove(video.key)
                }
            }
        }
        activeJobs[video.key] = job
        return true
    }

    fun pause(key: String) {
        activeJobs.remove(key)?.cancel()
        NotificationHelper.cancel(context, notifId(key))
        val rec = _downloads.value[key] ?: return
        if (rec.status == DownloadStatus.DOWNLOADING) {
            updateRecord(rec.copy(status = DownloadStatus.PAUSED, updatedAt = System.currentTimeMillis()))
        }
    }

    @Synchronized
    fun delete(key: String) {
        activeJobs.remove(key)?.cancel()
        NotificationHelper.cancel(context, notifId(key))
        val rec = _downloads.value[key]
        if (rec != null) {
            if (!rec.contentUri.isNullOrBlank()) {
                runCatching { context.contentResolver.delete(Uri.parse(rec.contentUri), null, null) }
            }
            if (rec.localPath.isNotBlank()) {
                runCatching { File(rec.localPath).delete() }
            }
        }
        val next = _downloads.value.toMutableMap()
        next.remove(key)
        _downloads.value = next
        store.saveDownloads(next)
    }

    @Synchronized
    fun clearAll() {
        activeJobs.values.forEach { it.cancel() }
        activeJobs.clear()
        _downloads.value.values.forEach { rec ->
            NotificationHelper.cancel(context, notifId(rec.key))
            if (!rec.contentUri.isNullOrBlank()) {
                runCatching { context.contentResolver.delete(Uri.parse(rec.contentUri), null, null) }
            }
            if (rec.localPath.isNotBlank()) {
                runCatching { File(rec.localPath).delete() }
            }
        }
        stagingDir.listFiles()?.forEach { runCatching { it.delete() } }
        _downloads.value = emptyMap()
        store.saveDownloads(emptyMap())
    }

    fun getPlayableUriIfCompleted(key: String): String? {
        val rec = _downloads.value[key] ?: return null
        if (rec.status != DownloadStatus.COMPLETED) return null
        if (!rec.contentUri.isNullOrBlank() && recordStillExists(rec)) return rec.contentUri
        val f = File(rec.localPath)
        return if (f.exists() && f.length() > 0L) f.toURI().toString() else null
    }
}
