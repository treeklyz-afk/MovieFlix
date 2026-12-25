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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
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
import com.zx.movieflix.data.ChannelFolder
import com.zx.movieflix.data.VideoThumbLoader
import com.zx.movieflix.ui.AppUiState
import com.zx.movieflix.ui.components.ChannelGridCard
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun ChannelsScreen(
    state: AppUiState,
    thumbLoader: VideoThumbLoader,
    onBack: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenChannel: (ChannelFolder) -> Unit
) {
    var selectedFilter by remember { mutableStateOf("All") }

    val filteredFolders = remember(state.folders, state.videos, selectedFilter) {
        val base = state.regularFolders
        if (selectedFilter == "All") base
        else base.filter { it.name.equals(selectedFilter, true) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
    ) {
        // Header (Matches Categories screen!)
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
            Text(
                text = "Channels",
                color = AppColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(onClick = onOpenSearch) {
                Icon(Icons.Rounded.Search, "Search", tint = AppColors.TextPrimary)
            }
        }

        // Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 14.dp)
        ) {
            val chips = listOf("All") + state.regularFolders.map { it.name }
            items(chips) { chip ->
                val active = selectedFilter == chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (active) AppColors.Primary else AppColors.Surface)
                        .border(1.dp, if (active) AppColors.PrimaryBright else AppColors.Border, RoundedCornerShape(99.dp))
                        .clickable { selectedFilter = chip }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = chip,
                        color = if (active) Color.White else AppColors.TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        if (filteredFolders.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    "No channels available right now.",
                    color = AppColors.TextSecondary,
                    fontSize = 13.5.sp,
                    modifier = Modifier.padding(24.dp)
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(if (state.settings.compactGrid) 3 else 2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(filteredFolders, key = { it.path }) { folder ->
                    val vids = state.regularVideos.filter {
                        it.folder.equals(folder.path, true) || it.folder.startsWith("${folder.path}/", true)
                    }
                    ChannelGridCard(
                        channel = folder,
                        videoCount = vids.size,
                        sampleVideo = vids.firstOrNull(),
                        thumbLoader = thumbLoader,
                        compact = state.settings.compactGrid,
                        showThumbnails = state.settings.showThumbnails,
                        showEpisodeBadges = state.settings.showEpisodeBadges,
                        onClick = { onOpenChannel(folder) }
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
