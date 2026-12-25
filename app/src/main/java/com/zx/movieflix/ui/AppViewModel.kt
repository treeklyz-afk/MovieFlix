package com.zx.movieflix.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zx.movieflix.data.ApiClient
import com.zx.movieflix.data.ChannelFolder
import com.zx.movieflix.data.DownloadRecord
import com.zx.movieflix.data.HealthResponse
import com.zx.movieflix.data.LocalStore
import com.zx.movieflix.data.VideoDownloadManager
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.data.WatchProgress
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val apiBaseUrl: String = "",
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val health: HealthResponse? = null,
    val videos: List<VideoItem> = emptyList(),
    val folders: List<ChannelFolder> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val likes: Set<String> = emptySet(),
    val recentSearches: List<String> = emptyList(),
    val watchHistory: Map<String, WatchProgress> = emptyMap(),
    val selectedChannel: ChannelFolder? = null,
    val selectedVideo: VideoItem? = null,
    val message: String? = null,
) {
    val videosByChannel: Map<String, List<VideoItem>>
        get() = videos.groupBy { it.channelName }

    fun findVideoByKey(key: String): VideoItem? = videos.firstOrNull { it.key == key }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val store = LocalStore(application)
    val apiClient = ApiClient(store.getApiBaseUrl())
    val downloadManager = VideoDownloadManager(application, store)
    val thumbLoader = VideoThumbLoader(application)

    private val initialVideos = store.getCachedVideos()
    private val initialFolders = store.getCachedFolders()

    private val _uiState = MutableStateFlow(
        AppUiState(
            apiBaseUrl = store.getApiBaseUrl(),
            isLoading = initialVideos.isEmpty(),
            videos = initialVideos,
            folders = initialFolders,
            favorites = store.getFavorites(),
            likes = store.getLikes(),
            recentSearches = store.getRecentSearches(),
            watchHistory = store.getWatchHistory(),
        )
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()
    val downloads: StateFlow<Map<String, DownloadRecord>> = downloadManager.downloads

    init {
        refreshAll(initial = initialVideos.isEmpty())
    }

    fun refreshAll(initial: Boolean = false) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = initial && it.videos.isEmpty(),
                    isRefreshing = !initial,
                    error = null
                )
            }
            try {
                val healthDeferred = async { runCatching { apiClient.fetchHealth() }.getOrNull() }
                val foldersDeferred = async { apiClient.fetchFolders() }
                val videosDeferred = async { apiClient.fetchVideos() }

                val health = healthDeferred.await()
                val folders = foldersDeferred.await()
                val videos = videosDeferred.await()

                // Merge any folder paths present on videos in case a folder has no .folder marker
                val mergedMap = LinkedHashMap<String, ChannelFolder>()
                folders.forEach { mergedMap[it.path] = it }
                videos.forEach { v ->
                    if (v.folder.isNotBlank() && !mergedMap.containsKey(v.folder)) {
                        mergedMap[v.folder] = ChannelFolder(
                            path = v.folder,
                            name = v.folder.substringAfterLast("/"),
                            parent = v.folder.substringBeforeLast("/", "")
                        )
                    }
                }
                val finalFolders = mergedMap.values.sortedBy { f -> f.name.lowercase() }
                store.cacheVideos(videos)
                store.cacheFolders(finalFolders)

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        health = health,
                        folders = finalFolders,
                        videos = videos,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = e.message ?: "Failed to connect to Cloudflare backend"
                    )
                }
            }
        }
    }

    fun updateApiBaseUrl(newUrl: String) {
        val clean = newUrl.trim().trimEnd('/')
        if (!clean.startsWith("http://") && !clean.startsWith("https://")) {
            _uiState.update { it.copy(message = "URL https:// se start hona chahiye") }
            return
        }
        store.setApiBaseUrl(clean)
        apiClient.updateBaseUrl(clean)
        _uiState.update { it.copy(apiBaseUrl = clean, message = "Backend URL updated!") }
        refreshAll(initial = true)
    }

    fun toggleFavorite(video: VideoItem) {
        val current = _uiState.value.favorites.toMutableSet()
        val added = if (current.contains(video.key)) {
            current.remove(video.key); false
        } else {
            current.add(video.key); true
        }
        store.setFavorites(current)
        _uiState.update {
            it.copy(
                favorites = current,
                message = if (added) "Saved to Favorites" else "Removed from Favorites"
            )
        }
    }

    fun toggleLike(video: VideoItem) {
        val current = _uiState.value.likes.toMutableSet()
        val added = if (current.contains(video.key)) {
            current.remove(video.key); false
        } else {
            current.add(video.key); true
        }
        store.setLikes(current)
        _uiState.update {
            it.copy(
                likes = current,
                message = if (added) "Liked video" else "Like removed"
            )
        }
    }

    fun addSearchQuery(query: String) {
        val updated = store.addRecentSearch(query)
        _uiState.update { it.copy(recentSearches = updated) }
    }

    fun saveWatchProgress(key: String, positionMs: Long, durationMs: Long) {
        if (durationMs <= 0L) return
        val updated = store.saveWatchProgress(key, positionMs, durationMs)
        _uiState.update { it.copy(watchHistory = updated) }
    }

    fun selectVideo(video: VideoItem) {
        _uiState.update { it.copy(selectedVideo = video) }
    }

    fun selectChannel(folder: ChannelFolder) {
        _uiState.update { it.copy(selectedChannel = folder) }
    }

    fun startDownload(video: VideoItem) {
        downloadManager.startOrResume(video)
        _uiState.update { it.copy(message = "Downloading: ${video.displayTitle}") }
    }

    fun pauseDownload(key: String) = downloadManager.pause(key)

    fun deleteDownload(key: String) {
        downloadManager.delete(key)
        _uiState.update { it.copy(message = "Download removed") }
    }

    fun clearAllDownloads() {
        downloadManager.clearAll()
        _uiState.update { it.copy(message = "All downloads cleared") }
    }

    fun clearThumbCache() {
        thumbLoader.clearCache()
        _uiState.update { it.copy(message = "Thumbnail cache cleared") }
    }

    fun shareVideo(context: Context, video: VideoItem) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, video.displayTitle)
            putExtra(Intent.EXTRA_TEXT, "${video.displayTitle}\nWatch now: ${video.streamUrl}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share Video"))
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(message = msg) }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun playbackUriFor(video: VideoItem): String {
        val local = downloadManager.getLocalFileIfCompleted(video.key)
        return local?.toURI()?.toString() ?: video.streamUrl
    }

    fun isDownloaded(key: String): Boolean = downloadManager.getLocalFileIfCompleted(key) != null

    fun relatedVideos(video: VideoItem): List<VideoItem> {
        val all = _uiState.value.videos
        val sameFolder = all.filter { it.folder == video.folder && it.key != video.key }
        if (sameFolder.size >= 3) return sameFolder
        val others = all.filter { it.folder != video.folder && it.key != video.key }
        return (sameFolder + others).take(12)
    }

    fun videosInChannel(channel: ChannelFolder): List<VideoItem> =
        _uiState.value.videos.filter {
            it.folder.equals(channel.path, ignoreCase = true) ||
                it.folder.startsWith("${channel.path}/", ignoreCase = true)
        }
}
