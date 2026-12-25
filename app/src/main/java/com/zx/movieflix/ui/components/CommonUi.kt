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
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zx.movieflix.data.AssetImageLoader
import com.zx.movieflix.data.ChannelFolder
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun MovieFlixLogo(modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = "RED ",
            color = AppColors.Primary,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = "MOVIES",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.2.sp,
            maxLines = 1,
            softWrap = false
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
    showPlayIcon: Boolean = false,
    showThumbnails: Boolean = true,
    fallbackAssetPath: String? = null
) {
    val context = LocalContext.current
    var bitmap by remember(video.key, localPath, showThumbnails) { mutableStateOf<Bitmap?>(null) }
    val assetFallback = remember(fallbackAssetPath, video.channelName) {
        val p = fallbackAssetPath ?: AssetImageLoader.channelFallbackPath(video.channelName)
        AssetImageLoader.loadBitmap(context, p)
    }

    LaunchedEffect(video.key, localPath, showThumbnails, video.thumbnailUrl) {
        if (showThumbnails) {
            bitmap = thumbLoader.load(
                key = video.key,
                sourceUrl = video.streamUrl,
                localPath = localPath,
                thumbnailUrl = video.thumbnailUrl
            )
        } else {
            bitmap = null
        }
    }

    val grad = remember(video.key) { AppColors.gradientFor(video.channelName + video.key) }

    Box(
        modifier = modifier.background(Brush.verticalGradient(grad))
    ) {
        val displayBmp = bitmap ?: assetFallback
        if (displayBmp != null) {
            Image(
                bitmap = displayBmp.asImageBitmap(),
                contentDescription = video.displayTitle,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.84f))
                        )
                    )
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.22f),
                modifier = Modifier.size(44.dp).align(Alignment.Center)
            )
        }

        if (showPlayIcon) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.58f))
                    .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Play",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        if (showTitleOverlay) {
            Text(
                text = video.displayTitle.uppercase(),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                lineHeight = 12.5.sp,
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
    isDownloaded: Boolean = false,
    showThumbnails: Boolean = true,
    showEpisodeBadges: Boolean = true,
    showProgressBars: Boolean = true,
    showFileSize: Boolean = true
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
                .aspectRatio(0.74f)
                .clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
        ) {
            VideoThumbnailBox(
                video = video,
                thumbLoader = thumbLoader,
                modifier = Modifier.fillMaxSize(),
                showTitleOverlay = true,
                showThumbnails = showThumbnails
            )
            if (showEpisodeBadges) {
                val badgeText = video.parsedEpisode?.let { "EP $it" } ?: video.extensionBadge
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.72f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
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
        Column(modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)) {
            Text(
                text = video.displayTitle,
                color = AppColors.TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = if (showFileSize) "${video.channelName} · ${video.formattedSize}" else video.channelName,
                color = AppColors.TextSecondary,
                fontSize = 9.sp,
                maxLines = 1,
                softWrap = false,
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
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    showThumbnails: Boolean = true,
    showEpisodeBadges: Boolean = true
) {
    val context = LocalContext.current
    val assetFallback = remember(channel.path) {
        AssetImageLoader.loadBitmap(context, AssetImageLoader.channelFallbackPath(channel.path))
    }
    val grad = remember(channel.path) { AppColors.gradientFor(channel.path) }

    Box(
        modifier = modifier
            .height(if (compact) 114.dp else 142.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(grad))
            .border(1.dp, AppColors.Border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        if (sampleVideo != null) {
            VideoThumbnailBox(
                video = sampleVideo,
                thumbLoader = thumbLoader,
                modifier = Modifier.fillMaxSize(),
                showTitleOverlay = false,
                showThumbnails = showThumbnails,
                fallbackAssetPath = AssetImageLoader.channelFallbackPath(channel.path)
            )
        } else if (assetFallback != null) {
            Image(
                bitmap = assetFallback.asImageBitmap(),
                contentDescription = channel.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.14f), Color.Black.copy(alpha = 0.85f))
                    )
                )
        )
        Icon(
            imageVector = Icons.Rounded.Folder,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.14f),
            modifier = Modifier
                .size(if (compact) 36.dp else 48.dp)
                .align(Alignment.TopEnd)
                .padding(top = 6.dp, end = 6.dp)
        )
        if (showEpisodeBadges) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(if (compact) 7.dp else 9.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Black.copy(alpha = 0.68f))
                    .padding(horizontal = if (compact) 6.dp else 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (compact) "$videoCount EP" else "$videoCount ${if (videoCount == 1) "Episode" else "Episodes"}",
                    color = Color.White,
                    fontSize = if (compact) 8.5.sp else 9.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(if (compact) 8.dp else 11.dp)
        ) {
            Text(
                text = channel.name,
                color = Color.White,
                fontSize = if (compact) 12.sp else 15.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!compact) {
                Text(
                    text = "Watch Episodes ▶",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
fun MetaBadge(
    text: String,
    modifier: Modifier = Modifier,
    bg: Color = Color.Black.copy(alpha = 0.55f),
    fg: Color = Color.White
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            color = fg,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false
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
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Signature RED vertical accent bar matching reference screenshot
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(17.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(AppColors.Primary)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = title,
                color = AppColors.TextPrimary,
                fontSize = 16.5.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                color = AppColors.TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                softWrap = false,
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
    ADULT("adult", "18+", Icons.Rounded.LocalFireDepartment),
    DOWNLOADS("downloads", "Saved", Icons.Rounded.Download),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings),
}

@Composable
fun MovieFlixBottomBar(
    currentRoute: String?,
    onSelect: (BottomTab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f), Color.Black)
                )
            )
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        // Floating Rounded Pill Dock with solid WHITE active capsule (matching reference)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .shadow(16.dp, RoundedCornerShape(99.dp))
                .clip(RoundedCornerShape(99.dp))
                .background(AppColors.NavBg.copy(alpha = 0.96f))
                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(99.dp))
                .padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomTab.entries.forEach { tab ->
                val active = currentRoute == tab.route
                val fg = if (active) Color(0xFF0A0A0D) else AppColors.TextSecondary
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (active) Color.White else Color.Transparent)
                        .clickable { onSelect(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = fg,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = tab.label,
                            color = fg,
                            fontSize = 9.sp,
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
}
