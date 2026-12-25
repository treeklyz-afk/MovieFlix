package com.zx.movieflix.data

import com.google.gson.JsonParser
import com.zx.movieflix.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object UpdateChecker {
    private const val RELEASE_API_URL = "https://api.github.com/repos/treeklyz-afk/MovieFlix/releases/latest"

    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun checkLatestRelease(): UpdateInfo? = withContext(Dispatchers.IO) {
        runCatching {
            val req = Request.Builder()
                .url(RELEASE_API_URL)
                .header("Accept", "application/vnd.github+json")
                .header("User-Agent", "MovieFlix/${BuildConfig.VERSION_NAME}")
                .build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                val bodyStr = resp.body?.string() ?: return@use null
                val obj = JsonParser.parseString(bodyStr).asJsonObject
                val name = obj.get("name")?.asString.orEmpty()
                val notes = obj.get("body")?.asString.orEmpty()
                val htmlUrl = obj.get("html_url")?.asString.orEmpty()
                val apkUrl = obj.getAsJsonArray("assets")?.firstOrNull { el ->
                    el.asJsonObject.get("name")?.asString?.endsWith(".apk", ignoreCase = true) == true
                }?.asJsonObject?.get("browser_download_url")?.asString ?: htmlUrl

                val latestVer = extractVersion("$name $notes") ?: return@use null
                if (isNewerVersion(latestVer, BuildConfig.VERSION_NAME)) {
                    UpdateInfo(
                        version = latestVer,
                        title = name.ifBlank { "MovieFlix v$latestVer" },
                        notes = notes.ifBlank { "A newer version of MovieFlix is available." },
                        downloadUrl = apkUrl
                    )
                } else {
                    null
                }
            }
        }.getOrNull()
    }

    private fun extractVersion(text: String): String? {
        val m = Regex("v?(\\d+\\.\\d+(?:\\.\\d+)?)").find(text)
        return m?.groupValues?.getOrNull(1)
    }

    private fun isNewerVersion(candidate: String, current: String): Boolean {
        val cParts = candidate.split(".").map { it.toIntOrNull() ?: 0 }
        val curParts = current.split(".").map { it.toIntOrNull() ?: 0 }
        val len = maxOf(cParts.size, curParts.size)
        for (i in 0 until len) {
            val a = cParts.getOrElse(i) { 0 }
            val b = curParts.getOrElse(i) { 0 }
            if (a != b) return a > b
        }
        return false
    }
}
