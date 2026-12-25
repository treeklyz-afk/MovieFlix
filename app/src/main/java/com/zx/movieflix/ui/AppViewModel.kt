package com.zx.movieflix.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.zx.movieflix.BuildConfig
import com.zx.movieflix.data.AdItem
import com.zx.movieflix.data.AdsConfig
import com.zx.movieflix.data.ApiClient
import com.zx.movieflix.data.AppSettings
import com.zx.movieflix.data.BroadcastMessage
import com.zx.movieflix.data.ChannelFolder
import com.zx.movieflix.data.DownloadRecord
import com.zx.movieflix.data.LocalStore
import com.zx.movieflix.data.NotificationHelper
import com.zx.movieflix.data.PlayerCache
import com.zx.movieflix.data.UpdateChecker
import com.zx.movieflix.data.UpdateInfo
import com.zx.movieflix.data.VideoDownloadManager
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.data.WatchProgress
import com.zx.movieflix.data.sortedSerially
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isCheckingUpdate: Boolean = false,
    val error: String? = null,
    val videos: List<VideoItem> = emptyList(),
    val folders: List<ChannelFolder> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val likes: Set<String> = emptySet(),
    val recentSearches: List<String> = emptyList(),
    val watchHistory: Map<String, WatchProgress> = emptyMap(),
    val settings: AppSettings = AppSettings(),
    val adultTermsAccepted: Boolean = false,
    val onboardingDone: Boolean = false,
    val adsConfig: AdsConfig = AdsConfig(),
    val activeBroadcast: BroadcastMessage? = null,
    val popupAd: AdItem? = null,
    val updateInfo: UpdateInfo? = null,
    val selectedChannel: ChannelFolder? = null,
    val selectedVideo: VideoItem? = null,
    val message: String? = null,
) {
    fun findVideoByKey(key: String): VideoItem? = videos.firstOrNull { it.key == key }
    val regularVideos: List<VideoItem> get() = videos.filter { !it.isAdult }
    val adultVideos: List<VideoItem> get() = videos.filter { it.isAdult }
    val activeBannerAds: List<AdItem>
        get() = if (adsConfig.enabled) adsConfig.items.filter { it.active && it.placement != "popup" } else emptyList()
    val regularFolders: List<ChannelFolder>
        get() = folders.filter { f ->
            !f.isAdult && regularVideos.any { v -> v.folder.equals(f.path, true) || v.folder.startsWith("${f.path}/", true) }
                || (!f.isAdult && videos.none { v -> v.folder.equals(f.path, true) || v.folder.startsWith("${f.path}/", true) })
        }
    val adultFolders: List<ChannelFolder>
        get() = folders.filter { f ->
            f.isAdult || adultVideos.any { v -> v.folder.equals(f.path, true) || v.folder.startsWith("${f.path}/", true) }
        }
}

class AppViewModel(application: Application) : AndroidViewModel(application) {
    val store = LocalStore(application)
    // Runs silently in the background — never exposed anywhere in the UI.
    private val apiClient = ApiClient(application, BuildConfig.DEFAULT_API_BASE_URL)
    val downloadManager = VideoDownloadManager(application, store)
    val thumbLoader = VideoThumbLoader(application)
    private var popupShownThisSession = false

    private val initialVideos = store.getCachedVideos().sortedSerially()
    private val initialFolders = store.getCachedFolders()

    private val _uiState = MutableStateFlow(
        AppUiState(
            isLoading = initialVideos.isEmpty(),
            videos = initialVideos,
            folders = initialFolders,
            favorites = store.getFavorites(),
            likes = store.getLikes(),
            recentSearches = store.getRecentSearches(),
            watchHistory = store.getWatchHistory(),
            settings = store.getSettings(),
            adultTermsAccepted = store.isAdultTermsAccepted(),
            onboardingDone = store.isOnboardingDone(),
        )
    )
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()
    val downloads: StateFlow<Map<String, DownloadRecord>> = downloadManager.downloads

    init {
        NotificationHelper.ensureChannels(application)
        refreshAll(initial = initialVideos.isEmpty())
        checkForUpdates(manual = false)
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
                val foldersDeferred = async { apiClient.fetchFolders() }
                val videosDeferred = async { apiClient.fetchVideos() }
                val configDeferred = async { apiClient.fetchAppConfig() }

                val folders = foldersDeferred.await()
                val videos = videosDeferred.await().sortedSerially()
                val appConfig = configDeferred.await()

                val mergedMap = LinkedHashMap<String, ChannelFolder>()
                folders.forEach { mergedMap[it.path] = it }
                videos.forEach { v ->
                    if (v.folder.isNotBlank() && !mergedMap.containsKey(v.folder)) {
                        mergedMap[v.folder] = ChannelFolder(
                            path = v.folder,
                            name = v.folder.substringAfterLast("/"),
                            parent = v.folder.substringBeforeLast("/", ""),
                            isAdult = v.isAdult,
                            thumbnailUrl = v.thumbnailUrl
                        )
                    }
                }
                val finalFolders = mergedMap.values.sortedBy { f -> f.name.lowercase() }
                store.cacheVideos(videos)
                store.cacheFolders(finalFolders)

                // Check for new Broadcast Notification
                val latestBc = appConfig.broadcasts.firstOrNull()
                var newBc: BroadcastMessage? = null
                if (latestBc != null && latestBc.id.isNotBlank() && latestBc.id != store.getLastBroadcastId()) {
                    store.setLastBroadcastId(latestBc.id)
                    newBc = latestBc
                    NotificationHelper.showBroadcastNotification(getApplication(), latestBc)
                }

                // Check for Popup Ad (once per session)
                val popupCandidate = if (!popupShownThisSession && appConfig.ads.enabled) {
                    appConfig.ads.items.firstOrNull { it.active && it.placement == "popup" }
                } else null
                if (popupCandidate != null) popupShownThisSession = true

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        folders = finalFolders,
                        videos = videos,
                        adsConfig = appConfig.ads,
                        activeBroadcast = newBc ?: it.activeBroadcast,
                        popupAd = popupCandidate ?: it.popupAd,
                        error = null
                    )
                }
            } catch (_: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = "Unable to connect. Please check your internet connection."
                    )
                }
            }
        }
    }

    fun completeOnboarding() {
        store.setOnboardingDone(true)
        _uiState.update { it.copy(onboardingDone = true) }
    }

    fun dismissBroadcast() {
        _uiState.update { it.copy(activeBroadcast = null) }
    }

    fun dismissPopupAd() {
        _uiState.update { it.copy(popupAd = null) }
    }

    fun acceptAdultTerms() {
        store.setAdultTermsAccepted(true)
        _uiState.update { it.copy(adultTermsAccepted = true) }
    }

    fun lockAdultSection() {
        store.setAdultTermsAccepted(false)
        _uiState.update { it.copy(adultTermsAccepted = false, message = "18+ section locked") }
    }

    fun updateSetting(transform: (AppSettings) -> AppSettings) {
        val next = transform(_uiState.value.settings)
        store.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    fun resetSettings() {
        val defaults = AppSettings()
        store.saveSettings(defaults)
        _uiState.update { it.copy(settings = defaults, message = "Settings reset to defaults") }
    }

    fun savePlaybackSpeed(speed: Float) {
        if (_uiState.value.settings.rememberSpeed) {
            updateSetting { it.copy(savedPlaybackSpeed = speed) }
        }
    }

    fun checkForUpdates(manual: Boolean = false) {
        if (_uiState.value.isCheckingUpdate) return
        viewModelScope.launch {
            if (manual) _uiState.update { it.copy(isCheckingUpdate = true) }
            val info = UpdateChecker.checkLatestRelease()
            _uiState.update {
                it.copy(
                    isCheckingUpdate = false,
                    updateInfo = info,
                    message = when {
                        manual && info != null -> "Update v${info.version} available!"
                        manual && info == null -> "You are on the latest version (v${BuildConfig.VERSION_NAME})"
                        else -> it.message
                    }
                )
            }
            if (info != null && _uiState.value.settings.updateNotifications) {
                val lastNotified = store.getLastNotifiedVersion()
                if (manual || lastNotified != info.version) {
                    NotificationHelper.showUpdateNotification(getApplication(), info)
                    store.setLastNotifiedVersion(info.version)
                }
            }
        }
    }

    fun dismissUpdate() {
        _uiState.update { it.copy(updateInfo = null) }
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
                message = if (added) "Saved to Library" else "Removed from Library"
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
                message = if (added) "Liked" else "Like removed"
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

    fun clearWatchHistory() {
        store.clearWatchHistory()
        _uiState.update { it.copy(watchHistory = emptyMap(), message = "Continue Watching cleared") }
    }

    fun selectVideo(video: VideoItem) {
        _uiState.update { it.copy(selectedVideo = video) }
    }

    fun selectChannel(folder: ChannelFolder) {
        _uiState.update { it.copy(selectedChannel = folder) }
    }

    fun startDownload(video: VideoItem, silent: Boolean = false) {
        if (video.shouldUseWebPlayer) {
            if (!silent) _uiState.update { it.copy(message = "This video streams directly in Smart Web Player") }
            return
        }
        val wifiOnly = _uiState.value.settings.wifiOnlyDownloads
        val started = downloadManager.startOrResume(video, wifiOnly = wifiOnly)
        if (!started) {
            if (!silent) _uiState.update { it.copy(message = "Connect to Wi-Fi to download (Wi-Fi Only is ON)") }
        } else if (!silent) {
            _uiState.update { it.copy(message = "Saving ${video.displayTitle} to Downloads/zx") }
        }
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

    fun clearAllCaches() {
        thumbLoader.clearCache()
        PlayerCache.clearCache(getApplication())
        _uiState.update { it.copy(message = "App cache cleared") }
    }

    fun shareVideo(context: Context, video: VideoItem) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${video.channelName} - ${video.displayTitle}")
            putExtra(Intent.EXTRA_TEXT, "Watch ${video.channelName} — ${video.displayTitle} on MovieFlix!")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share Episode"))
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(message = msg) }
    }

    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    fun playbackUriFor(video: VideoItem): String {
        val local = downloadManager.getPlayableUriIfCompleted(video.key)
        return local ?: video.streamUrl
    }

    fun videosInChannel(channel: ChannelFolder): List<VideoItem> =
        _uiState.value.videos.filter {
            (it.folder.equals(channel.path, ignoreCase = true) ||
                it.folder.startsWith("${channel.path}/", ignoreCase = true)) &&
                it.isAdult == channel.isAdult
        }.sortedSerially()

    fun relatedVideos(video: VideoItem): List<VideoItem> {
        val scoped = _uiState.value.videos.filter { it.isAdult == video.isAdult }
        val sameFolder = scoped
            .filter { it.folder == video.folder && it.key != video.key }
            .sortedSerially()
        if (sameFolder.isNotEmpty()) return sameFolder
        return scoped.filter { it.key != video.key }.take(12)
    }

    fun nextEpisodeOf(video: VideoItem): VideoItem? {
        val channelEpisodes = _uiState.value.videos
            .filter { it.folder == video.folder && it.isAdult == video.isAdult }
            .sortedSerially()
        val idx = channelEpisodes.indexOfFirst { it.key == video.key }
        return if (idx != -1 && idx + 1 < channelEpisodes.size) channelEpisodes[idx + 1] else null
    }
}
