package com.zx.movieflix.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.zx.movieflix.BuildConfig

class LocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("movieflix_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun getApiBaseUrl(): String =
        prefs.getString("api_base_url", BuildConfig.DEFAULT_API_BASE_URL)
            ?.trim()?.trimEnd('/')
            ?.ifBlank { BuildConfig.DEFAULT_API_BASE_URL }
            ?: BuildConfig.DEFAULT_API_BASE_URL

    fun getSettings(): AppSettings {
        val json = prefs.getString("app_settings", null) ?: return AppSettings()
        return runCatching {
            gson.fromJson(json, AppSettings::class.java) ?: AppSettings()
        }.getOrDefault(AppSettings())
    }

    fun saveSettings(settings: AppSettings) {
        prefs.edit().putString("app_settings", gson.toJson(settings)).apply()
    }

    fun getLastNotifiedVersion(): String =
        prefs.getString("last_notified_version", "") ?: ""

    fun setLastNotifiedVersion(version: String) {
        prefs.edit().putString("last_notified_version", version).apply()
    }

    fun isAdultTermsAccepted(): Boolean =
        prefs.getBoolean("adult_terms_accepted", false)

    fun setAdultTermsAccepted(accepted: Boolean) {
        prefs.edit().putBoolean("adult_terms_accepted", accepted).apply()
    }

    fun isOnboardingDone(): Boolean =
        prefs.getBoolean("onboarding_done_v1", false)

    fun setOnboardingDone(done: Boolean) {
        prefs.edit().putBoolean("onboarding_done_v1", done).apply()
    }

    fun getLastBroadcastId(): String =
        prefs.getString("last_broadcast_id", "") ?: ""

    fun setLastBroadcastId(id: String) {
        prefs.edit().putString("last_broadcast_id", id).apply()
    }

    fun getFavorites(): Set<String> = prefs.getStringSet("favorites", emptySet())?.toSet() ?: emptySet()

    fun setFavorites(keys: Set<String>) {
        prefs.edit().putStringSet("favorites", keys).apply()
    }

    fun getLikes(): Set<String> = prefs.getStringSet("likes", emptySet())?.toSet() ?: emptySet()

    fun setLikes(keys: Set<String>) {
        prefs.edit().putStringSet("likes", keys).apply()
    }

    fun getRecentSearches(): List<String> {
        val json = prefs.getString("recent_searches", null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson<List<String>>(json, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun addRecentSearch(query: String): List<String> {
        val clean = query.trim()
        if (clean.isEmpty()) return getRecentSearches()
        val updated = (listOf(clean) + getRecentSearches().filterNot { it.equals(clean, ignoreCase = true) }).take(8)
        prefs.edit().putString("recent_searches", gson.toJson(updated)).apply()
        return updated
    }

    fun getWatchHistory(): Map<String, WatchProgress> {
        val json = prefs.getString("watch_history", null) ?: return emptyMap()
        return runCatching {
            val type = object : TypeToken<Map<String, WatchProgress>>() {}.type
            gson.fromJson<Map<String, WatchProgress>>(json, type) ?: emptyMap()
        }.getOrDefault(emptyMap())
    }

    fun saveWatchProgress(key: String, positionMs: Long, durationMs: Long): Map<String, WatchProgress> {
        val current = getWatchHistory().toMutableMap()
        current[key] = WatchProgress(key = key, positionMs = positionMs, durationMs = durationMs)
        prefs.edit().putString("watch_history", gson.toJson(current)).apply()
        return current
    }

    fun clearWatchHistory() {
        prefs.edit().remove("watch_history").apply()
    }

    fun getDownloads(): Map<String, DownloadRecord> {
        val json = prefs.getString("downloads", null) ?: return emptyMap()
        return runCatching {
            val type = object : TypeToken<Map<String, DownloadRecord>>() {}.type
            gson.fromJson<Map<String, DownloadRecord>>(json, type) ?: emptyMap()
        }.getOrDefault(emptyMap())
    }

    fun saveDownloads(map: Map<String, DownloadRecord>) {
        prefs.edit().putString("downloads", gson.toJson(map)).apply()
    }

    fun cacheVideos(videos: List<VideoItem>) {
        prefs.edit().putString("cached_videos", gson.toJson(videos)).apply()
    }

    fun getCachedVideos(): List<VideoItem> {
        val json = prefs.getString("cached_videos", null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<VideoItem>>() {}.type
            gson.fromJson<List<VideoItem>>(json, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }

    fun cacheFolders(folders: List<ChannelFolder>) {
        prefs.edit().putString("cached_folders", gson.toJson(folders)).apply()
    }

    fun getCachedFolders(): List<ChannelFolder> {
        val json = prefs.getString("cached_folders", null) ?: return emptyList()
        return runCatching {
            val type = object : TypeToken<List<ChannelFolder>>() {}.type
            gson.fromJson<List<ChannelFolder>>(json, type) ?: emptyList()
        }.getOrDefault(emptyList())
    }
}
