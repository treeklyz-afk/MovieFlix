package com.zx.movieflix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zx.movieflix.data.ChannelFolder
import com.zx.movieflix.data.DownloadRecord
import com.zx.movieflix.data.DownloadStatus
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.ui.AppUiState
import com.zx.movieflix.ui.components.MetaBadge
import com.zx.movieflix.ui.components.MovieFlixLogo
import com.zx.movieflix.ui.components.SectionHeader
import com.zx.movieflix.ui.components.VideoPosterCard
import com.zx.movieflix.ui.components.VideoThumbnailBox
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun HomeScreen(
    state: AppUiState,
    downloads: Map<String, DownloadRecord>,
    thumbLoader: VideoThumbLoader,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenChannels: () -> Unit,
    onOpenChannel: (ChannelFolder) -> Unit,
    onOpenVideo: (VideoItem) -> Unit,
    onPlayNow: (VideoItem) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
    ) {
        // Top Header Bar (matches MovieFlix reference)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MovieFlixLogo()

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val connected = state.health?.connected == true
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (connected) AppColors.Gold.copy(alpha = 0.16f) else AppColors.Surface)
                        .border(
                            1.dp,
                            if (connected) AppColors.Gold.copy(alpha = 0.7f) else AppColors.Border,
                            RoundedCornerShape(99.dp)
                        )
                        .clickable(onClick = onOpenSettings)
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (connected) Icons.Rounded.CloudDone else Icons.Rounded.CloudOff,
                        contentDescription = "Backend Status",
                        tint = if (connected) AppColors.GoldSoft else AppColors.TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (connected) "LIVE" else "CLOUD",
                        color = if (connected) AppColors.GoldSoft else AppColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AppColors.Surface)
                ) {
                    if (state.isRefreshing) {
                        CircularProgressIndicator(
                            color = AppColors.PrimaryLight,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh",
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AppColors.PrimaryBright)
                        Spacer(Modifier.height(12.dp))
                        Text("Loading from Cloudflare...", color = AppColors.TextSecondary, fontSize = 13.sp)
                    }
                }
            }
            state.error != null && state.videos.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.CloudOff, null, tint = AppColors.Danger, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Could not load backend", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(state.error, color = AppColors.TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = onRefresh, colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)) {
                                Text("Retry", color = Color.White)
                            }
                            Button(onClick = onOpenSettings, colors = ButtonDefaults.buttonColors(containerColor = AppColors.Surface)) {
                                Text("API URL", color = AppColors.TextPrimary)
                            }
                        }
                    }
                }
            }
            else -> {
                val heroVideos = state.videos.take(5)
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Featured Hero Banner Carousel
                    if (heroVideos.isNotEmpty()) {
                        item {
                            HeroCarousel(
                                videos = heroVideos,
                                thumbLoader = thumbLoader,
                                onOpenDetail = onOpenVideo,
                                onPlayNow = onPlayNow
                            )
                        }
                    } else {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(AppColors.Surface)
                                    .border(1.dp, AppColors.Border, RoundedCornerShape(18.dp))
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Abhi koi video uploaded nahi hai. Dashboard se video upload karke Refresh dabayein!",
                                    color = AppColors.TextSecondary,
                                    fontSize = 13.5.sp
                                )
                            }
                        }
                    }

                    // Channels (Folders) Horizontal Section
                    if (state.folders.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "🔥 Channels",
                                actionText = "See All >",
                                onAction = onOpenChannels
                            )
                            Spacer(Modifier.height(10.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(state.folders, key = { it.path }) { folder ->
                                    val count = state.videos.count {
                                        it.folder.equals(folder.path, true) || it.folder.startsWith("${folder.path}/", true)
                                    }
                                    val grad = AppColors.gradientFor(folder.path)
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Brush.linearGradient(grad))
                                            .border(1.dp, AppColors.Border, RoundedCornerShape(14.dp))
                                            .clickable { onOpenChannel(folder) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color.Black.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Folder, null, tint = AppColors.PrimaryLight, modifier = Modifier.size(20.dp))
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(folder.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text("$count ${if (count == 1) "video" else "videos"}", color = Color.White.copy(alpha = 0.72f), fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Latest Videos 3-column grid (like MovieFlix reference!)
                    if (state.videos.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = "🎬 Latest Videos",
                                actionText = "See All >",
                                onAction = onOpenChannels
                            )
                            Spacer(Modifier.height(10.dp))
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                state.videos.take(9).chunked(3).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowItems.forEach { video ->
                                            val prog = state.watchHistory[video.key]?.fraction ?: 0f
                                            val isDl = downloads[video.key]?.status == DownloadStatus.COMPLETED
                                            VideoPosterCard(
                                                video = video,
                                                thumbLoader = thumbLoader,
                                                onClick = { onOpenVideo(video) },
                                                progressFraction = prog,
                                                isDownloaded = isDl,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(3 - rowItems.size) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Dynamic rows per Channel Folder
                    state.folders.forEach { folder ->
                        val vids = state.videos.filter {
                            it.folder.equals(folder.path, true) || it.folder.startsWith("${folder.path}/", true)
                        }
                        if (vids.isNotEmpty()) {
                            item(key = "row_${folder.path}") {
                                SectionHeader(
                                    title = "📺 ${folder.name}",
                                    actionText = "See All >",
                                    onAction = { onOpenChannel(folder) }
                                )
                                Spacer(Modifier.height(10.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 16.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(vids, key = { it.key }) { video ->
                                        val prog = state.watchHistory[video.key]?.fraction ?: 0f
                                        val isDl = downloads[video.key]?.status == DownloadStatus.COMPLETED
                                        VideoPosterCard(
                                            video = video,
                                            thumbLoader = thumbLoader,
                                            onClick = { onOpenVideo(video) },
                                            progressFraction = prog,
                                            isDownloaded = isDl,
                                            modifier = Modifier.width(126.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCarousel(
    videos: List<VideoItem>,
    thumbLoader: VideoThumbLoader,
    onOpenDetail: (VideoItem) -> Unit,
    onPlayNow: (VideoItem) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { videos.size })

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 16.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val video = videos[page]
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(194.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, AppColors.Border, RoundedCornerShape(18.dp))
                    .clickable { onOpenDetail(video) }
            ) {
                VideoThumbnailBox(
                    video = video,
                    thumbLoader = thumbLoader,
                    modifier = Modifier.fillMaxSize(),
                    showTitleOverlay = false
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = 0.85f), Color.Black.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                )

                // Badges top-left
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetaBadge(
                        text = video.channelName,
                        bg = AppColors.Primary.copy(alpha = 0.88f),
                        fg = Color.White
                    )
                    MetaBadge(
                        text = video.extensionBadge,
                        bg = Color.Black.copy(alpha = 0.65f),
                        fg = AppColors.GoldSoft
                    )
                }

                // Bottom info + WATCH NOW button
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                        Text(
                            text = video.displayTitle,
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            lineHeight = 22.sp
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = "${video.formattedSize} · ${video.extensionBadge} · HD",
                            color = AppColors.TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                Brush.horizontalGradient(listOf(AppColors.Primary, AppColors.PrimaryBright))
                            )
                            .clickable { onPlayNow(video) }
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "WATCH NOW",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(Modifier.width(2.dp))
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(15.dp))
                    }
                }
            }
        }

        if (videos.size > 1) {
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(videos.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(6.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (active) AppColors.PrimaryBright else AppColors.TextMuted.copy(alpha = 0.5f))
                    )
                }
            }
        }
    }
}
