package com.zx.movieflix.data

import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

class ApiClient(
    @Volatile private var baseUrl: String
) {
    private val gson = Gson()

    val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    fun getBaseUrl(): String = baseUrl

    fun updateBaseUrl(url: String) {
        baseUrl = url.trim().trimEnd('/')
    }

    private suspend inline fun <reified T> getJson(path: String): T = withContext(Dispatchers.IO) {
        val url = "${baseUrl.trimEnd('/')}$path"
        val req = Request.Builder().url(url).get().build()
        httpClient.newCall(req).execute().use { resp ->
            val body = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                throw IllegalStateException("HTTP ${resp.code}: ${body.take(180)}")
            }
            gson.fromJson(body, T::class.java)
        }
    }

    suspend fun fetchHealth(): HealthResponse = getJson("/health")

    suspend fun fetchVideos(folder: String? = null): List<VideoItem> {
        val path = if (folder.isNullOrBlank()) {
            "/api/videos"
        } else {
            "/api/videos?folder=${URLEncoder.encode(folder, "UTF-8")}"
        }
        val res: VideosResponse = getJson(path)
        if (!res.ok) throw IllegalStateException(res.error ?: "Failed to load videos")
        return res.videos
    }

    suspend fun fetchFolders(): List<ChannelFolder> {
        val res: FoldersResponse = getJson("/api/folders")
        if (!res.ok) throw IllegalStateException(res.error ?: "Failed to load channels")
        return res.folders
    }

    suspend fun browseFolder(folder: String = ""): BrowseResponse {
        val path = "/api/browse?folder=${URLEncoder.encode(folder, "UTF-8")}"
        val res: BrowseResponse = getJson(path)
        if (!res.ok) throw IllegalStateException(res.error ?: "Failed to browse folder")
        return res
    }
}
