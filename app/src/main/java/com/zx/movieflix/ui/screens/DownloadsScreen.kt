package com.zx.movieflix.ui.screens

import android.os.Environment
import android.os.StatFs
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RocketLaunch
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zx.movieflix.data.DownloadRecord
import com.zx.movieflix.data.DownloadStatus
import com.zx.movieflix.data.HealthResponse
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.data.formatBytes
import com.zx.movieflix.ui.components.VideoThumbnailBox
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun DownloadsScreen(
    downloads: Map<String, DownloadRecord>,
    health: HealthResponse?,
    thumbLoader: VideoThumbLoader,
    onBack: () -> Unit,
    onPlayOffline: (DownloadRecord) -> Unit,
    onPause: (String) -> Unit,
    onResume: (DownloadRecord) -> Unit,
    onDelete: (String) -> Unit,
    onClearAll: () -> Unit,
    onOpenSettings: () -> Unit
) {
    var filter by remember { mutableStateOf("All") }

    val items = remember(downloads, filter) {
        downloads.values
            .sortedByDescending { it.updatedAt }
            .filter {
                when (filter) {
                    "Completed" -> it.status == DownloadStatus.COMPLETED
                    "Active" -> it.status != DownloadStatus.COMPLETED
                    else -> true
                }
            }
    }

    val storageStats = remember(downloads) {
        runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.totalBytes
            val free = stat.availableBytes
            Triple(total - free, total, downloads.values.sumOf { it.downloadedBytes })
        }.getOrDefault(Triple(0L, 1L, 0L))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
    ) {
        // Header (Matches Reference Screen 6)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = AppColors.TextPrimary)
            }
            Text("Downloads", color = AppColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = onClearAll, enabled = downloads.isNotEmpty()) {
                Icon(
                    Icons.Rounded.Delete,
                    "Clear All",
                    tint = if (downloads.isNotEmpty()) AppColors.TextPrimary else AppColors.TextMuted
                )
            }
        }

        // Filter Chips
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Active", "Completed").forEach { tab ->
                val active = filter == tab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (active) AppColors.Primary else AppColors.Surface)
                        .border(1.dp, if (active) AppColors.PrimaryBright else AppColors.Border, RoundedCornerShape(99.dp))
                        .clickable { filter = tab }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = tab,
                        color = if (active) Color.White else AppColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (items.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Abhi koi downloaded video nahi hai. Kisi video par Download tap karein!",
                            color = AppColors.TextSecondary,
                            fontSize = 13.5.sp
                        )
                    }
                }
            } else {
                items(items, key = { it.key }) { rec ->
                    val fakeItem = VideoItem(
                        key = rec.key,
                        name = rec.title,
                        title = rec.title,
                        folder = rec.channel,
                        size = rec.totalBytes,
                        streamUrl = rec.streamUrl
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.Surface)
                            .border(1.dp, AppColors.Border, RoundedCornerShape(14.dp))
                            .clickable {
                                if (rec.status == DownloadStatus.COMPLETED) onPlayOffline(rec)
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VideoThumbnailBox(
                            video = fakeItem,
                            thumbLoader = thumbLoader,
                            localPath = if (rec.status == DownloadStatus.COMPLETED) rec.localPath else null,
                            showTitleOverlay = false,
                            modifier = Modifier
                                .width(84.dp)
                                .height(58.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = rec.title,
                                color = AppColors.TextPrimary,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${rec.channel} · ${formatBytes(rec.totalBytes)}",
                                color = AppColors.TextSecondary,
                                fontSize = 11.5.sp
                            )
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                LinearProgressIndicator(
                                    progress = { if (rec.status == DownloadStatus.COMPLETED) 1f else rec.progress },
                                    color = if (rec.status == DownloadStatus.COMPLETED) AppColors.Green else AppColors.PrimaryBright,
                                    trackColor = AppColors.SurfaceSoft,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = when (rec.status) {
                                        DownloadStatus.COMPLETED -> "Completed"
                                        DownloadStatus.PAUSED -> "Paused"
                                        DownloadStatus.FAILED -> "Retry"
                                        DownloadStatus.DOWNLOADING -> "${rec.progressPercent}%"
                                    },
                                    color = if (rec.status == DownloadStatus.COMPLETED) AppColors.Green else AppColors.TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        when (rec.status) {
                            DownloadStatus.DOWNLOADING -> {
                                IconButton(
                                    onClick = { onPause(rec.key) },
                                    modifier = Modifier.size(34.dp).clip(CircleShape).background(AppColors.SurfaceSoft)
                                ) {
                                    Icon(Icons.Rounded.Pause, "Pause", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                            DownloadStatus.PAUSED, DownloadStatus.FAILED -> {
                                IconButton(
                                    onClick = { onResume(rec) },
                                    modifier = Modifier.size(34.dp).clip(CircleShape).background(AppColors.Primary.copy(alpha = 0.25f))
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, "Resume", tint = AppColors.PrimaryLight, modifier = Modifier.size(18.dp))
                                }
                            }
                            DownloadStatus.COMPLETED -> {
                                Row {
                                    Box(
                                        modifier = Modifier.size(32.dp).clip(CircleShape).background(AppColors.Green.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.Check, "Done", tint = AppColors.Green, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDelete(rec.key) }, modifier = Modifier.size(32.dp)) {
                                        Icon(Icons.Rounded.Delete, "Delete", tint = AppColors.TextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Storage Used Card + Backend Status Footer (Matches Reference Screen 6)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val (used, total, appUsed) = storageStats
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Storage Used (App: ${formatBytes(appUsed)})", color = AppColors.TextPrimary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                Text("${formatBytes(used)} / ${formatBytes(total)}", color = AppColors.TextSecondary, fontSize = 12.sp)
            }
            LinearProgressIndicator(
                progress = { if (total > 0) (used.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f },
                color = AppColors.PrimaryBright,
                trackColor = AppColors.SurfaceSoft,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.horizontalGradient(listOf(AppColors.Surface, Color(0xFF28174B))))
                    .border(1.dp, AppColors.Primary.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .clickable(onClick = onOpenSettings)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.RocketLaunch, null, tint = AppColors.PrimaryLight, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Cloudflare + B2 Connected", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = health?.bucket?.let { "Bucket: $it · Range 206 Active" } ?: "Tap to configure API URL",
                            color = AppColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(AppColors.Gold)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.CloudDone, null, tint = Color.Black, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("API", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}
