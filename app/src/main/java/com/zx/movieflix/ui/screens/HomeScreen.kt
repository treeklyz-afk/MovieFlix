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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    onToggleFavorite: (VideoItem) -> Unit,
    onClearHistory: () -> Unit,
    onUpdateClick: (UpdateInfo) -> Unit
) {
    val settings = state.settings
    var selectedTab by remember { mutableStateOf("All") }

    val regVideos = state.regularVideos
    val regFolders = state.regularFolders

    val tabs = remember(regFolders) {
        listOf("All") + regFolders.take(4).map { it.name }
    }

    val scopedVideos = remember(regVideos, selectedTab) {
        if (selectedTab == "All") regVideos
        else regVideos.filter { it.channelName.equals(selectedTab, true) || it.folder.equals(selectedTab, true) }
    }

    val heroVideos = remember(scopedVideos) { scopedVideos.sortedSerially().take(5) }

    val continueVideos = remember(regVideos, state.watchHistory) {
        val watched = state.watchHistory.values
            .filter { it.fraction in 0.01f..0.96f }
            .sortedByDescending { it.updatedAt }
            .mapNotNull { wp -> regVideos.firstOrNull { it.key == wp.key } }
        if (watched.isNotEmpty()) Pair(true, watched.take(10))
        else Pair(false, regVideos.sortedSerially().take(10))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
    ) {
        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = AppColors.Primary)
                        Spacer(Modifier.height(12.dp))
                        Text("Loading movies...", color = AppColors.TextSecondary, fontSize = 13.sp)
                    }
                }
            }
            state.error != null && state.videos.isEmpty() -> {
                Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.WifiOff, null, tint = AppColors.Primary, modifier = Modifier.size(46.dp))
                        Spacer(Modifier.height(10.dp))
                        Text("Connection issue", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(state.error, color = AppColors.TextSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = onRefresh,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White)
                        ) {
                            Text("Retry", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 104.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // 1. Full-Bleed Edge-to-Edge Hero Banner (matches RED MOVIES reference)
                    if (heroVideos.isNotEmpty()) {
                        item {
                            FullBleedHeroBanner(
                                videos = heroVideos,
                                favorites = state.favorites,
                                thumbLoader = thumbLoader,
                                showThumbnails = settings.showThumbnails,
                                showEpisodeBadges = settings.showEpisodeBadges,
                                onPlayNow = onPlayNow,
                                onOpenDetail = onOpenVideo,
                                onToggleFavorite = onToggleFavorite
                            )
                        }
                    }

                    // Update banner (if new release available)
                    state.updateInfo?.let { upd ->
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Brush.horizontalGradient(listOf(AppColors.Primary, Color(0xFFB91C1C))))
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
                                        Text("Tap to download latest APK", color = Color.White.copy(alpha = 0.85f), fontSize = 10.5.sp)
                                    }
                                }
                                Text("UPDATE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }

                    // 2. Minimal Category Tab Strip with active dot underneath
                    item {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(tabs) { tab ->
                                val active = selectedTab == tab
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clickable { selectedTab = tab }
                                        .padding(vertical = 4.dp)
                                ) {
                                    Text(
                                        text = tab,
                                        color = if (active) Color.White else AppColors.TextSecondary,
                                        fontSize = 15.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Spacer(Modifier.height(5.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(if (active) 4.dp else 0.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                }
                            }
                        }
                    }

                    // Cloudflare-published Sponsored Banner Ad (when enabled)
                    val bannerAd = state.activeBannerAds.firstOrNull()
                    if (bannerAd != null) {
                        item {
                            com.zx.movieflix.ui.components.SponsoredBannerAd(
                                ad = bannerAd,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // 3. Continue Watching / Featured Widescreen Row
                    val (hasHistory, rowVideos) = continueVideos
                    if (rowVideos.isNotEmpty()) {
                        item {
                            SectionHeader(
                                title = if (hasHistory) "Continue Watching" else "Top Episodes",
                                actionText = if (hasHistory) "Clear" else "See All >",
                                onAction = if (hasHistory) onClearHistory else onOpenChannels
                            )
                            Spacer(Modifier.height(12.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(rowVideos, key = { it.key }) { video ->
                                    val frac = state.watchHistory[video.key]?.fraction ?: 0f
                                    ContinueWatchingCard(
                                        video = video,
                                        progressFraction = if (hasHistory) frac else 0f,
                                        showThumbnails = settings.showThumbnails,
                                        showProgressBars = settings.showProgressBars,
                                        thumbLoader = thumbLoader,
                                        onClick = { onPlayNow(video) }
                                    )
                                }
                            }
                        }
                    }

                    // 4. Clean Channels Grid (Thumbnail style)
                    item {
                        SectionHeader(
                            title = "Channels",
                            actionText = if (regFolders.size > 4) "See All >" else null,
                            onAction = if (regFolders.size > 4) onOpenChannels else null
                        )
                        Spacer(Modifier.height(12.dp))
                        val visibleFolders = if (selectedTab == "All") regFolders
                        else regFolders.filter { it.name.equals(selectedTab, true) }
                        val cols = if (settings.compactGrid) 3 else 2

                        if (visibleFolders.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppColors.Surface)
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("No channels available yet.", color = AppColors.TextSecondary, fontSize = 13.sp)
                            }
                        } else {
                            Column(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(11.dp)
                            ) {
                                visibleFolders.chunked(cols).forEach { rowItems ->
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

        // Floating Transparent Header overlay (matches RED MOVIES + right avatar/search icons)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.72f), Color.Transparent)
                    )
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            MovieFlixLogo()
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenSearch,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Search, "Search", tint = Color.White, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onOpenFavorites,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Favorite, "Library", tint = AppColors.Primary, modifier = Modifier.size(17.dp))
                }
            }
        }
    }
}

@Composable
private fun FullBleedHeroBanner(
    videos: List<VideoItem>,
    favorites: Set<String>,
    thumbLoader: VideoThumbLoader,
    showThumbnails: Boolean,
    showEpisodeBadges: Boolean,
    onPlayNow: (VideoItem) -> Unit,
    onOpenDetail: (VideoItem) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { videos.size })

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(418.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val video = videos[page]
            val isSaved = favorites.contains(video.key)
            Box(modifier = Modifier.fillMaxSize()) {
                VideoThumbnailBox(
                    video = video,
                    thumbLoader = thumbLoader,
                    modifier = Modifier.fillMaxSize(),
                    showTitleOverlay = false,
                    showThumbnails = showThumbnails,
                    fallbackAssetPath = AssetImageLoader.HERO_BACKDROP
                )
                // Smooth bottom cinema vignette melting into #050507
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.42f),
                                0.35f to Color.Transparent,
                                0.68f to Color(0xCC050507),
                                1.0f to AppColors.Bg
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 26.dp)
                ) {
                    Text(
                        text = video.channelName.uppercase(),
                        color = AppColors.PrimaryLight,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.4.sp,
                        maxLines = 1
                    )
                    Text(
                        text = video.displayTitle,
                        color = Color.White,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 31.sp
                    )
                    Spacer(Modifier.height(10.dp))

                    // Glass metadata pill row matching reference screenshot
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroMetaPill(Icons.Rounded.CalendarMonth, video.uploadYear)
                        HeroMetaPill(Icons.Rounded.LiveTv, video.channelName.take(14))
                        if (showEpisodeBadges) {
                            HeroMetaPill(Icons.Rounded.Star, video.parsedEpisode?.let { "EP $it" } ?: "HD", AppColors.GoldSoft)
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Action Buttons Row: Solid White Play + Dark Details + Circular Check
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1.15f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color.White)
                                .clickable { onPlayNow(video) },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.PlayArrow, null, tint = Color.Black, modifier = Modifier.size(21.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Play", color = Color.Black, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xFF1A1A22).copy(alpha = 0.88f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(99.dp))
                                .clickable { onOpenDetail(video) },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Info, null, tint = Color.White, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Details", color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1A1A22).copy(alpha = 0.88f))
                                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                                .clickable { onToggleFavorite(video) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Rounded.Check else Icons.Rounded.Add,
                                contentDescription = "Save",
                                tint = if (isSaved) AppColors.Primary else Color.White,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sleek horizontal bar pager indicator centered at bottom of hero
        if (videos.size > 1) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(videos.size) { idx ->
                    val active = pagerState.currentPage == idx
                    Box(
                        modifier = Modifier
                            .height(3.dp)
                            .width(if (active) 24.dp else 14.dp)
                            .clip(RoundedCornerShape(99.dp))
                            .background(if (active) Color.White else Color.White.copy(alpha = 0.32f))
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMetaPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    iconTint: Color = AppColors.TextSecondary
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.56f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, null, tint = iconTint, modifier = Modifier.size(12.dp))
        Text(text, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun ContinueWatchingCard(
    video: VideoItem,
    progressFraction: Float,
    showThumbnails: Boolean,
    showProgressBars: Boolean,
    thumbLoader: VideoThumbLoader,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(214.dp)
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(AppColors.Surface)
                .border(1.dp, AppColors.Border, RoundedCornerShape(12.dp))
        ) {
            VideoThumbnailBox(
                video = video,
                thumbLoader = thumbLoader,
                modifier = Modifier.fillMaxSize(),
                showTitleOverlay = false,
                showThumbnails = showThumbnails
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = 7.dp, vertical = 2.dp)
            ) {
                Text(
                    text = video.parsedEpisode?.let { "EP $it" } ?: video.channelName.take(10),
                    color = Color.White,
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
            if (showProgressBars && progressFraction > 0.02f) {
                LinearProgressIndicator(
                    progress = { progressFraction.coerceIn(0f, 1f) },
                    color = AppColors.Primary,
                    trackColor = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = "${video.channelName} · ${video.displayTitle}",
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
