package com.zx.movieflix

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.zx.movieflix.data.UpdateInfo
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.ui.AppViewModel
import com.zx.movieflix.ui.components.BottomTab
import com.zx.movieflix.ui.components.MovieFlixBottomBar
import com.zx.movieflix.ui.components.PopupAdDialog
import com.zx.movieflix.ui.screens.AboutScreen
import com.zx.movieflix.ui.screens.AdultScreen
import com.zx.movieflix.ui.screens.ChannelDetailScreen
import com.zx.movieflix.ui.screens.ChannelsScreen
import com.zx.movieflix.ui.screens.DownloadsScreen
import com.zx.movieflix.ui.screens.FavoritesScreen
import com.zx.movieflix.ui.screens.HomeScreen
import com.zx.movieflix.ui.screens.OnboardingScreen
import com.zx.movieflix.ui.screens.PlayerScreen
import com.zx.movieflix.ui.screens.SearchScreen
import com.zx.movieflix.ui.screens.SettingsScreen
import com.zx.movieflix.ui.screens.SplashScreen
import com.zx.movieflix.ui.screens.VideoDetailScreen
import com.zx.movieflix.ui.screens.WebVideoPlayerScreen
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
    var updateDialogInfo by remember { mutableStateOf<UpdateInfo?>(null) }

    // Request storage & notification runtime permissions cleanly once on startup
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { }

    LaunchedEffect(Unit) {
        val needed = mutableListOf<String>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.READ_MEDIA_VIDEO)
            }
        } else if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.P) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                needed.add(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
        if (needed.isNotEmpty()) {
            permissionLauncher.launch(needed.toTypedArray())
        }
    }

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
        val offlinePath = vm.playbackUriFor(video)
        val isLocalOffline = offlinePath.startsWith("file:") || offlinePath.startsWith("content:")
        val target = if (!isLocalOffline && video.shouldUseWebPlayer) "web_player" else "player"
        navController.navigate(target)
    }

    val openChannel: (com.zx.movieflix.data.ChannelFolder) -> Unit = { folder ->
        vm.selectChannel(folder)
        navController.navigate("channel_detail")
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavHost(
                navController = navController,
                startDestination = "splash"
            ) {
                composable("splash") {
                    SplashScreen(
                        onFinish = {
                            val nextRoute = if (state.onboardingDone) "home" else "onboarding"
                            navController.navigate(nextRoute) {
                                popUpTo("splash") { inclusive = true }
                            }
                        }
                    )
                }

                composable("onboarding") {
                    OnboardingScreen(
                        onComplete = {
                            vm.completeOnboarding()
                            navController.navigate("home") {
                                popUpTo("onboarding") { inclusive = true }
                            }
                        }
                    )
                }
                composable("home") {
                    HomeScreen(
                        state = state,
                        thumbLoader = vm.thumbLoader,
                        onRefresh = { vm.refreshAll() },
                        onOpenSearch = { navController.navigate("search") },
                        onOpenFavorites = { navController.navigate("favorites") },
                        onOpenChannels = {
                            navController.navigate("channels") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onOpenChannel = openChannel,
                        onOpenVideo = openVideoDetail,
                        onPlayNow = playVideo,
                        onToggleFavorite = { vm.toggleFavorite(it) },
                        onClearHistory = { vm.clearWatchHistory() },
                        onUpdateClick = { info -> updateDialogInfo = info }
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
                            settings = state.settings,
                            thumbLoader = vm.thumbLoader,
                            onBack = { navController.popBackStack() },
                            onRefresh = { vm.refreshAll() },
                            onOpenVideo = openVideoDetail,
                            onPlayNow = playVideo,
                            onDownload = { vm.startDownload(it) }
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
                        onClearAll = { vm.clearAllDownloads() }
                    )
                }

                composable("adult") {
                    AdultScreen(
                        state = state,
                        downloads = downloads,
                        thumbLoader = vm.thumbLoader,
                        onAcceptTerms = { vm.acceptAdultTerms() },
                        onLockAdult = { vm.lockAdultSection() },
                        onExitToHome = {
                            navController.navigate("home") {
                                popUpTo("home") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onRefresh = { vm.refreshAll() },
                        onPlayVideo = playVideo,
                        onOpenDetail = openVideoDetail,
                        onToggleFavorite = { vm.toggleFavorite(it) },
                        onDownload = { vm.startDownload(it) }
                    )
                }

                composable("settings") {
                    SettingsScreen(
                        settings = state.settings,
                        adultTermsAccepted = state.adultTermsAccepted,
                        isCheckingUpdate = state.isCheckingUpdate,
                        onUpdateSetting = { vm.updateSetting(it) },
                        onCheckUpdates = { vm.checkForUpdates(manual = true) },
                        onLockAdult = { vm.lockAdultSection() },
                        onOpenAbout = { navController.navigate("about") },
                        onClearCache = { vm.clearAllCaches() },
                        onResetDefaults = { vm.resetSettings() }
                    )
                }

                composable("about") {
                    AboutScreen(
                        onClearCache = { vm.clearAllCaches() },
                        onShowMessage = { vm.showMessage(it) }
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
                        val nextEp = vm.nextEpisodeOf(video)
                        val savedPos = state.watchHistory[video.key]?.let { wp ->
                            if (wp.fraction < 0.95f) wp.positionMs else 0L
                        } ?: 0L
                        PlayerScreen(
                            video = video,
                            playbackUri = vm.playbackUriFor(video),
                            startPositionMs = savedPos,
                            nextEpisode = nextEp,
                            isLiked = state.likes.contains(video.key),
                            isFavorite = state.favorites.contains(video.key),
                            download = downloads[video.key],
                            nextEpisodeDownload = nextEp?.let { downloads[it.key] },
                            related = vm.relatedVideos(video),
                            settings = state.settings,
                            thumbLoader = vm.thumbLoader,
                            onBack = { navController.popBackStack() },
                            onToggleLike = { vm.toggleLike(it) },
                            onToggleFavorite = { vm.toggleFavorite(it) },
                            onDownload = { vid, silent -> vm.startDownload(vid, silent = silent) },
                            onShare = { vm.shareVideo(context, it) },
                            onSaveProgress = { k, pos, dur -> vm.saveWatchProgress(k, pos, dur) },
                            onSaveSpeed = { spd -> vm.savePlaybackSpeed(spd) },
                            onOpenRelated = { item ->
                                vm.selectVideo(item)
                                val offlinePath = vm.playbackUriFor(item)
                                val isLocalOffline = offlinePath.startsWith("file:") || offlinePath.startsWith("content:")
                                val target = if (!isLocalOffline && item.shouldUseWebPlayer) "web_player" else "player"
                                navController.navigate(target) {
                                    popUpTo("player") { inclusive = true }
                                }
                            },
                            onOpenInWebPlayer = { item ->
                                vm.selectVideo(item)
                                navController.navigate("web_player") {
                                    popUpTo("player") { inclusive = true }
                                }
                            }
                        )
                    }
                }

                composable("web_player") {
                    val video = state.selectedVideo
                    if (video != null) {
                        val nextEp = vm.nextEpisodeOf(video)
                        WebVideoPlayerScreen(
                            video = video,
                            settings = state.settings,
                            nextEpisode = nextEp,
                            isLiked = state.likes.contains(video.key),
                            isFavorite = state.favorites.contains(video.key),
                            onToggleLike = { vm.toggleLike(it) },
                            onToggleFavorite = { vm.toggleFavorite(it) },
                            onShare = { vm.shareVideo(context, it) },
                            onOpenNext = { item ->
                                vm.selectVideo(item)
                                val offlinePath = vm.playbackUriFor(item)
                                val isLocalOffline = offlinePath.startsWith("file:") || offlinePath.startsWith("content:")
                                val target = if (!isLocalOffline && item.shouldUseWebPlayer) "web_player" else "player"
                                navController.navigate(target) {
                                    popUpTo("web_player") { inclusive = true }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        if (showBottomBar) {
            Box(modifier = Modifier.align(Alignment.BottomCenter)) {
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
    }

    val pastIntro = currentRoute != "splash" && currentRoute != "onboarding"

    // Live Broadcast Notification Dialog (sent from Admin Panel)
    if (pastIntro) {
        state.activeBroadcast?.let { bc ->
            AlertDialog(
                onDismissRequest = { vm.dismissBroadcast() },
                containerColor = AppColors.BgElevated,
                title = {
                    Text(bc.title, color = Color.White, fontWeight = FontWeight.ExtraBold)
                },
                text = {
                    Text(bc.message, color = AppColors.TextSecondary, fontSize = 13.5.sp)
                },
                confirmButton = {
                    Button(
                        onClick = {
                            vm.dismissBroadcast()
                            if (!bc.actionUrl.isNullOrBlank()) {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(bc.actionUrl)).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(intent) }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                    ) {
                        Text(if (!bc.actionUrl.isNullOrBlank()) "Open" else "Got It", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = if (!bc.actionUrl.isNullOrBlank()) {
                    {
                        TextButton(onClick = { vm.dismissBroadcast() }) {
                            Text("Close", color = AppColors.TextSecondary)
                        }
                    }
                } else null
            )
        }

        // Live Remote-Published Popup Ad (shown at most once per session)
        if (state.activeBroadcast == null) {
            state.popupAd?.let { ad ->
                PopupAdDialog(
                    ad = ad,
                    onDismiss = { vm.dismissPopupAd() }
                )
            }
        }
    }

    updateDialogInfo?.let { info ->
        AlertDialog(
            onDismissRequest = { updateDialogInfo = null },
            containerColor = AppColors.BgElevated,
            title = {
                Text("New Update · v${info.version}", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(info.notes, color = AppColors.TextSecondary, fontSize = 13.sp)
            },
            confirmButton = {
                Button(
                    onClick = {
                        updateDialogInfo = null
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl)).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                ) {
                    Text("Download APK", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    updateDialogInfo = null
                    vm.dismissUpdate()
                }) {
                    Text("Later", color = AppColors.TextSecondary)
                }
            }
        )
    }
}
