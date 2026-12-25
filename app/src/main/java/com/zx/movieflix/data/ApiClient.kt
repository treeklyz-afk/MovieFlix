package com.zx.movieflix.data

import android.content.Context
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class ApiClient(
    context: Context,
    @Volatile private var baseUrl: String
) {
    private val gson = Gson()
    private val cache = Cache(File(context.cacheDir, "http_cdn_cache"), 50L * 1024L * 1024L)

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .cache(cache)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    private suspend inline fun <reified T> getJson(path: String): T = withContext(Dispatchers.IO) {
        val url = "${baseUrl.trimEnd('/')}$path"
        val req = Request.Builder().url(url).get().build()
        httpClient.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("Unable to load content (${resp.code})")
            }
            gson.fromJson(body, T::class.java)
        }
    }

    suspend fun fetchVideos(folder: String? = null): List<VideoItem> {
        val path = if (folder.isNullOrBlank()) {
            "/api/videos"
        } else {
            "/api/videos?folder=${URLEncoder.encode(folder, "UTF-8")}"
        }
        val res: VideosResponse = getJson(path)
        if (!res.ok) throw IllegalStateException("Unable to load episodes")
        return res.videos.sortedSerially()
    }

    suspend fun fetchFolders(): List<ChannelFolder> {
        val res: FoldersResponse = getJson("/api/folders")
        if (!res.ok) throw IllegalStateException("Unable to load channels")
        return res.folders
    }

    suspend fun fetchAppConfig(): AppConfigResponse = withContext(Dispatchers.IO) {
        runCatching {
            val url = "${baseUrl.trimEnd('/')}/api/app-config"
            val req = Request.Builder()
                .url(url)
                .cacheControl(okhttp3.CacheControl.FORCE_NETWORK)
                .get()
                .build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use AppConfigResponse()
                val body = resp.body?.string().orEmpty()
                gson.fromJson(body, AppConfigResponse::class.java) ?: AppConfigResponse()
            }
        }.getOrDefault(AppConfigResponse())
    }
}
