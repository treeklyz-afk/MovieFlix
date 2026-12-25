package com.zx.movieflix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.ContentCopy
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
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
    onCopyToast: () -> Unit,
    onOpenRelated: (VideoItem) -> Unit
) {
    val clipboard = LocalClipboardManager.current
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
        // Large Hero Backdrop (matches Pushpa 2 detail screen!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
        ) {
            VideoThumbnailBox(
                video = video,
                thumbLoader = thumbLoader,
                localPath = if (isCompleted) download?.localPath else null,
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
            // Top bar buttons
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
                        contentDescription = "Bookmark",
                        tint = if (isFavorite) AppColors.PrimaryLight else Color.White
                    )
                }
            }
        }

        // Content Body
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = video.displayTitle,
                color = AppColors.TextPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 29.sp
            )
            Spacer(Modifier.height(10.dp))

            // Rating / Year / Badges Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Star, null, tint = AppColors.GoldSoft, modifier = Modifier.size(16.dp))
                Text(
                    text = "HD Stream · ${video.uploadYear} · ${video.formattedSize}",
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

            // Channel & Codec Chips
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MetaBadge(text = "Channel: ${video.channelName}", bg = AppColors.Primary.copy(alpha = 0.2f), fg = AppColors.PrimaryLight)
                MetaBadge(text = "Range 206 Seek", bg = AppColors.Surface, fg = AppColors.TextSecondary)
                MetaBadge(text = "Cloudflare + B2", bg = AppColors.Surface, fg = AppColors.TextSecondary)
            }

            Spacer(Modifier.height(14.dp))

            // Description / Info with Read More
            val summaryText = if (expanded) {
                "Streaming directly from your private Backblaze B2 bucket via Cloudflare Workers edge proxy.\n\n" +
                    "• File: ${video.name}\n" +
                    "• Channel Path: ${video.folder.ifBlank { "Root" }}\n" +
                    "• Format: ${video.contentType}\n" +
                    "• Size: ${video.formattedSize}\n" +
                    "• Uploaded: ${video.uploaded ?: "N/A"}"
            } else {
                "High-speed streaming directly from your Cloudflare + Backblaze B2 video hub inside the ${video.channelName} channel."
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

            // Primary Watch Now + Download Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { onWatchNow(video) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
                    Spacer(Modifier.width(6.dp))
                    val label = when {
                        watchProgress != null && watchProgress.fraction in 0.03f..0.95f ->
                            "Resume ${formatDuration(watchProgress.positionMs)}"
                        isCompleted -> "Play Offline"
                        else -> "Watch Now"
                    }
                    Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                }

                OutlinedButton(
                    onClick = { onDownload(video) },
                    enabled = !isDownloading,
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isCompleted) AppColors.Green else AppColors.Border
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(
                        imageVector = if (isCompleted) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                        contentDescription = null,
                        tint = if (isCompleted) AppColors.Green else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = when {
                            isCompleted -> "Downloaded"
                            isDownloading -> "${download?.progressPercent ?: 0}%"
                            else -> "Download"
                        },
                        color = if (isCompleted) AppColors.Green else Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            // Secondary action icons row (Share, Favorite, Copy URL)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                DetailIconAction(
                    icon = Icons.Rounded.Share,
                    label = "Share",
                    onClick = { onShare(video) }
                )
                DetailIconAction(
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    label = if (isFavorite) "Saved" else "Favorite",
                    tint = if (isFavorite) AppColors.PrimaryLight else AppColors.TextPrimary,
                    onClick = { onToggleFavorite(video) }
                )
                DetailIconAction(
                    icon = Icons.Rounded.ContentCopy,
                    label = "Copy URL",
                    onClick = {
                        clipboard.setText(AnnotatedString(video.streamUrl))
                        onCopyToast()
                    }
                )
            }
        }

        if (related.isNotEmpty()) {
            Spacer(Modifier.height(22.dp))
            SectionHeader(title = "More Like This", actionText = null)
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
                        modifier = Modifier.width(126.dp)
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
            .padding(horizontal = 18.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, color = AppColors.TextSecondary, fontSize = 11.5.sp)
    }
}
