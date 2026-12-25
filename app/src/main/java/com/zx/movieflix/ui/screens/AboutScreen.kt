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
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zx.movieflix.BuildConfig
import com.zx.movieflix.ui.theme.AppColors

@Composable
fun AboutScreen(
    onClearCache: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showClaimDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Bg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "About",
            color = AppColors.TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold
        )

        // Brand Card with bundled cinema image pack backdrop
        val context = androidx.compose.ui.platform.LocalContext.current
        val heroBmp = remember { com.zx.movieflix.data.AssetImageLoader.loadBitmap(context, com.zx.movieflix.data.AssetImageLoader.HERO_BACKDROP) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF28174B), AppColors.Surface)))
                .border(1.dp, AppColors.Primary.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
        ) {
            if (heroBmp != null) {
                androidx.compose.foundation.Image(
                    bitmap = heroBmp.asImageBitmap(),
                    contentDescription = null,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color.Black.copy(alpha = 0.86f), Color.Black.copy(alpha = 0.55f))
                            )
                        )
                )
            }
            Row(
                modifier = Modifier.fillMaxSize().padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val logoBmp = remember { com.zx.movieflix.data.AssetImageLoader.loadBitmap(context, com.zx.movieflix.data.AssetImageLoader.APP_LOGO) }
                if (logoBmp != null) {
                    androidx.compose.foundation.Image(
                        bitmap = logoBmp.asImageBitmap(),
                        contentDescription = "RED MOVIES",
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                        modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(AppColors.PrimaryBright, AppColors.Primary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("RED ", color = AppColors.Primary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                        Text("MOVIES", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("Version ${BuildConfig.VERSION_NAME}", color = AppColors.PrimaryLight, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(2.dp))
                    Text("Fast HD Video & Smart Web Player", color = AppColors.TextSecondary, fontSize = 11.sp)
                }
            }
        }

        // Content Disclaimer / Claim / Copyright Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AppColors.Surface)
                .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Gavel, null, tint = AppColors.GoldSoft, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Disclaimer & Copyright Claim", color = AppColors.TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "MovieFlix is an entertainment media player organized by Channels and serial Episodes. " +
                    "All videos, trademarks, logos, and media belong to their respective copyright owners.",
                color = AppColors.TextSecondary,
                fontSize = 12.8.sp,
                lineHeight = 19.sp
            )
            Text(
                text = "If you are a rightful copyright owner or authorized representative and wish to claim " +
                    "or request removal of any content, please submit a content claim using the button below.",
                color = AppColors.TextSecondary,
                fontSize = 12.8.sp,
                lineHeight = 19.sp
            )
            Spacer(Modifier.height(4.dp))
            Button(
                onClick = { showClaimDialog = true },
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Copyright / Content Claim Info", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }

        // App Features
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(AppColors.Surface)
                .border(1.dp, AppColors.Border, RoundedCornerShape(16.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AboutInfoRow(Icons.Rounded.Speed, "Fast CDN Playback", "Smart caching for instant episode start & smooth seeking.")
            AboutInfoRow(Icons.Rounded.HighQuality, "Serial Episode Organization", "Every channel lists episodes cleanly in order (Episode 1, 2, 3...).")
            AboutInfoRow(Icons.Rounded.Security, "Privacy Friendly", "No account required. Favorites & watch history stay only on your device.")
        }

        // Cache Action
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(AppColors.Surface)
                .border(1.dp, AppColors.Border, RoundedCornerShape(14.dp))
                .clickable { onClearCache() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CleaningServices, null, tint = AppColors.PrimaryLight, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Clear App Cache", color = AppColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("Free up cached thumbnails & buffered video data", color = AppColors.TextSecondary, fontSize = 11.5.sp)
                }
            }
            Text("CLEAR", color = AppColors.PrimaryLight, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }

        // Footer Note
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Info, null, tint = AppColors.TextMuted, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("MovieFlix · © 2026 All Rights Reserved", color = AppColors.TextMuted, fontSize = 11.5.sp)
        }
    }

    if (showClaimDialog) {
        AlertDialog(
            onDismissRequest = { showClaimDialog = false },
            containerColor = AppColors.BgElevated,
            title = {
                Text("Submit a Content Claim", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "To file a copyright or removal claim, please provide:\n\n" +
                        "1. Exact Channel name and Episode number\n" +
                        "2. Proof of ownership or authorization\n" +
                        "3. Your contact details\n\n" +
                        "Verified claims are reviewed and processed promptly.",
                    color = AppColors.TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClaimDialog = false
                        onShowMessage("Claim notice acknowledged")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
                ) {
                    Text("Got It", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClaimDialog = false }) {
                    Text("Close", color = AppColors.TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun AboutInfoRow(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AppColors.Primary.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = AppColors.PrimaryLight, modifier = Modifier.size(18.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, color = AppColors.TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = AppColors.TextSecondary, fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}
