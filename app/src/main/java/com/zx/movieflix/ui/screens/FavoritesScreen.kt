package com.zx.movieflix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zx.movieflix.data.DownloadRecord
import com.zx.movieflix.data.DownloadStatus
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.ui.AppUiState
import com.zx.movieflix.ui.components.VideoPosterCard
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun FavoritesScreen(
    state: AppUiState,
    downloads: Map<String, DownloadRecord>,
    thumbLoader: VideoThumbLoader,
    onBack: () -> Unit,
    onOpenVideo: (VideoItem) -> Unit
) {
    var tab by remember { mutableStateOf("Saved") }

    val list = remember(state.videos, state.favorites, state.watchHistory, tab) {
        if (tab == "Saved") {
            state.videos.filter { state.favorites.contains(it.key) }
        } else {
            state.watchHistory.values
                .sortedByDescending { it.updatedAt }
                .mapNotNull { wp -> state.videos.firstOrNull { it.key == wp.key } }
        }
    }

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
            Text("My Library", color = AppColors.TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Saved", "History").forEach { item ->
                val active = tab == item
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (active) AppColors.Primary else AppColors.Surface)
                        .border(1.dp, if (active) AppColors.PrimaryBright else AppColors.Border, RoundedCornerShape(99.dp))
                        .clickable { tab = item }
                        .padding(horizontal = 18.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = item,
                        color = if (active) Color.White else AppColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        if (list.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = if (tab == "Saved") "Abhi koi video Favorite nahi kiya hai." else "Abhi koi video watch history nahi hai.",
                    color = AppColors.TextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(list, key = { it.key }) { video ->
                    VideoPosterCard(
                        video = video,
                        thumbLoader = thumbLoader,
                        onClick = { onOpenVideo(video) },
                        progressFraction = state.watchHistory[video.key]?.fraction ?: 0f,
                        isDownloaded = downloads[video.key]?.status == DownloadStatus.COMPLETED
                    )
                }
            }
        }
    }
}
