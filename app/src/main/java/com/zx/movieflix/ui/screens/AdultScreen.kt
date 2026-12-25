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
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zx.movieflix.data.DownloadRecord
import com.zx.movieflix.data.DownloadStatus
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.ui.AppUiState
import com.zx.movieflix.ui.components.VideoThumbnailBox
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun AdultScreen(
    state: AppUiState,
    downloads: Map<String, DownloadRecord>,
    thumbLoader: VideoThumbLoader,
    onAcceptTerms: () -> Unit,
    onLockAdult: () -> Unit,
    onExitToHome: () -> Unit,
    onRefresh: () -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onOpenDetail: (VideoItem) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit
) {
    if (!state.adultTermsAccepted) {
        AdultTermsGate(
            onAccept = onAcceptTerms,
            onExit = onExitToHome
        )
    } else {
        AdultYouTubeFeed(
            state = state,
            downloads = downloads,
            thumbLoader = thumbLoader,
            onLockAdult = onLockAdult,
            onRefresh = onRefresh,
            onPlayVideo = onPlayVideo,
            onOpenDetail = onOpenDetail,
            onToggleFavorite = onToggleFavorite,
            onDownload = onDownload
        )
    }
}

@Composable
private fun AdultTermsGate(
    onAccept: () -> Unit,
    onExit: () -> Unit
) {
    var agreed by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1F0914), AppColors.Bg, AppColors.Bg)
                )
            )
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(Modifier.height(16.dp))
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFEC4899))))
                .border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "18+",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(Modifier.height(18.dp))
        Text(
            text = "Mature Content Warning",
            color = AppColors.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = "Please read and accept the Terms & Conditions before continuing to the 18+ video feed.",
            color = AppColors.TextSecondary,
            fontSize = 13.sp,
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )

        Spacer(Modifier.height(20.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(AppColors.Surface)
                .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Shield, null, tint = Color(0xFFFCA5A5), modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    "Terms & Conditions",
                    color = AppColors.TextPrimary,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            TermPoint("1.", "You confirm that you are 18 years of age or older (or legal age in your region).")
            TermPoint("2.", "This section is kept strictly separate from regular channels and shows mature-tagged videos and episodes.")
            TermPoint("3.", "You are viewing this content voluntarily and agree to comply with applicable local laws.")
            TermPoint("4.", "If this device is shared with minors, tap the Lock button anytime to re-enable this screen.")
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AppColors.SurfaceSoft)
                .clickable { agreed = !agreed }
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = agreed,
                onCheckedChange = { agreed = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = Color(0xFFEF4444),
                    uncheckedColor = AppColors.TextSecondary,
                    checkmarkColor = Color.White
                )
            )
            Text(
                text = "I confirm I am 18+ years old and agree to all Terms & Conditions.",
                color = AppColors.TextPrimary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 17.sp
            )
        }

        Spacer(Modifier.height(18.dp))
        Button(
            onClick = onAccept,
            enabled = agreed,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFDC2626),
                disabledContainerColor = AppColors.SurfaceSoft
            ),
            modifier = Modifier.fillMaxWidth().height(50.dp)
        ) {
            Text(
                "I Agree & Enter 18+ Feed",
                color = if (agreed) Color.White else AppColors.TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Spacer(Modifier.height(10.dp))
        OutlinedButton(
            onClick = onExit,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(46.dp)
        ) {
            Text("Exit to Home", color = AppColors.TextSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun TermPoint(num: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text(num, color = Color(0xFFFCA5A5), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.width(20.dp))
        Text(text, color = AppColors.TextSecondary, fontSize = 12.5.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun AdultYouTubeFeed(
    state: AppUiState,
    downloads: Map<String, DownloadRecord>,
    thumbLoader: VideoThumbLoader,
    onLockAdult: () -> Unit,
    onRefresh: () -> Unit,
    onPlayVideo: (VideoItem) -> Unit,
    onOpenDetail: (VideoItem) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit
) {
    var selectedChannel by remember { mutableStateOf("All") }
    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val adultVideos = remember(state.videos) { state.adultVideos }
    val channelNames = remember(adultVideos) {
        listOf("All") + adultVideos.map { it.channelName }.distinct().sorted()
    }
    val filtered = remember(adultVideos, selectedChannel, query) {
        adultVideos.filter { v ->
            val matchCh = selectedChannel == "All" || v.channelName.equals(selectedChannel, true)
            val q = query.trim().lowercase()
            val matchQ = q.isEmpty() || v.displayTitle.lowercase().contains(q) || v.channelName.lowercase().contains(q)
            matchCh && matchQ
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
    ) {
        // YouTube-style top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFDC2626), Color(0xFFEC4899))))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text("18+", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(
                    "Mature Feed",
                    color = AppColors.TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { searchOpen = !searchOpen; if (!searchOpen) query = "" },
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(AppColors.Surface)
                ) {
                    Icon(
                        imageVector = if (searchOpen) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = AppColors.TextPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(AppColors.Surface)
                ) {
                    Icon(Icons.Rounded.Refresh, "Refresh", tint = AppColors.TextPrimary, modifier = Modifier.size(18.dp))
                }
                IconButton(
                    onClick = onLockAdult,
                    modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFEF4444).copy(alpha = 0.2f))
                ) {
                    Icon(Icons.Rounded.Lock, "Lock 18+", tint = Color(0xFFFCA5A5), modifier = Modifier.size(17.dp))
                }
            }
        }

        if (searchOpen) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(AppColors.Surface)
                    .border(1.dp, AppColors.Border, RoundedCornerShape(99.dp))
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Search, null, tint = AppColors.TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Box(Modifier.weight(1f)) {
                    if (query.isEmpty()) Text("Search 18+ videos...", color = AppColors.TextSecondary, fontSize = 13.5.sp)
                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        singleLine = true,
                        textStyle = TextStyle(color = AppColors.TextPrimary, fontSize = 13.5.sp),
                        cursorBrush = SolidColor(Color(0xFFEC4899)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // YouTube-style Channel Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(channelNames) { name ->
                val active = selectedChannel == name
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) Color(0xFFDC2626) else AppColors.Surface)
                        .border(1.dp, if (active) Color(0xFFF87171) else AppColors.Border, RoundedCornerShape(10.dp))
                        .clickable { selectedChannel = name }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = name,
                        color = if (active) Color.White else AppColors.TextSecondary,
                        fontSize = 12.5.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(28.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.LocalFireDepartment, null, tint = Color(0xFFEF4444).copy(alpha = 0.6f), modifier = Modifier.size(48.dp))
                    Spacer(Modifier.height(10.dp))
                    Text("No 18+ videos available yet", color = AppColors.TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Pull down or tap refresh after new mature episodes are added.",
                        color = AppColors.TextSecondary,
                        fontSize = 12.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            // Full-width YouTube-style vertical video feed
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                items(filtered, key = { it.key }) { video ->
                    val dl = downloads[video.key]
                    val isDone = dl?.status == DownloadStatus.COMPLETED
                    val isFav = state.favorites.contains(video.key)
                    val progress = state.watchHistory[video.key]?.fraction ?: 0f

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onPlayVideo(video) }
                    ) {
                        // Full-width 16:9 widescreen thumbnail
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f)
                                .background(Color.Black)
                        ) {
                            VideoThumbnailBox(
                                video = video,
                                thumbLoader = thumbLoader,
                                localPath = if (isDone) (dl?.contentUri ?: dl?.localPath) else null,
                                showTitleOverlay = false,
                                showPlayIcon = true,
                                showThumbnails = state.settings.showThumbnails,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(10.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFDC2626).copy(alpha = 0.92f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text("18+", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            if (state.settings.showEpisodeBadges) {
                                val badge = video.parsedEpisode?.let { "EP $it" } ?: video.extensionBadge
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(10.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color.Black.copy(alpha = 0.78f))
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(badge, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (state.settings.showProgressBars && progress > 0.02f) {
                                LinearProgressIndicator(
                                    progress = { progress.coerceIn(0f, 1f) },
                                    color = Color(0xFFEF4444),
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(3.dp)
                                )
                            }
                        }

                        // YouTube-style metadata bar below video
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            // Channel Avatar Circle
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(AppColors.gradientFor(video.channelName)))
                                    .clickable { onOpenDetail(video) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = video.channelName.firstOrNull()?.uppercase() ?: "A",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            Spacer(Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = video.displayTitle,
                                    color = AppColors.TextPrimary,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    lineHeight = 20.sp
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = buildString {
                                        append(video.channelName)
                                        if (state.settings.showFileSize) append(" · ${video.formattedSize}")
                                        append(" · ${video.uploadYear} · HD")
                                    },
                                    color = AppColors.TextSecondary,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(onClick = { onToggleFavorite(video) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = "Save",
                                    tint = if (isFav) AppColors.PrimaryLight else AppColors.TextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            IconButton(onClick = { onDownload(video) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                                    contentDescription = "Download",
                                    tint = if (isDone) AppColors.Green else AppColors.TextSecondary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
