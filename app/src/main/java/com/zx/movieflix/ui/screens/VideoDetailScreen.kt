package com.zx.movieflix.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zx.movieflix.data.DownloadRecord
import com.zx.movieflix.data.DownloadStatus
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.data.WatchProgress
import com.zx.movieflix.data.formatDuration
import com.zx.movieflix.ui.components.MetaBadge
import com.zx.movieflix.ui.components.SectionHeader
import com.zx.movieflix.ui.components.VideoPosterCard
import com.zx.movieflix.ui.components.VideoThumbnailBox
import com.zx.movieflix.ui.theme.AppColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoDetailScreen(
    video: VideoItem,
    isFavorite: Boolean,
    download: DownloadRecord?,
    watchProgress: WatchProgress?,
    related: List<VideoItem>,
    thumbLoader: VideoThumbLoader,
    onBack: () -> Unit,
    onWatchNow: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit,
    onToggleFavorite: (VideoItem) -> Unit,
    onShare: (VideoItem) -> Unit,
    onOpenRelated: (VideoItem) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val isCompleted = download?.status == DownloadStatus.COMPLETED
    val isDownloading = download?.status == DownloadStatus.DOWNLOADING

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        ) {
            VideoThumbnailBox(
                video = video,
                thumbLoader = thumbLoader,
                localPath = if (isCompleted) (download?.contentUri ?: download?.localPath) else null,
                showTitleOverlay = false,
                showPlayIcon = true,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onWatchNow(video) }
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Transparent,
                                AppColors.Bg.copy(alpha = 0.85f),
                                AppColors.Bg
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White)
                }
                IconButton(
                    onClick = { onToggleFavorite(video) },
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Save",
                        tint = if (isFavorite) AppColors.PrimaryLight else Color.White
                    )
                }
            }
        }

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "${video.channelName} — ${video.displayTitle}",
                color = AppColors.TextPrimary,
                fontSize = 23.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 28.sp
            )
            Spacer(Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Star, null, tint = AppColors.GoldSoft, modifier = Modifier.size(16.dp))
                Text(
                    text = "HD · ${video.uploadYear} · ${video.formattedSize}",
                    color = AppColors.TextSecondary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Medium
                )
                MetaBadge(text = video.extensionBadge, bg = AppColors.SurfaceSoft, fg = AppColors.TextPrimary)
                if (isCompleted) {
                    MetaBadge(text = "OFFLINE", bg = AppColors.Green.copy(alpha = 0.2f), fg = AppColors.Green)
                }
            }

            Spacer(Modifier.height(12.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetaBadge(text = video.channelName, bg = AppColors.Primary.copy(alpha = 0.2f), fg = AppColors.PrimaryLight)
                video.parsedEpisode?.let { ep ->
                    MetaBadge(text = "Episode $ep", bg = AppColors.Surface, fg = AppColors.TextPrimary)
                }
                MetaBadge(text = "Fast HD Stream", bg = AppColors.Surface, fg = AppColors.TextSecondary)
                if (video.isAdult) {
                    MetaBadge(text = "18+", bg = Color(0xFFDC2626).copy(alpha = 0.25f), fg = Color(0xFFFCA5A5))
                }
            }

            Spacer(Modifier.height(14.dp))

            val baseDesc = video.description.trim().ifBlank {
                "Watch ${video.displayTitle} from ${video.channelName} in smooth HD quality with instant seeking and offline download support."
            }
            val summaryText = if (expanded) {
                "$baseDesc\n\n" +
                    "• Channel: ${video.channelName}\n" +
                    "• Title: ${video.displayTitle}\n" +
                    "• Format: HD (${video.extensionBadge})\n" +
                    "• Size: ${video.formattedSize}"
            } else {
                baseDesc
            }
            Text(
                text = summaryText,
                color = AppColors.TextSecondary,
                fontSize = 13.5.sp,
                lineHeight = 20.sp
            )
            Row(
                modifier = Modifier
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (expanded) "Show Less" else "Read More",
                    color = AppColors.PrimaryLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = if (expanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                    contentDescription = null,
                    tint = AppColors.PrimaryLight,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onWatchNow(video) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
                    Spacer(Modifier.width(5.dp))
                    val label = when {
                        watchProgress != null && watchProgress.fraction in 0.03f..0.95f ->
                            "Resume ${formatDuration(watchProgress.positionMs)}"
                        isCompleted -> "Play Offline"
                        else -> "Watch Now"
                    }
                    Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, maxLines = 1, softWrap = false)
                }

                OutlinedButton(
                    onClick = { onDownload(video) },
                    enabled = !isDownloading,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (isCompleted) AppColors.Green else AppColors.Border),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                        contentDescription = null,
                        tint = if (isCompleted) AppColors.Green else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = when {
                            isCompleted -> "Downloaded"
                            isDownloading -> "${download?.progressPercent ?: 0}%"
                            else -> "Download"
                        },
                        color = if (isCompleted) AppColors.Green else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DetailIconAction(Icons.Rounded.Share, "Share") { onShare(video) }
                DetailIconAction(
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    label = if (isFavorite) "Saved" else "Save",
                    tint = if (isFavorite) AppColors.PrimaryLight else AppColors.TextPrimary
                ) { onToggleFavorite(video) }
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
                        onClick = { onOpenRelated(item) },
                        modifier = Modifier.width(124.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun DetailIconAction(
    icon: ImageVector,
    label: String,
    tint: Color = AppColors.TextPrimary,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = AppColors.TextSecondary, fontSize = 11.5.sp)
    }
}
