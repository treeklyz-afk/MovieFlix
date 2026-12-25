package com.zx.movieflix.data

import android.content.Context
import android.os.Environment
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class VideoDownloadManager(
    private val context: Context,
    private val store: LocalStore
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val activeJobs = ConcurrentHashMap<String, Job>()
    private val client = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private val _downloads = MutableStateFlow(loadInitial())
    val downloads: StateFlow<Map<String, DownloadRecord>> = _downloads.asStateFlow()

    private val downloadsDir: File by lazy {
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir, "downloads")
        if (!dir.exists()) dir.mkdirs()
        dir
    }

    private fun loadInitial(): Map<String, DownloadRecord> {
        val raw = store.getDownloads().toMutableMap()
        var changed = false
        for ((k, rec) in raw.toMap()) {
            if (rec.status == DownloadStatus.DOWNLOADING) {
                raw[k] = rec.copy(status = DownloadStatus.PAUSED)
                changed = true
            }
            if (rec.status == DownloadStatus.COMPLETED && !File(rec.localPath).exists()) {
                raw.remove(k)
                changed = true
            }
        }
        if (changed) store.saveDownloads(raw)
        return raw
    }

    private fun fileForKey(video: VideoItem): File {
        val ext = video.name.substringAfterLast(".", "mp4").lowercase().take(5)
        val digest = MessageDigest.getInstance("SHA-256").digest(video.key.toByteArray())
            .joinToString("") { "%02x".format(it) }.take(16)
        return File(downloadsDir, "$digest.$ext")
    }

    @Synchronized
    private fun updateRecord(record: DownloadRecord) {
        val next = _downloads.value.toMutableMap()
        next[record.key] = record
        _downloads.value = next
        store.saveDownloads(next)
    }

    fun startOrResume(video: VideoItem) {
        if (activeJobs.containsKey(video.key)) return
        val existing = _downloads.value[video.key]
        val targetFile = if (existing != null) File(existing.localPath) else fileForKey(video)
        if (existing?.status == DownloadStatus.COMPLETED && targetFile.exists()) return

        val alreadyBytes = if (targetFile.exists()) targetFile.length() else 0L
        val startRecord = DownloadRecord(
            key = video.key,
            title = video.displayTitle,
            channel = video.channelName,
            streamUrl = video.streamUrl,
            localPath = targetFile.absolutePath,
            totalBytes = maxOf(video.size, existing?.totalBytes ?: 0L),
            downloadedBytes = alreadyBytes,
            status = DownloadStatus.DOWNLOADING
        )
        updateRecord(startRecord)

        val job = scope.launch {
            try {
                val reqBuilder = Request.Builder().url(video.streamUrl)
                val resumeFrom = if (targetFile.exists() && targetFile.length() > 0L) targetFile.length() else 0L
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

                    val input = resp.body?.byteStream() ?: throw IllegalStateException("Empty body")
                    FileOutputStream(targetFile, append).use { out ->
                        val buf = ByteArray(64 * 1024)
                        while (isActive) {
                            val read = input.read(buf)
                            if (read == -1) break
                            out.write(buf, 0, read)
                            downloaded += read
                            val now = System.currentTimeMillis()
                            if (now - lastEmit > 250L) {
                                lastEmit = now
                                updateRecord(
                                    startRecord.copy(
                                        totalBytes = maxOf(total, downloaded),
                                        downloadedBytes = downloaded,
                                        status = DownloadStatus.DOWNLOADING,
                                        updatedAt = now
                                    )
                                )
                            }
                        }
                    }

                    if (isActive) {
                        updateRecord(
                            startRecord.copy(
                                totalBytes = maxOf(total, downloaded),
                                downloadedBytes = downloaded,
                                status = DownloadStatus.COMPLETED,
                                errorMessage = null,
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                    } else {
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
                val currBytes = if (targetFile.exists()) targetFile.length() else 0L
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
        activeJobs[video.key] = job
    }

    fun pause(key: String) {
        activeJobs.remove(key)?.cancel()
        val rec = _downloads.value[key] ?: return
        if (rec.status == DownloadStatus.DOWNLOADING) {
            updateRecord(rec.copy(status = DownloadStatus.PAUSED, updatedAt = System.currentTimeMillis()))
        }
    }

    @Synchronized
    fun delete(key: String) {
        activeJobs.remove(key)?.cancel()
        val rec = _downloads.value[key]
        if (rec != null) {
            runCatching { File(rec.localPath).delete() }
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
        _downloads.value.values.forEach { rec -> runCatching { File(rec.localPath).delete() } }
        _downloads.value = emptyMap()
        store.saveDownloads(emptyMap())
    }

    fun getLocalFileIfCompleted(key: String): File? {
        val rec = _downloads.value[key] ?: return null
        if (rec.status != DownloadStatus.COMPLETED) return null
        val f = File(rec.localPath)
        return if (f.exists() && f.length() > 0L) f else null
    }

    fun totalDownloadedBytes(): Long = _downloads.value.values.sumOf { rec ->
        val f = File(rec.localPath)
        if (f.exists()) f.length() else 0L
    }
}
