package com.zx.movieflix.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

object AssetImageLoader {
    private val cache = ConcurrentHashMap<String, Bitmap>()

    const val APP_LOGO = "image_pack/app_logo.png"
    const val HERO_BACKDROP = "image_pack/hero_backdrop.jpg"
    private val CHANNEL_PACK = listOf(
        "image_pack/channel_action.jpg",
        "image_pack/channel_scifi.jpg",
        "image_pack/channel_drama.jpg",
    )

    fun channelFallbackPath(seed: String): String {
        val h = seed.hashCode().let { if (it == Int.MIN_VALUE) 0 else abs(it) }
        return CHANNEL_PACK[h % CHANNEL_PACK.size]
    }

    fun loadBitmap(context: Context, assetPath: String): Bitmap? {
        cache[assetPath]?.let { return it }
        return runCatching {
            context.applicationContext.assets.open(assetPath).use { stream ->
                BitmapFactory.decodeStream(stream)?.also { bmp ->
                    cache[assetPath] = bmp
                }
            }
        }.getOrNull()
    }
}
