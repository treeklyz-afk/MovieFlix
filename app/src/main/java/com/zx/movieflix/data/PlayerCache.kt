package com.zx.movieflix.data

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import java.io.File

@OptIn(UnstableApi::class)
object PlayerCache {
    private const val MAX_CACHE_BYTES = 200L * 1024L * 1024L

    @Volatile
    private var simpleCache: SimpleCache? = null

    fun getCache(context: Context): SimpleCache {
        return simpleCache ?: synchronized(this) {
            simpleCache ?: run {
                val dir = File(context.applicationContext.cacheDir, "media_cdn_cache")
                val evictor = LeastRecentlyUsedCacheEvictor(MAX_CACHE_BYTES)
                val db = StandaloneDatabaseProvider(context.applicationContext)
                SimpleCache(dir, evictor, db).also { simpleCache = it }
            }
        }
    }

    fun buildDataSourceFactory(context: Context, useCache: Boolean = true): DataSource.Factory {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(20_000)
            .setReadTimeoutMs(45_000)
            .setUserAgent("MovieFlix/1.3 (Android)")

        val upstreamFactory = DefaultDataSource.Factory(context.applicationContext, httpFactory)
        if (!useCache) return upstreamFactory

        return CacheDataSource.Factory()
            .setCache(getCache(context))
            .setUpstreamDataSourceFactory(upstreamFactory)
            .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
    }

    fun clearCache(context: Context) {
        synchronized(this) {
            runCatching { simpleCache?.release() }
            simpleCache = null
            runCatching { File(context.applicationContext.cacheDir, "media_cdn_cache").deleteRecursively() }
        }
    }
}
