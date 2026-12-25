package com.zx.movieflix.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

class VideoThumbLoader(private val context: Context) {
    private val cacheDir: File by lazy {
        File(context.cacheDir, "thumbs").apply { mkdirs() }
    }
    private val memory = ConcurrentHashMap<String, Bitmap>()
    private val failed = ConcurrentHashMap<String, Boolean>()
    private val semaphore = Semaphore(2)

    private fun thumbFile(key: String): File {
        val h = MessageDigest.getInstance("SHA-256").digest(key.toByteArray())
            .joinToString("") { "%02x".format(it) }.take(20)
        return File(cacheDir, "$h.jpg")
    }

    suspend fun load(key: String, sourceUrl: String, localPath: String? = null): Bitmap? =
        withContext(Dispatchers.IO) {
            memory[key]?.let { return@withContext it }
            if (failed.containsKey(key)) return@withContext null

            val file = thumbFile(key)
            if (file.exists() && file.length() > 500L) {
                val bmp = BitmapFactory.decodeFile(file.absolutePath)
                if (bmp != null) {
                    memory[key] = bmp
                    return@withContext bmp
                }
            }

            semaphore.withPermit {
                memory[key]?.let { return@withPermit it }
                val retriever = MediaMetadataRetriever()
                try {
                    if (!localPath.isNullOrBlank() && File(localPath).exists()) {
                        retriever.setDataSource(localPath)
                    } else {
                        retriever.setDataSource(sourceUrl, HashMap())
                    }
                    val frame = retriever.getFrameAtTime(2_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                        ?: return@withPermit null.also { failed[key] = true }

                    val maxWidth = 480
                    val scaled = if (frame.width > maxWidth) {
                        val ratio = maxWidth.toFloat() / frame.width.toFloat()
                        Bitmap.createScaledBitmap(frame, maxWidth, (frame.height * ratio).toInt().coerceAtLeast(1), true)
                    } else frame

                    runCatching {
                        FileOutputStream(file).use { out ->
                            scaled.compress(Bitmap.CompressFormat.JPEG, 78, out)
                        }
                    }
                    memory[key] = scaled
                    scaled
                } catch (_: Exception) {
                    failed[key] = true
                    null
                } finally {
                    runCatching { retriever.release() }
                }
            }
        }

    fun clearCache() {
        memory.clear()
        failed.clear()
        cacheDir.listFiles()?.forEach { runCatching { it.delete() } }
    }
}
