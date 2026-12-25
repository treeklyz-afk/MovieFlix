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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.zx.movieflix.data.WatchProgress
import com.zx.movieflix.ui.components.VideoThumbnailBox
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun ChannelDetailScreen(
    channel: ChannelFolder,
    videos: List<VideoItem>,
    watchHistory: Map<String, WatchProgress>,
    downloads: Map<String, DownloadRecord>,
    settings: com.zx.movieflix.data.AppSettings,
    thumbLoader: VideoThumbLoader,
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    onOpenVideo: (VideoItem) -> Unit,
    onPlayNow: (VideoItem) -> Unit,
    onDownload: (VideoItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = AppColors.TextPrimary)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel.name,
                    color = AppColors.TextPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${videos.size} ${if (videos.size == 1) "Episode" else "Episodes"} · Serial Order",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            IconButton(onClick = onRefresh) {
                Icon(Icons.Rounded.Refresh, "Refresh", tint = AppColors.TextPrimary)
            }
        }

        if (videos.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "No episodes available in this channel yet.",
                    color = AppColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(videos, key = { _, v -> v.key }) { index, video ->
                    val epNum = video.parsedEpisode ?: (index + 1)
                    val dl = downloads[video.key]
                    val isDone = dl?.status == DownloadStatus.COMPLETED
                    val progress = watchHistory[video.key]?.fraction ?: 0f

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.Surface)
                            .border(1.dp, AppColors.Border, RoundedCornerShape(14.dp))
                            .clickable { onOpenVideo(video) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(116.dp)
                                .height(68.dp)
                                .clip(RoundedCornerShape(10.dp))
                        ) {
                            VideoThumbnailBox(
                                video = video,
                                thumbLoader = thumbLoader,
                                localPath = if (isDone) (dl?.contentUri ?: dl?.localPath) else null,
                                showTitleOverlay = false,
                                showPlayIcon = true,
                                showThumbnails = settings.showThumbnails,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (settings.showEpisodeBadges) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(5.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(AppColors.Primary.copy(alpha = 0.9f))
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text("EP $epNum", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            if (settings.showProgressBars && progress > 0.02f) {
                                LinearProgressIndicator(
                                    progress = { progress.coerceIn(0f, 1f) },
                                    color = AppColors.PrimaryBright,
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(3.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Episode $epNum",
                                color = AppColors.TextPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (settings.showFileSize) "${video.channelName} · ${video.formattedSize} · HD" else "${video.channelName} · HD",
                                color = AppColors.TextSecondary,
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (isDone) {
                                Spacer(Modifier.height(3.dp))
                                Text("Saved in Downloads/zx", color = AppColors.Green, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }

                        IconButton(
                            onClick = { onDownload(video) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.Download,
                                contentDescription = "Download",
                                tint = if (isDone) AppColors.Green else AppColors.TextSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }

                        Spacer(Modifier.width(2.dp))

                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(AppColors.Primary)
                                .clickable { onPlayNow(video) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.PlayArrow, "Play", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}
