package com.zx.movieflix

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.ui.AppViewModel
import com.zx.movieflix.ui.components.BackendSettingsDialog
import com.zx.movieflix.ui.components.BottomTab
import com.zx.movieflix.ui.components.MovieFlixBottomBar
import com.zx.movieflix.ui.screens.ChannelDetailScreen
import com.zx.movieflix.ui.screens.ChannelsScreen
import com.zx.movieflix.ui.screens.DownloadsScreen
import com.zx.movieflix.ui.screens.FavoritesScreen
import com.zx.movieflix.ui.screens.HomeScreen
import com.zx.movieflix.ui.screens.PlayerScreen
import com.zx.movieflix.ui.screens.SearchScreen
import com.zx.movieflix.ui.screens.VideoDetailScreen
import com.zx.movieflix.ui.theme.AppColors
import com.zx.movieflix.ui.theme.MovieFlixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieFlixTheme {
                MovieFlixRoot()
            }
        }
    }
}

@Composable
private fun MovieFlixRoot(vm: AppViewModel = viewModel()) {
    val navController = rememberNavController()
    val state by vm.uiState.collectAsState()
    val downloads by vm.downloads.collectAsState()
    val context = LocalContext.current
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    var showSettings by remember { mutableStateOf(false) }

    LaunchedEffect(state.message) {
        state.message?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            vm.consumeMessage()
        }
    }

    val showBottomBar = currentRoute in BottomTab.entries.map { it.route }

    val openVideoDetail: (VideoItem) -> Unit = { video ->
        vm.selectVideo(video)
        navController.navigate("detail")
    }

    val playVideo: (VideoItem) -> Unit = { video ->
        vm.selectVideo(video)
        navController.navigate("player")
    }

    val openChannel: (com.zx.movieflix.data.ChannelFolder) -> Unit = { folder ->
        vm.selectChannel(folder)
        navController.navigate("channel_detail")
    }

    Scaffold(
        containerColor = AppColors.Bg,
        bottomBar = {
            if (showBottomBar) {
                MovieFlixBottomBar(
                    currentRoute = currentRoute,
                    onSelect = { tab ->
                        if (currentRoute != tab.route) {
                            navController.navigate(tab.route) {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.Bg)
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            NavHost(
                navController = navController,
                startDestination = "home"
            ) {
                composable("home") {
                    HomeScreen(
                        state = state,
                        downloads = downloads,
                        thumbLoader = vm.thumbLoader,
                        onRefresh = { vm.refreshAll() },
                        onOpenSettings = { showSettings = true },
                        onOpenChannels = {
                            navController.navigate("channels") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenChannel = openChannel,
                        onOpenVideo = openVideoDetail,
                        onPlayNow = playVideo
                    )
                }

                composable("channels") {
                    ChannelsScreen(
                        state = state,
                        thumbLoader = vm.thumbLoader,
                        onBack = { navController.popBackStack() },
                        onOpenSearch = { navController.navigate("search") },
                        onOpenChannel = openChannel
                    )
                }

                composable("channel_detail") {
                    val channel = state.selectedChannel
                    if (channel != null) {
                        ChannelDetailScreen(
                            channel = channel,
                            videos = vm.videosInChannel(channel),
                            watchHistory = state.watchHistory,
                            downloads = downloads,
                            thumbLoader = vm.thumbLoader,
                            onBack = { navController.popBackStack() },
                            onRefresh = { vm.refreshAll() },
                            onOpenVideo = openVideoDetail
                        )
                    }
                }

                composable("search") {
                    SearchScreen(
                        state = state,
                        thumbLoader = vm.thumbLoader,
                        onBack = { navController.popBackStack() },
                        onOpenVideo = openVideoDetail,
                        onPlayNow = playVideo,
                        onSearchSubmitted = { vm.addSearchQuery(it) }
                    )
                }

                composable("favorites") {
                    FavoritesScreen(
                        state = state,
                        downloads = downloads,
                        thumbLoader = vm.thumbLoader,
                        onBack = { navController.popBackStack() },
                        onOpenVideo = openVideoDetail
                    )
                }

                composable("downloads") {
                    DownloadsScreen(
                        downloads = downloads,
                        health = state.health,
                        thumbLoader = vm.thumbLoader,
                        onBack = { navController.popBackStack() },
                        onPlayOffline = { rec ->
                            val video = state.findVideoByKey(rec.key) ?: VideoItem(
                                id = rec.key,
                                key = rec.key,
                                name = rec.title,
                                title = rec.title,
                                folder = rec.channel,
                                size = rec.totalBytes,
                                streamUrl = rec.streamUrl
                            )
                            playVideo(video)
                        },
                        onPause = { vm.pauseDownload(it) },
                        onResume = { rec ->
                            val video = state.findVideoByKey(rec.key) ?: VideoItem(
                                id = rec.key,
                                key = rec.key,
                                name = rec.title,
                                title = rec.title,
                                folder = rec.channel,
                                size = rec.totalBytes,
                                streamUrl = rec.streamUrl
                            )
                            vm.startDownload(video)
                        },
                        onDelete = { vm.deleteDownload(it) },
                        onClearAll = { vm.clearAllDownloads() },
                        onOpenSettings = { showSettings = true }
                    )
                }

                composable("detail") {
                    val video = state.selectedVideo
                    if (video != null) {
                        VideoDetailScreen(
                            video = video,
                            isFavorite = state.favorites.contains(video.key),
                            download = downloads[video.key],
                            watchProgress = state.watchHistory[video.key],
                            related = vm.relatedVideos(video),
                            thumbLoader = vm.thumbLoader,
                            onBack = { navController.popBackStack() },
                            onWatchNow = playVideo,
                            onDownload = { vm.startDownload(it) },
                            onToggleFavorite = { vm.toggleFavorite(it) },
                            onShare = { vm.shareVideo(context, it) },
                            onCopyToast = { vm.showMessage("Stream URL copied!") },
                            onOpenRelated = { item ->
                                vm.selectVideo(item)
                                navController.navigate("detail") {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                }

                composable("player") {
                    val video = state.selectedVideo
                    if (video != null) {
                        val savedPos = state.watchHistory[video.key]?.let { wp ->
                            if (wp.fraction < 0.95f) wp.positionMs else 0L
                        } ?: 0L
                        PlayerScreen(
                            video = video,
                            playbackUri = vm.playbackUriFor(video),
                            startPositionMs = savedPos,
                            isLiked = state.likes.contains(video.key),
                            isFavorite = state.favorites.contains(video.key),
                            download = downloads[video.key],
                            related = vm.relatedVideos(video),
                            thumbLoader = vm.thumbLoader,
                            onBack = { navController.popBackStack() },
                            onToggleLike = { vm.toggleLike(it) },
                            onToggleFavorite = { vm.toggleFavorite(it) },
                            onDownload = { vm.startDownload(it) },
                            onShare = { vm.shareVideo(context, it) },
                            onSaveProgress = { k, pos, dur -> vm.saveWatchProgress(k, pos, dur) },
                            onOpenRelated = { item ->
                                vm.selectVideo(item)
                                navController.navigate("player") {
                                    popUpTo("player") { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showSettings) {
        BackendSettingsDialog(
            currentUrl = state.apiBaseUrl,
            health = state.health,
            onDismiss = { showSettings = false },
            onSaveUrl = { vm.updateApiBaseUrl(it) },
            onClearThumbs = { vm.clearThumbCache() }
        )
    }
}
