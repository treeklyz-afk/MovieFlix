package com.zx.movieflix.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class VideoThumbLoader(private val context: Context) {
    private val cacheDir: File by lazy {
        File(context.cacheDir, "thumbs").apply { mkdirs() }
    }
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()
    private val memory = ConcurrentHashMap<String, Bitmap>()
    private val failedAt = ConcurrentHashMap<String, Long>()
    private val semaphore = Semaphore(4)
    private val retryCooldownMs = 30_000L

    private fun thumbFile(key: String): File {
        val h = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())
            .joinToString("") { "%02x".format(it) }.take(20)
        return File(cacheDir, "$h.jpg")
    }

    suspend fun load(
        key: String,
        sourceUrl: String,
        localPath: String? = null,
        thumbnailUrl: String? = null
    ): Bitmap? = withContext(Dispatchers.IO) {
        memory[key]?.let { return@withContext it }

        val file = thumbFile(key)
        if (file.exists() && file.length() > 500L) {
            val bmp = BitmapFactory.decodeFile(file.absolutePath)
            if (bmp != null) {
                memory[key] = bmp
                return@withContext bmp
            }
        }

        val lastFail = failedAt[key]
        if (lastFail != null && System.currentTimeMillis() - lastFail < retryCooldownMs) {
            return@withContext null
        }

        semaphore.withPermit {
            memory[key]?.let { return@withPermit it }
            if (file.exists() && file.length() > 500L) {
                BitmapFactory.decodeFile(file.absolutePath)?.let {
                    memory[key] = it
                    return@withPermit it
                }
            }

            // Fast path: direct HTTP thumbnail image (movie poster / pre-generated JPG)
            if (!thumbnailUrl.isNullOrBlank()) {
                val remoteBmp = runCatching {
                    val req = Request.Builder()
                        .url(thumbnailUrl)
                        .header("User-Agent", "Mozilla/5.0 (Linux; Android 14) MovieFlix/1.4")
                        .build()
                    httpClient.newCall(req).execute().use { resp ->
                        if (!resp.isSuccessful) return@use null
                        val bytes = resp.body?.bytes() ?: return@use null
                        BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.also { bmp ->
                            FileOutputStream(file).use { out ->
                                bmp.compress(Bitmap.CompressFormat.JPEG, 82, out)
                            }
                        }
                    }
                }.getOrNull()
                if (remoteBmp != null) {
                    failedAt.remove(key)
                    memory[key] = remoteBmp
                    return@withPermit remoteBmp
                }
            }

            val retriever = MediaMetadataRetriever()
            try {
                when {
                    !localPath.isNullOrBlank() && localPath.startsWith("content://") -> {
                        retriever.setDataSource(context, Uri.parse(localPath))
                    }
                    !localPath.isNullOrBlank() && File(localPath).exists() -> {
                        retriever.setDataSource(localPath)
                    }
                    sourceUrl.isNotBlank() -> {
                        val headers = hashMapOf(
                            "User-Agent" to "Mozilla/5.0 (Linux; Android 14) MovieFlix/1.3"
                        )
                        retriever.setDataSource(sourceUrl, headers)
                    }
                    else -> return@withPermit null
                }

                val frame = retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.getFrameAtTime()
                    ?: run {
                        failedAt[key] = System.currentTimeMillis()
                        return@withPermit null
                    }

                val maxWidth = 520
                val scaled = if (frame.width > maxWidth) {
                    val ratio = maxWidth.toFloat() / frame.width.toFloat()
                    Bitmap.createScaledBitmap(
                        frame,
                        maxWidth,
                        (frame.height * ratio).toInt().coerceAtLeast(1),
                        true
                    )
                } else frame

                runCatching {
                    FileOutputStream(file).use { out ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, 82, out)
                    }
                }
                failedAt.remove(key)
                memory[key] = scaled
                scaled
            } catch (_: Exception) {
                failedAt[key] = System.currentTimeMillis()
                null
            } finally {
                runCatching { retriever.release() }
            }
        }
    }

    fun clearCache() {
        memory.clear()
        failedAt.clear()
        cacheDir.listFiles()?.forEach { runCatching { it.delete() } }
    }
}
