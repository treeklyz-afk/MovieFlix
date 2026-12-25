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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WifiOff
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
import com.zx.movieflix.data.AssetImageLoader
import com.zx.movieflix.data.ChannelFolder
import com.zx.movieflix.data.UpdateInfo
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.data.sortedSerially
import com.zx.movieflix.ui.AppUiState
import com.zx.movieflix.ui.components.ChannelGridCard
import com.zx.movieflix.ui.components.MetaBadge
import com.zx.movieflix.ui.components.MovieFlixLogo
import com.zx.movieflix.ui.components.SectionHeader
import com.zx.movieflix.ui.components.VideoThumbnailBox
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun HomeScreen(
    state: AppUiState,
    thumbLoader: VideoThumbLoader,
    onRefresh: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenFavorites: () -> Unit,
    onOpenChannels: () -> Unit,
    onOpenChannel: (ChannelFolder) -> Unit,
    onOpenVideo: (VideoItem) -> Unit,
    onPlayNow: (VideoItem) -> Unit,
    onUpdateClick: (UpdateInfo) -> Unit
) {
    val settings = state.settings
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MovieFlixLogo()

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onOpenFavorites,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AppColors.Surface)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Library",
                        tint = AppColors.PrimaryLight,
                        modifier = Modifier.size(18.dp)
                    )
                }

                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(AppColors.Surface)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = AppColors.TextPrimary,
                        modifier = Modifier.size(19.dp)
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
                            modifier = Modifier.size(17.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh",
                            tint = AppColors.TextPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
        }

        // In-app update banner when a newer release exists
        state.updateInfo?.let { upd ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(AppColors.Primary, AppColors.AccentPink)))
                    .clickable { onUpdateClick(upd) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Rounded.SystemUpdate, null, tint = Color.White, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Update Available · v${upd.version}", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        Text("Tap to download latest APK", color = Color.White.copy(alpha = 0.88f), fontSize = 10.5.sp)
                    }
                }
                Text("UPDATE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(6.dp))
        }

        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AppColors.PrimaryBright)
                        Spacer(Modifier.height(12.dp))
                        Text("Loading videos...", color = AppColors.TextSecondary, fontSize = 13.sp)
                    }
                }
            }
            state.error != null && state.videos.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.WifiOff, null, tint = AppColors.PrimaryLight, modifier = Modifier.size(46.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Connection issue", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(state.error, color = AppColors.TextSecondary, fontSize = 13.sp)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                        ) {
                            Text("Retry", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            else -> {
                val regVideos = state.regularVideos
                val regFolders = state.regularFolders
                val heroVideos = regVideos.sortedSerially().take(5)
                val cols = if (settings.compactGrid) 3 else 2

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    if (heroVideos.isNotEmpty()) {
                        item {
                            HeroCarousel(
                                videos = heroVideos,
                                thumbLoader = thumbLoader,
                                showThumbnails = settings.showThumbnails,
                                showEpisodeBadges = settings.showEpisodeBadges,
                                showFileSize = settings.showFileSize,
                                onOpenDetail = onOpenVideo,
                                onPlayNow = onPlayNow
                            )
                        }
                    }

                    item {
                        SectionHeader(
                            title = "📺 Channels",
                            actionText = if (regFolders.size > 4) "See All >" else null,
                            onAction = if (regFolders.size > 4) onOpenChannels else null
                        )
                        Spacer(Modifier.height(12.dp))
                        if (regFolders.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(AppColors.Surface)
                                    .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
                                    .padding(28.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "No channels available yet.",
                                    color = AppColors.TextSecondary,
                                    fontSize = 13.5.sp
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                regFolders.chunked(cols).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        rowItems.forEach { folder ->
                                            val vids = regVideos.filter {
                                                it.folder.equals(folder.path, true) ||
                                                    it.folder.startsWith("${folder.path}/", true)
                                            }.sortedSerially()
                                            ChannelGridCard(
                                                channel = folder,
                                                videoCount = vids.size,
                                                sampleVideo = vids.firstOrNull(),
                                                thumbLoader = thumbLoader,
                                                compact = settings.compactGrid,
                                                showThumbnails = settings.showThumbnails,
                                                showEpisodeBadges = settings.showEpisodeBadges,
                                                onClick = { onOpenChannel(folder) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        repeat(cols - rowItems.size) {
                                            Spacer(Modifier.weight(1f))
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
}

@Composable
private fun HeroCarousel(
    videos: List<VideoItem>,
    thumbLoader: VideoThumbLoader,
    showThumbnails: Boolean,
    showEpisodeBadges: Boolean,
    showFileSize: Boolean,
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
                    .height(216.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, AppColors.Border, RoundedCornerShape(18.dp))
                    .clickable { onOpenDetail(video) }
            ) {
                VideoThumbnailBox(
                    video = video,
                    thumbLoader = thumbLoader,
                    modifier = Modifier.fillMaxSize(),
                    showTitleOverlay = false,
                    showThumbnails = showThumbnails,
                    fallbackAssetPath = AssetImageLoader.HERO_BACKDROP
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = 0.82f), Color.Black.copy(alpha = 0.25f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MetaBadge(
                        text = video.channelName,
                        bg = AppColors.Primary.copy(alpha = 0.9f),
                        fg = Color.White
                    )
                    if (showEpisodeBadges) {
                        video.parsedEpisode?.let { ep ->
                            MetaBadge(
                                text = "EP $ep",
                                bg = Color.Black.copy(alpha = 0.72f),
                                fg = AppColors.GoldSoft
                            )
                        }
                    }
                }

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
                            text = video.channelName,
                            color = AppColors.PrimaryLight,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = video.displayTitle,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (showFileSize) "${video.formattedSize} · HD" else "HD Stream",
                            color = AppColors.TextSecondary,
                            fontSize = 10.5.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(
                                Brush.horizontalGradient(listOf(AppColors.Primary, AppColors.PrimaryBright))
                            )
                            .clickable { onPlayNow(video) }
                            .padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "WATCH NOW",
                            color = Color.White,
                            fontSize = 10.5.sp,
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
