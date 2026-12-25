package com.zx.movieflix.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.ThumbUpOffAlt
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.zx.movieflix.data.AppSettings
import com.zx.movieflix.data.DownloadRecord
import com.zx.movieflix.data.DownloadStatus
import com.zx.movieflix.data.PlayerCache
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.data.formatDuration
import com.zx.movieflix.ui.components.SectionHeader
import com.zx.movieflix.ui.components.VideoPosterCard
import com.zx.movieflix.ui.theme.AppColors
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    video: VideoItem,
    playbackUri: String,
    startPositionMs: Long,
    nextEpisode: VideoItem?,
    isLiked: Boolean,
    isFavorite: Boolean,
    download: DownloadRecord?,
    nextEpisodeDownload: DownloadRecord?,
    related: List<VideoItem>,
    settings: AppSettings,
    thumbLoader: VideoThumbLoader,
    onBack: () -> Unit,
    onToggleLike: (VideoItem) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit,
    onDownload: (VideoItem, Boolean) -> Unit,
    onShare: (VideoItem) -> Unit,
    onSaveProgress: (String, Long, Long) -> Unit,
    onSaveSpeed: (Float) -> Unit,
    onOpenRelated: (VideoItem) -> Unit,
    onOpenInWebPlayer: ((VideoItem) -> Unit)? = null
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val haptics = LocalHapticFeedback.current

    var isFullscreen by remember { mutableStateOf(settings.autoFullscreen) }
    var showControls by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playerError by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(settings.startMuted) }
    var currentPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isSeeking by remember { mutableStateOf(false) }
    var seekPreviewMs by remember { mutableLongStateOf(0L) }
    var seekFeedback by remember { mutableStateOf<String?>(null) }
    var playbackSpeed by remember { mutableFloatStateOf(if (settings.rememberSpeed) settings.savedPlaybackSpeed else 1f) }
    var speedMenuOpen by remember { mutableStateOf(false) }
    var resizeMode by remember { mutableIntStateOf(AspectRatioFrameLayout.RESIZE_MODE_FIT) }
    var autoDownloadedNext by remember(video.key) { mutableStateOf(false) }
    val isRemoteStream = playbackUri.startsWith("http://", true) || playbackUri.startsWith("https://", true)

    val exoPlayer = remember(playbackUri, settings.enableVideoCache) {
        val mediaSourceFactory = DefaultMediaSourceFactory(
            PlayerCache.buildDataSourceFactory(context, useCache = settings.enableVideoCache)
        )
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .build()
            .apply {
                setMediaItem(MediaItem.fromUri(playbackUri))
                repeatMode = if (settings.loopVideo) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
                volume = if (settings.startMuted) 0f else 1f
                playbackParameters = PlaybackParameters(
                    if (settings.rememberSpeed) settings.savedPlaybackSpeed else 1f
                )
                prepare()
                if (settings.resumePlayback && startPositionMs > 5000L) seekTo(startPositionMs)
                playWhenReady = true
            }
    }

    // FIX: Keep phone screen awake during playback (clears cleanly when paused or leaving player)
    LaunchedEffect(settings.keepScreenOn, isPlaying) {
        activity?.let { act ->
            if (settings.keepScreenOn && isPlaying) {
                act.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                act.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    LaunchedEffect(settings.loopVideo) {
        exoPlayer.repeatMode = if (settings.loopVideo) Player.REPEAT_MODE_ONE else Player.REPEAT_MODE_OFF
    }

    LaunchedEffect(isMuted) {
        exoPlayer.volume = if (isMuted) 0f else 1f
    }

    // Auto-download next episode in background if setting enabled
    LaunchedEffect(video.key, settings.autoDownloadNext, nextEpisode) {
        if (settings.autoDownloadNext && nextEpisode != null && !autoDownloadedNext && nextEpisodeDownload == null) {
            delay(3500L)
            autoDownloadedNext = true
            onDownload(nextEpisode, true)
        }
    }

    LaunchedEffect(seekFeedback) {
        if (seekFeedback != null) {
            delay(700L)
            seekFeedback = null
        }
    }

    LaunchedEffect(isFullscreen) {
        activity?.let { act ->
            val controller = WindowCompat.getInsetsController(act.window, act.window.decorView)
            if (isFullscreen) {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    BackHandler {
        if (isFullscreen) isFullscreen = false else {
            onSaveProgress(video.key, exoPlayer.currentPosition, exoPlayer.duration)
            onBack()
        }
    }

    DisposableEffect(exoPlayer, nextEpisode, settings.autoPlayNext, settings.loopVideo) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }
            override fun onPlaybackStateChanged(state: Int) {
                isBuffering = state == Player.STATE_BUFFERING
                if (state == Player.STATE_READY) {
                    playerError = false
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                } else if (state == Player.STATE_ENDED && settings.autoPlayNext && !settings.loopVideo && nextEpisode != null) {
                    onSaveProgress(video.key, exoPlayer.duration, exoPlayer.duration)
                    onOpenRelated(nextEpisode)
                }
            }
            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playerError = true
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            onSaveProgress(video.key, exoPlayer.currentPosition, exoPlayer.duration)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
            activity?.let { act ->
                act.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(act.window, act.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    LaunchedEffect(exoPlayer) {
        var ticks = 0
        while (true) {
            if (!isSeeking) {
                currentPosMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                durationMs = exoPlayer.duration.coerceAtLeast(0L)
            }
            ticks++
            if (ticks % 10 == 0 && exoPlayer.duration > 0L) {
                onSaveProgress(video.key, exoPlayer.currentPosition, exoPlayer.duration)
            }
            delay(400L)
        }
    }

    LaunchedEffect(showControls, isPlaying, speedMenuOpen) {
        if (showControls && isPlaying && !speedMenuOpen) {
            delay(4000L)
            showControls = false
        }
    }

    val isDownloaded = download?.status == DownloadStatus.COMPLETED

    Column(modifier = Modifier.fillMaxSize().background(AppColors.Bg)) {
        Box(
            modifier = if (isFullscreen) {
                Modifier.fillMaxSize().background(Color.Black)
            } else {
                Modifier.fillMaxWidth().background(Color.Black).statusBarsPadding().aspectRatio(16f / 9f)
            }
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        useController = false
                        keepScreenOn = settings.keepScreenOn && isPlaying
                        player = exoPlayer
                        this.resizeMode = resizeMode
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { pv ->
                    pv.player = exoPlayer
                    pv.resizeMode = resizeMode
                    pv.keepScreenOn = settings.keepScreenOn && isPlaying
                },
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(settings.doubleTapSeek, durationMs) {
                        detectTapGestures(
                            onTap = { showControls = !showControls },
                            onDoubleTap = { offset ->
                                if (settings.doubleTapSeek) {
                                    if (settings.hapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    val isRight = offset.x > size.width / 2f
                                    if (isRight) {
                                        val target = exoPlayer.currentPosition + 10_000L
                                        exoPlayer.seekTo(if (durationMs > 0) target.coerceAtMost(durationMs) else target)
                                        seekFeedback = "+10s ⏩"
                                    } else {
                                        exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L))
                                        seekFeedback = "⏪ -10s"
                                    }
                                } else {
                                    showControls = !showControls
                                }
                            }
                        )
                    }
            )

            if (isBuffering && !playerError) {
                CircularProgressIndicator(
                    color = AppColors.PrimaryBright,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            if (playerError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xEE050507))
                        .padding(horizontal = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Stream couldn't play in native mode",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isRemoteStream && onOpenInWebPlayer != null) {
                                Button(
                                    onClick = { onOpenInWebPlayer(video) },
                                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.Language, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Open Web Player", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    playerError = false
                                    isBuffering = true
                                    exoPlayer.prepare()
                                    exoPlayer.play()
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Retry", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            seekFeedback?.let { label ->
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = showControls && !playerError,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f))) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp).align(Alignment.TopCenter),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = {
                            if (isFullscreen) isFullscreen = false else {
                                onSaveProgress(video.key, exoPlayer.currentPosition, exoPlayer.duration)
                                onBack()
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            if (isRemoteStream && onOpenInWebPlayer != null) {
                                IconButton(onClick = { onOpenInWebPlayer(video) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Language,
                                        contentDescription = "Switch to Web Player",
                                        tint = AppColors.GoldSoft,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            IconButton(onClick = { isMuted = !isMuted }) {
                                Icon(
                                    imageVector = if (isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = "Mute",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Box {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                        .clickable { speedMenuOpen = true }
                                        .padding(horizontal = 7.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Speed, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("${playbackSpeed}x", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                DropdownMenu(
                                    expanded = speedMenuOpen,
                                    onDismissRequest = { speedMenuOpen = false },
                                    containerColor = AppColors.Surface
                                ) {
                                    listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    "${spd}x",
                                                    color = if (spd == playbackSpeed) AppColors.PrimaryLight else AppColors.TextPrimary
                                                )
                                            },
                                            onClick = {
                                                playbackSpeed = spd
                                                exoPlayer.playbackParameters = PlaybackParameters(spd)
                                                onSaveSpeed(spd)
                                                speedMenuOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                            IconButton(onClick = {
                                resizeMode = when (resizeMode) {
                                    AspectRatioFrameLayout.RESIZE_MODE_FIT -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM -> AspectRatioFrameLayout.RESIZE_MODE_FILL
                                    else -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                                }
                            }) {
                                Icon(Icons.Rounded.AspectRatio, "Resize", tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        IconButton(
                            onClick = { exoPlayer.seekTo((exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)) },
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Rounded.Replay10, "-10s", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.65f))
                                .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                                .clickable { if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                val target = exoPlayer.currentPosition + 10_000L
                                exoPlayer.seekTo(if (durationMs > 0) target.coerceAtMost(durationMs) else target)
                            },
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.5f))
                        ) {
                            Icon(Icons.Rounded.Forward10, "+10s", tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter).padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Slider(
                                value = (if (isSeeking) seekPreviewMs else currentPosMs).toFloat(),
                                valueRange = 0f..durationMs.coerceAtLeast(1L).toFloat(),
                                onValueChange = { isSeeking = true; seekPreviewMs = it.toLong() },
                                onValueChangeFinished = { exoPlayer.seekTo(seekPreviewMs); currentPosMs = seekPreviewMs; isSeeking = false },
                                colors = SliderDefaults.colors(
                                    thumbColor = Color.White,
                                    activeTrackColor = AppColors.PrimaryBright,
                                    inactiveTrackColor = Color.White.copy(alpha = 0.3f)
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${formatDuration(if (isSeeking) seekPreviewMs else currentPosMs)} / ${formatDuration(durationMs)}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(onClick = { isFullscreen = !isFullscreen }, modifier = Modifier.size(32.dp)) {
                                Icon(
                                    imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                    contentDescription = "Fullscreen",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!isFullscreen) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(top = 14.dp, bottom = 24.dp)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${video.channelName} — ${video.displayTitle}",
                            color = AppColors.TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AppColors.Gold.copy(alpha = 0.2f))
                                .padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Star, null, tint = AppColors.GoldSoft, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(3.dp))
                            Text(video.extensionBadge, color = AppColors.GoldSoft, fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = buildString {
                            append(video.channelName)
                            append(" · ")
                            append(video.uploadYear)
                            if (settings.showFileSize) append(" · ${video.formattedSize}")
                            append(" · ")
                            append(if (isDownloaded) "Offline" else "HD Stream")
                        },
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(14.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PlayerPillButton(
                            icon = if (isLiked) Icons.Rounded.ThumbUp else Icons.Rounded.ThumbUpOffAlt,
                            label = "Like",
                            active = isLiked,
                            onClick = { onToggleLike(video) },
                            modifier = Modifier.weight(0.92f)
                        )
                        PlayerPillButton(
                            icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            label = "Save",
                            active = isFavorite,
                            onClick = { onToggleFavorite(video) },
                            modifier = Modifier.weight(0.92f)
                        )
                        PlayerPillButton(
                            icon = if (isDownloaded) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                            label = when {
                                isDownloaded -> "Saved"
                                download?.status == DownloadStatus.DOWNLOADING -> "${download.progressPercent}%"
                                else -> "Download"
                            },
                            active = isDownloaded,
                            activeColor = AppColors.Green,
                            onClick = { onDownload(video, false) },
                            modifier = Modifier.weight(1.24f)
                        )
                        PlayerPillButton(
                            icon = Icons.Rounded.Share,
                            label = "Share",
                            active = false,
                            onClick = { onShare(video) },
                            modifier = Modifier.weight(0.92f)
                        )
                    }

                    if (nextEpisode != null) {
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                onSaveProgress(video.key, exoPlayer.currentPosition, exoPlayer.duration)
                                onOpenRelated(nextEpisode)
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                            modifier = Modifier.fillMaxWidth().height(44.dp)
                        ) {
                            Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Next: ${nextEpisode.displayTitle}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                if (related.isNotEmpty()) {
                    Spacer(Modifier.height(22.dp))
                    SectionHeader(title = "More Episodes", actionText = null)
                    Spacer(Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(related, key = { it.key }) { item ->
                            VideoPosterCard(
                                video = item,
                                thumbLoader = thumbLoader,
                                showThumbnails = settings.showThumbnails,
                                showEpisodeBadges = settings.showEpisodeBadges,
                                showProgressBars = settings.showProgressBars,
                                showFileSize = settings.showFileSize,
                                onClick = {
                                    onSaveProgress(video.key, exoPlayer.currentPosition, exoPlayer.duration)
                                    onOpenRelated(item)
                                },
                                modifier = Modifier.width(122.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerPillButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = AppColors.PrimaryLight
) {
    Row(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) activeColor.copy(alpha = 0.16f) else AppColors.Surface)
            .border(1.dp, if (active) activeColor.copy(alpha = 0.6f) else AppColors.Border, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(icon, label, tint = if (active) activeColor else AppColors.TextPrimary, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            color = if (active) activeColor else AppColors.TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
        )
    }
}
