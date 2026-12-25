package com.zx.movieflix.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zx.movieflix.data.ChannelFolder
import com.zx.movieflix.data.HealthResponse
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun MovieFlixLogo(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.linearGradient(listOf(AppColors.PrimaryBright, AppColors.Primary))
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "MovieFlix",
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(9.dp))
        Text(
            text = "Movie",
            color = AppColors.TextPrimary,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp
        )
        Text(
            text = "Flix",
            color = AppColors.PrimaryLight,
            fontSize = 20.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.5).sp
        )
    }
}

@Composable
fun VideoThumbnailBox(
    video: VideoItem,
    thumbLoader: VideoThumbLoader,
    modifier: Modifier = Modifier,
    localPath: String? = null,
    showTitleOverlay: Boolean = true,
    showPlayIcon: Boolean = false
) {
    var bitmap by remember(video.key, localPath) { mutableStateOf<Bitmap?>(null) }
    var isLoadingThumb by remember(video.key, localPath) { mutableStateOf(true) }

    LaunchedEffect(video.key, localPath) {
        isLoadingThumb = true
        bitmap = thumbLoader.load(video.key, video.streamUrl, localPath)
        isLoadingThumb = false
    }

    val grad = remember(video.key) { AppColors.gradientFor(video.channelName + video.key) }

    Box(
        modifier = modifier
            .background(Brush.verticalGradient(grad))
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = video.displayTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.22f), Color.Black.copy(alpha = 0.85f))
                        )
                    )
            )
        } else {
            if (isLoadingThumb) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White.copy(alpha = 0.06f))
                )
            }
            // Stylized cinema poster watermark while loading or fallback
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White.copy(alpha = if (isLoadingThumb) 0.24f else 0.16f),
                modifier = Modifier
                    .size(46.dp)
                    .align(Alignment.Center)
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.65f))
                        )
                    )
            )
        }

        if (showPlayIcon) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        if (showTitleOverlay) {
            Text(
                text = video.displayTitle.uppercase(),
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 13.sp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 6.dp, vertical = 7.dp)
            )
        }
    }
}

@Composable
fun VideoPosterCard(
    video: VideoItem,
    thumbLoader: VideoThumbLoader,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progressFraction: Float = 0f,
    isDownloaded: Boolean = false
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.Surface)
            .border(1.dp, AppColors.Border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.72f)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
        ) {
            VideoThumbnailBox(
                video = video,
                thumbLoader = thumbLoader,
                modifier = Modifier.fillMaxSize(),
                showTitleOverlay = true
            )
            // Top-left channel badge
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = video.extensionBadge,
                    color = AppColors.PrimaryLight,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            if (isDownloaded) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(AppColors.Green),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Download,
                        contentDescription = "Offline",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
            if (progressFraction > 0.02f) {
                LinearProgressIndicator(
                    progress = { progressFraction.coerceIn(0f, 1f) },
                    color = AppColors.PrimaryBright,
                    trackColor = Color.White.copy(alpha = 0.25f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(3.dp)
                )
            }
        }
        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)) {
            Text(
                text = video.displayTitle,
                color = AppColors.TextPrimary,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${video.channelName} · ${video.formattedSize}",
                color = AppColors.TextSecondary,
                fontSize = 9.5.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ChannelGridCard(
    channel: ChannelFolder,
    videoCount: Int,
    sampleVideo: VideoItem?,
    thumbLoader: VideoThumbLoader,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val grad = remember(channel.path) { AppColors.gradientFor(channel.path) }
    Box(
        modifier = modifier
            .height(118.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(grad))
            .border(1.dp, AppColors.Border.copy(alpha = 0.9f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        if (sampleVideo != null) {
            VideoThumbnailBox(
                video = sampleVideo,
                thumbLoader = thumbLoader,
                modifier = Modifier.fillMaxSize(),
                showTitleOverlay = false
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.45f))
            )
        }
        Icon(
            imageVector = Icons.Rounded.Folder,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.16f),
            modifier = Modifier
                .size(64.dp)
                .align(Alignment.TopEnd)
                .padding(top = 6.dp, end = 6.dp)
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(AppColors.Primary.copy(alpha = 0.85f))
                .padding(horizontal = 7.dp, vertical = 2.dp)
        ) {
            Text(
                text = "$videoCount ${if (videoCount == 1) "video" else "videos"}",
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
        ) {
            Text(
                text = channel.name,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Channel Folder",
                color = Color.White.copy(alpha = 0.72f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
fun MetaBadge(
    text: String,
    modifier: Modifier = Modifier,
    bg: Color = AppColors.SurfaceSoft,
    fg: Color = AppColors.TextPrimary
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .border(1.dp, AppColors.Border, RoundedCornerShape(6.dp))
            .padding(horizontal = 7.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = "See All >",
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            color = AppColors.TextPrimary,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                color = AppColors.PrimaryLight,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            )
        }
    }
}

enum class BottomTab(val route: String, val label: String, val icon: ImageVector) {
    HOME("home", "Home", Icons.Rounded.Home),
    CHANNELS("channels", "Channels", Icons.Rounded.VideoLibrary),
    FAVORITES("favorites", "Favorites", Icons.Rounded.Favorite),
    DOWNLOADS("downloads", "Downloads", Icons.Rounded.Download),
    SEARCH("search", "Search", Icons.Rounded.Search),
}

@Composable
fun MovieFlixBottomBar(
    currentRoute: String?,
    onSelect: (BottomTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.NavBg)
            .border(width = 0.5.dp, color = AppColors.Border.copy(alpha = 0.65f))
            .navigationBarsPadding()
            .height(62.dp)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomTab.entries.forEach { tab ->
            val active = currentRoute == tab.route
            val tint = if (active) AppColors.PrimaryLight else AppColors.TextSecondary
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 2.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) AppColors.Primary.copy(alpha = 0.18f) else Color.Transparent)
                    .clickable { onSelect(tab) }
                    .padding(vertical = 6.dp, horizontal = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        color = tint,
                        fontSize = 10.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun BackendSettingsDialog(
    currentUrl: String,
    health: HealthResponse?,
    onDismiss: () -> Unit,
    onSaveUrl: (String) -> Unit,
    onClearThumbs: () -> Unit
) {
    var urlInput by remember(currentUrl) { mutableStateOf(currentUrl) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.BgElevated,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CloudDone, null, tint = AppColors.Green, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("Cloudflare Backend", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val statusText = when {
                    health?.connected == true -> "Connected · Bucket: ${health.bucket ?: "zx-movies"} (${health.region ?: ""})"
                    health != null -> "Error: ${health.error ?: "Not connected"}"
                    else -> "Checking connection..."
                }
                Text(
                    text = statusText,
                    color = if (health?.connected == true) AppColors.Green else AppColors.GoldSoft,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    label = { Text("Worker API URL") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AppColors.PrimaryBright,
                        unfocusedBorderColor = AppColors.Border,
                        focusedTextColor = AppColors.TextPrimary,
                        unfocusedTextColor = AppColors.TextPrimary,
                        focusedLabelColor = AppColors.PrimaryLight,
                        unfocusedLabelColor = AppColors.TextSecondary,
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                TextButton(onClick = onClearThumbs) {
                    Text("Clear Thumbnail Cache", color = AppColors.PrimaryLight)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSaveUrl(urlInput); onDismiss() },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
            ) {
                Text("Save & Refresh", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = AppColors.TextSecondary)
            }
        }
    )
}
