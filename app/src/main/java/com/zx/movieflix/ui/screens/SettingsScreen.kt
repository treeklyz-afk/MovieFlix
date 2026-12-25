package com.zx.movieflix.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zx.movieflix.BuildConfig
import com.zx.movieflix.data.AppSettings
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun SettingsScreen(
    settings: AppSettings,
    adultTermsAccepted: Boolean,
    isCheckingUpdate: Boolean,
    onUpdateSetting: ((AppSettings) -> AppSettings) -> Unit,
    onCheckUpdates: () -> Unit,
    onLockAdult: () -> Unit,
    onOpenAbout: () -> Unit,
    onClearCache: () -> Unit,
    onResetDefaults: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    val toggle: (Boolean, (AppSettings) -> AppSettings) -> Unit = { _, transform ->
        if (settings.hapticFeedback) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        onUpdateSetting(transform)
    }

    val enabledCount = listOf(
        settings.keepScreenOn, settings.autoPlayNext, settings.resumePlayback,
        settings.autoFullscreen, settings.doubleTapSeek, settings.startMuted,
        settings.loopVideo, settings.rememberSpeed, settings.enableVideoCache,
        settings.wifiOnlyDownloads, settings.autoDownloadNext, settings.showThumbnails,
        settings.showEpisodeBadges, settings.showProgressBars, settings.showFileSize,
        settings.hapticFeedback, settings.compactGrid, settings.updateNotifications
    ).count { it }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Settings",
                    color = AppColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "$enabledCount of 18 features active",
                    color = AppColors.TextSecondary,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(AppColors.Primary.copy(alpha = 0.2f))
                    .border(1.dp, AppColors.Primary.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "v${BuildConfig.VERSION_NAME}",
                    color = AppColors.PrimaryLight,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Section 1: Playback Controls (8 toggles)
        SettingsGroup(title = "Playback Controls") {
            SettingToggleRow(
                icon = Icons.Rounded.WbSunny,
                title = "Keep Screen Awake",
                subtitle = "Prevent phone from sleeping while video plays",
                checked = settings.keepScreenOn,
                onCheckedChange = { v -> toggle(v) { it.copy(keepScreenOn = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.SkipNext,
                title = "Auto-Play Next Episode",
                subtitle = "Start the next serial episode automatically",
                checked = settings.autoPlayNext,
                onCheckedChange = { v -> toggle(v) { it.copy(autoPlayNext = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.History,
                title = "Resume Playback",
                subtitle = "Continue from where you left off",
                checked = settings.resumePlayback,
                onCheckedChange = { v -> toggle(v) { it.copy(resumePlayback = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.Fullscreen,
                title = "Auto Fullscreen",
                subtitle = "Open episodes directly in landscape fullscreen",
                checked = settings.autoFullscreen,
                onCheckedChange = { v -> toggle(v) { it.copy(autoFullscreen = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.TouchApp,
                title = "Double-Tap Seek (±10s)",
                subtitle = "Double-tap left or right side to skip 10 seconds",
                checked = settings.doubleTapSeek,
                onCheckedChange = { v -> toggle(v) { it.copy(doubleTapSeek = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.VolumeOff,
                title = "Start Muted",
                subtitle = "Begin episode playback with audio muted",
                checked = settings.startMuted,
                onCheckedChange = { v -> toggle(v) { it.copy(startMuted = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.Loop,
                title = "Loop Video",
                subtitle = "Repeat the current episode continuously",
                checked = settings.loopVideo,
                onCheckedChange = { v -> toggle(v) { it.copy(loopVideo = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.Speed,
                title = "Remember Playback Speed",
                subtitle = "Keep your chosen speed (${settings.savedPlaybackSpeed}x) across videos",
                checked = settings.rememberSpeed,
                onCheckedChange = { v -> toggle(v) { it.copy(rememberSpeed = v) } }
            )
        }

        // Section 2: Downloads & Performance (3 toggles + folder info)
        SettingsGroup(title = "Downloads & Performance") {
            SettingToggleRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "Fast Video Cache",
                subtitle = "Buffer smoothly for instant seeking & replay",
                checked = settings.enableVideoCache,
                onCheckedChange = { v -> toggle(v) { it.copy(enableVideoCache = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.Wifi,
                title = "Wi-Fi Only Downloads",
                subtitle = "Save mobile data by downloading only on Wi-Fi",
                checked = settings.wifiOnlyDownloads,
                onCheckedChange = { v -> toggle(v) { it.copy(wifiOnlyDownloads = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.Download,
                title = "Auto-Download Next Episode",
                subtitle = "Pre-save next episode into Downloads/zx while watching",
                checked = settings.autoDownloadNext,
                onCheckedChange = { v -> toggle(v) { it.copy(autoDownloadNext = v) } }
            )
            SettingDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconBox(Icons.Rounded.Folder, AppColors.Green)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Download Folder", color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    Text("Internal Storage / Download / zx", color = AppColors.Green, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        // Section 3: Display & Interface (6 toggles)
        SettingsGroup(title = "Display & Interface") {
            SettingToggleRow(
                icon = Icons.Rounded.Image,
                title = "Show Video Thumbnails",
                subtitle = "Display preview images on banners and episode cards",
                checked = settings.showThumbnails,
                onCheckedChange = { v -> toggle(v) { it.copy(showThumbnails = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.ClosedCaption,
                title = "Show Episode Badges",
                subtitle = "Display EP 1, EP 2 tags on thumbnails",
                checked = settings.showEpisodeBadges,
                onCheckedChange = { v -> toggle(v) { it.copy(showEpisodeBadges = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.Visibility,
                title = "Show Watch Progress Bars",
                subtitle = "Highlight how much of each episode is watched",
                checked = settings.showProgressBars,
                onCheckedChange = { v -> toggle(v) { it.copy(showProgressBars = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.Storage,
                title = "Show File Size",
                subtitle = "Display video size labels in episode lists",
                checked = settings.showFileSize,
                onCheckedChange = { v -> toggle(v) { it.copy(showFileSize = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.Vibration,
                title = "Haptic Feedback",
                subtitle = "Subtle vibration feedback on taps & toggles",
                checked = settings.hapticFeedback,
                onCheckedChange = { v -> toggle(v) { it.copy(hapticFeedback = v) } }
            )
            SettingDivider()
            SettingToggleRow(
                icon = Icons.Rounded.GridView,
                title = "Compact Channel Grid",
                subtitle = "Show 3 channel cards per row instead of 2",
                checked = settings.compactGrid,
                onCheckedChange = { v -> toggle(v) { it.copy(compactGrid = v) } }
            )
        }

        // Section 4: Updates & Notifications (1 toggle + manual check)
        SettingsGroup(title = "Updates & Notifications") {
            SettingToggleRow(
                icon = Icons.Rounded.NotificationsActive,
                title = "Update Notifications",
                subtitle = "Notify automatically when a new app version arrives",
                checked = settings.updateNotifications,
                onCheckedChange = { v -> toggle(v) { it.copy(updateNotifications = v) } }
            )
            SettingDivider()
            SettingActionRow(
                icon = Icons.Rounded.SystemUpdate,
                title = "Check for Updates",
                subtitle = "Current version: v${BuildConfig.VERSION_NAME}",
                actionLabel = if (isCheckingUpdate) "..." else "CHECK",
                isLoading = isCheckingUpdate,
                onClick = onCheckUpdates
            )
        }

        // Section 5: Maintenance
        SettingsGroup(title = "Maintenance") {
            SettingActionRow(
                icon = Icons.Rounded.CleaningServices,
                title = "Clear App Cache",
                subtitle = "Free temporary video buffer & thumbnail cache",
                actionLabel = "CLEAR",
                onClick = onClearCache
            )
            SettingDivider()
            SettingActionRow(
                icon = Icons.Rounded.RestartAlt,
                title = "Reset Defaults",
                subtitle = "Restore all 18 settings to recommended values",
                actionLabel = "RESET",
                tint = AppColors.GoldSoft,
                onClick = onResetDefaults
            )
            if (adultTermsAccepted) {
                SettingDivider()
                SettingActionRow(
                    icon = Icons.Rounded.Lock,
                    title = "Lock 18+ Section",
                    subtitle = "Require Terms & Conditions agreement again",
                    actionLabel = "LOCK",
                    tint = Color(0xFFFCA5A5),
                    onClick = onLockAdult
                )
            }
            SettingDivider()
            SettingActionRow(
                icon = Icons.Rounded.Info,
                title = "About & Copyright Claim",
                subtitle = "App info, disclaimer, and content claim details",
                actionLabel = "OPEN",
                onClick = onOpenAbout
            )
        }

        Spacer(Modifier.height(96.dp))
    }
}

@Composable
private fun SettingsGroup(
    title: String,
    content: @Composable () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title.uppercase(),
            color = AppColors.PrimaryLight,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.7.sp,
            modifier = Modifier.padding(start = 4.dp)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AppColors.Surface)
                .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
        ) {
            content()
        }
    }
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(
        color = AppColors.Border.copy(alpha = 0.65f),
        modifier = Modifier.padding(horizontal = 14.dp)
    )
}

@Composable
private fun IconBox(icon: ImageVector, tint: Color = AppColors.PrimaryLight) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBox(icon)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = AppColors.TextSecondary, fontSize = 11.sp, lineHeight = 15.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppColors.PrimaryBright,
                uncheckedThumbColor = AppColors.TextSecondary,
                uncheckedTrackColor = AppColors.BgElevated,
                uncheckedBorderColor = AppColors.Border
            )
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    actionLabel: String,
    tint: Color = AppColors.PrimaryLight,
    isLoading: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconBox(icon, tint)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = AppColors.TextSecondary, fontSize = 11.sp)
        }
        if (isLoading) {
            CircularProgressIndicator(color = tint, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
        } else {
            Text(actionLabel, color = tint, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}
