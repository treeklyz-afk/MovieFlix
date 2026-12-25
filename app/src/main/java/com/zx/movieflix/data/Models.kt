package com.zx.movieflix.data

import com.google.gson.annotations.SerializedName
import java.util.Locale

data class VideoItem(
    val id: String = "",
    val key: String = "",
    val name: String = "",
    val title: String = "",
    val folder: String = "",
    val size: Long = 0L,
    val contentType: String = "video/mp4",
    val isVideo: Boolean = true,
    val episodeNumber: Int? = null,
    val uploaded: String? = null,
    val etag: String? = null,
    val streamUrl: String = "",
    val downloadUrl: String = "",
    val thumbnailUrl: String? = null,
    val description: String = "",
    val isAdult: Boolean = false,
    val isWebVideo: Boolean = false
) {
    val isDirectMediaUrl: Boolean
        get() {
            val url = streamUrl.trim()
            if (url.startsWith("file:") || url.startsWith("content:")) return true
            val lower = url.lowercase(Locale.US)
            val base = lower.substringBefore("?").substringBefore("#")
            if (base.contains("/stream/") || base.contains("/stream-e2/") || base.contains("/video/upload/")) {
                return true
            }
            return Regex("\\.(mp4|m4v|m3u8|mpd|mkv|webm|mov|avi|3gp|flv|ts|ogv|wmv)$").containsMatchIn(base)
        }

    val shouldUseWebPlayer: Boolean
        get() {
            val url = streamUrl.trim()
            if (url.isBlank()) return false
            if (url.startsWith("file:") || url.startsWith("content:")) return false
            val lower = url.lowercase(Locale.US)
            if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
            // Always prefer native ExoPlayer for explicit direct video streams
            if (isDirectMediaUrl) return false
            if (isWebVideo) return true
            if (contentType.equals("text/html", ignoreCase = true)) return true
            val base = lower.substringBefore("?").substringBefore("#")
            if (Regex("\\.(html|htm|shtml|xhtml|php|asp|aspx|jsp)$").containsMatchIn(base)) return true
            if (Regex("(/play/|/play$|/embed|/embedframe|/player|/watch|/iframe|/video/|/e/|/v/|/f/|/d/|/mirror/)").containsMatchIn(base)) return true
            if (Regex("[?&](d|id|v|url|src|play|embed|stream|server)=").containsMatchIn(lower)) return true
            // Any other http(s) page URL without a direct video extension opens safely in the smart WebView player
            return true
        }

    val parsedEpisode: Int?
        get() {
            if (episodeNumber != null && episodeNumber > 0) return episodeNumber
            val m = Regex("^(?:episode|ep|e)\\s*0*(\\d+)(?:\\D|$)", RegexOption.IGNORE_CASE)
                .find(name.trim())
            return m?.groupValues?.getOrNull(1)?.toIntOrNull()
        }

    val displayTitle: String
        get() {
            val cleanTitle = title.substringBeforeLast(".").trim()
            val isAutoName = cleanTitle.isBlank() ||
                Regex("^(?:episode|ep|e)\\s*0*\\d+$", RegexOption.IGNORE_CASE).matches(cleanTitle) ||
                cleanTitle.equals(name.substringBeforeLast("."), ignoreCase = true)
            val ep = parsedEpisode
            if (ep != null && isAutoName) return "Episode $ep"
            if (cleanTitle.isNotBlank() && !cleanTitle.equals(name, ignoreCase = true) && !cleanTitle.startsWith("VID_", ignoreCase = true)) {
                return cleanTitle.replace("_", " ").replace(Regex("\\s+"), " ").trim()
            }
            val raw = title.ifBlank { name }.substringBeforeLast(".")
            val camMatch = Regex("^VID_(\\d{4})(\\d{2})(\\d{2})_(\\d{2})(\\d{2})\\d*(?:_\\d+)?$", RegexOption.IGNORE_CASE)
                .matchEntire(raw.trim())
            if (camMatch != null) {
                val (_, month, day, hour, min) = camMatch.destructured
                val months = arrayOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
                val mLabel = months.getOrNull(month.toIntOrNull()?.minus(1) ?: -1) ?: month
                return "Video $day $mLabel · $hour:$min"
            }
            return raw.replace("_", " ").replace("-", " ").replace(Regex("\\s+"), " ").trim()
                .ifBlank { name }
        }

    val channelName: String
        get() = folder.substringAfterLast("/").ifBlank { "General" }

    val extensionBadge: String
        get() {
            if (shouldUseWebPlayer) return "WEB"
            if (streamUrl.contains(".m3u8", ignoreCase = true)) return "HLS"
            return name.substringAfterLast(".", "MP4").uppercase(Locale.US).take(4)
        }

    val formattedSize: String
        get() = if (size <= 0L) (if (shouldUseWebPlayer) "Web HD" else "Stream") else formatBytes(size)

    val uploadYear: String
        get() = uploaded?.take(4)?.takeIf { it.all { ch -> ch.isDigit() } } ?: "2026"
}

fun List<VideoItem>.sortedSerially(): List<VideoItem> =
    sortedWith(
        compareBy<VideoItem>(
            { it.folder.lowercase(Locale.US) },
            { it.parsedEpisode == null },
            { it.parsedEpisode ?: Int.MAX_VALUE },
            { it.uploaded ?: "" }
        )
    )

data class ChannelFolder(
    val path: String = "",
    val name: String = "",
    val parent: String = "",
    val apiUrl: String = "",
    val videosUrl: String = "",
    val isAdult: Boolean = false,
    val thumbnailUrl: String? = null,
    val videoCount: Int = 0
)

data class VideosResponse(
    val ok: Boolean = false,
    val folder: String = "",
    val count: Int = 0,
    val videos: List<VideoItem> = emptyList(),
    val error: String? = null
)

data class FoldersResponse(
    val ok: Boolean = false,
    val count: Int = 0,
    val folders: List<ChannelFolder> = emptyList(),
    val error: String? = null
)

data class BrowseResponse(
    val ok: Boolean = false,
    val folder: String = "",
    val folders: List<ChannelFolder> = emptyList(),
    val videos: List<VideoItem> = emptyList(),
    val files: List<VideoItem> = emptyList(),
    val error: String? = null
)

data class BroadcastMessage(
    val id: String = "",
    val title: String = "",
    val message: String = "",
    val imageUrl: String? = null,
    val actionUrl: String? = null,
    val createdAt: String = ""
)

data class AdItem(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val imageUrl: String? = null,
    val clickUrl: String = "",
    val placement: String = "banner",
    val active: Boolean = true,
    val createdAt: String = ""
)

data class AdsConfig(
    val enabled: Boolean = false,
    val items: List<AdItem> = emptyList()
)

data class AppConfigResponse(
    val ok: Boolean = false,
    val broadcasts: List<BroadcastMessage> = emptyList(),
    val ads: AdsConfig = AdsConfig()
)

data class AppSettings(
    // Playback Controls (8)
    val keepScreenOn: Boolean = true,
    val autoPlayNext: Boolean = true,
    val resumePlayback: Boolean = true,
    val autoFullscreen: Boolean = false,
    val doubleTapSeek: Boolean = true,
    val startMuted: Boolean = false,
    val loopVideo: Boolean = false,
    val rememberSpeed: Boolean = true,
    // Downloads & Network (3)
    val enableVideoCache: Boolean = true,
    val wifiOnlyDownloads: Boolean = false,
    val autoDownloadNext: Boolean = false,
    // Display & Interface (6)
    val showThumbnails: Boolean = true,
    val showEpisodeBadges: Boolean = true,
    val showProgressBars: Boolean = true,
    val showFileSize: Boolean = true,
    val hapticFeedback: Boolean = true,
    val compactGrid: Boolean = false,
    // Notifications (1)
    val updateNotifications: Boolean = true,
    // Stored preference value
    val savedPlaybackSpeed: Float = 1.0f
)

data class UpdateInfo(
    val version: String,
    val title: String,
    val notes: String,
    val downloadUrl: String
)

enum class DownloadStatus {
    @SerializedName("downloading") DOWNLOADING,
    @SerializedName("paused") PAUSED,
    @SerializedName("completed") COMPLETED,
    @SerializedName("failed") FAILED
}

data class DownloadRecord(
    val key: String,
    val title: String,
    val channel: String,
    val streamUrl: String,
    val localPath: String,
    val contentUri: String? = null,
    val totalBytes: Long = 0L,
    val downloadedBytes: Long = 0L,
    val status: DownloadStatus = DownloadStatus.DOWNLOADING,
    val errorMessage: String? = null,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val progress: Float
        get() = if (totalBytes > 0L) (downloadedBytes.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f) else 0f

    val progressPercent: Int
        get() = (progress * 100f).toInt().coerceIn(0, 100)
}

data class WatchProgress(
    val key: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val fraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

fun formatBytes(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val units = arrayOf("B", "KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var idx = 0
    while (value >= 1024.0 && idx < units.lastIndex) {
        value /= 1024.0
        idx++
    }
    return if (idx == 0) "${value.toInt()} B"
    else String.format(Locale.US, "%.1f %s", value, units[idx])
}

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.US, "%d:%02d", m, s)
}
