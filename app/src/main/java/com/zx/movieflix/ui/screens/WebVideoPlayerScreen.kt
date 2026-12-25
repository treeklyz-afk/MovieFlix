package com.zx.movieflix.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.ThumbUpOffAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.zx.movieflix.data.AppSettings
import com.zx.movieflix.data.VideoItem
import com.zx.movieflix.ui.theme.AppColors
import java.io.ByteArrayInputStream
import java.util.Locale

private const val MOBILE_UA =
    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"
private const val DESKTOP_UA =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

private val BLOCKED_AD_HOST_KEYWORDS = listOf(
    "doubleclick.net",
    "googlesyndication.com",
    "googleadservices.com",
    "popads.net",
    "popcash.net",
    "propellerads.com",
    "adsterra.com",
    "highperformanceformat.com",
    "highrevenuegate.com",
    "profitablegatecpm.com",
    "effectivegatecpm.com",
    "exoclick.com",
    "juicyads.com",
    "trafficjunky.",
    "hilltopads.",
    "monetag.",
    "onclickalgo.",
    "onclickmax.",
    "pushwoosh.",
    "outbrain.com",
    "taboola.com",
    "mgid.com",
    "admaven.",
    "ad-maven.",
    "clkmon.",
    "adf.ly",
    "ouo.io",
    "shrinkme.",
    "realsrv.com",
    "syndication.realsrv",
    "pemsrv.com",
    "magsrv.com",
    "a.magsrv.com",
    "bet365",
    "1xbet",
    "parimatch",
    "mostbet",
    "melbet",
    "bovada",
    "chaturbate",
    "stripchat",
    "bongacams",
    "livejasmin",
    "alwingulla.",
    "tzegilo.",
    "protrafficinspector",
    "pushsdk",
    "acscdn.com",
    "a-ads.com",
    "adsco.re",
    "histats.com",
    "whos.amung.us",
    "mc.yandex.ru",
    "yandex.ru/ads",
    "clickadu.",
    "galaksion.",
    "evadav.",
    "richads.",
    "adcash.",
    "bidvertiser.",
    "popunder.",
    "pop.js"
)

private val PLAYER_ALLOW_KEYWORDS = listOf(
    "play", "embed", "stream", "player", "video", "cdn", "cloud",
    "file", "vid", "watch", "hls", "m3u8", "mp4", "rabbit", "dood",
    "mixdrop", "streamtape", "voe", "wish", "luluv", "filemoon",
    "vidsrc", "vidcloud", "megacloud", "upcloud", "hubcloud", "pika",
    "shedv", "muvopia", "googleapis", "gstatic", "jsdelivr", "unpkg", "cdnjs"
)

private fun isBlockedAdHost(host: String): Boolean {
    val h = host.lowercase(Locale.US)
    if (h.isBlank()) return false
    return BLOCKED_AD_HOST_KEYWORDS.any { h.contains(it) }
}

private fun isSameRootDomain(a: String, b: String): Boolean {
    val ha = a.lowercase(Locale.US).removePrefix("www.")
    val hb = b.lowercase(Locale.US).removePrefix("www.")
    if (ha.isBlank() || hb.isBlank()) return true
    if (ha == hb || ha.endsWith(".$hb") || hb.endsWith(".$ha")) return true
    val pa = ha.split(".")
    val pb = hb.split(".")
    if (pa.size >= 2 && pb.size >= 2) {
        val ra = pa.takeLast(2).joinToString(".")
        val rb = pb.takeLast(2).joinToString(".")
        return ra == rb
    }
    return false
}

private fun isLikelyPlayerHost(host: String): Boolean {
    val h = host.lowercase(Locale.US)
    return PLAYER_ALLOW_KEYWORDS.any { h.contains(it) }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebVideoPlayerScreen(
    video: VideoItem,
    settings: AppSettings,
    nextEpisode: VideoItem? = null,
    isLiked: Boolean = false,
    isFavorite: Boolean = false,
    onToggleLike: ((VideoItem) -> Unit)? = null,
    onToggleFavorite: ((VideoItem) -> Unit)? = null,
    onShare: ((VideoItem) -> Unit)? = null,
    onOpenNext: ((VideoItem) -> Unit)? = null,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val initialHost = remember(video.streamUrl) {
        runCatching { Uri.parse(video.streamUrl).host.orEmpty() }.getOrDefault("")
    }

    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(true) }
    var hasError by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf("") }
    var currentUrl by remember(video.streamUrl) { mutableStateOf(video.streamUrl) }
    var canGoBack by remember { mutableStateOf(false) }
    var canGoForward by remember { mutableStateOf(false) }
    var shieldEnabled by remember { mutableStateOf(true) }
    var blockedCount by remember { mutableIntStateOf(0) }
    var desktopMode by remember { mutableStateOf(false) }
    var forceLandscape by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var customView by remember { mutableStateOf<View?>(null) }
    var customViewCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    val shieldEnabledState = remember { mutableStateOf(shieldEnabled) }
    shieldEnabledState.value = shieldEnabled

    val isImmersive = customView != null || forceLandscape

    LaunchedEffect(settings.keepScreenOn) {
        activity?.let { act ->
            if (settings.keepScreenOn) {
                act.window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            } else {
                act.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    LaunchedEffect(isImmersive) {
        activity?.let { act ->
            val ctrl = WindowCompat.getInsetsController(act.window, act.window.decorView)
            if (isImmersive) {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                ctrl.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                ctrl.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                ctrl.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    fun exitCustomView() {
        customViewCallback?.onCustomViewHidden()
        customView = null
        customViewCallback = null
    }

    BackHandler {
        when {
            customView != null -> exitCustomView()
            forceLandscape -> forceLandscape = false
            webViewRef?.canGoBack() == true -> webViewRef?.goBack()
            else -> onBack()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            exitCustomView()
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                clearHistory()
                destroy()
            }
            activity?.let { act ->
                act.window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                act.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(act.window, act.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    fun openExternal(url: String) {
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF050507))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(if (!isImmersive) Modifier.statusBarsPadding().navigationBarsPadding() else Modifier)
        ) {
            // Sleek compact top toolbar (hidden only when HTML5 fullscreen customView is active)
            if (customView == null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (forceLandscape) Color(0xCC0A0A0E) else AppColors.BgElevated)
                        .padding(horizontal = 4.dp, vertical = if (forceLandscape) 2.dp else 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (forceLandscape) forceLandscape = false else onBack() },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Color.White, modifier = Modifier.size(21.dp))
                    }

                    Column(modifier = Modifier.weight(1f).padding(horizontal = 4.dp)) {
                        Text(
                            text = video.displayTitle,
                            color = Color.White,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val hostLabel = remember(currentUrl) {
                            runCatching { Uri.parse(currentUrl).host.orEmpty().removePrefix("www.") }.getOrDefault("Web Player")
                        }.ifBlank { "Web Player" }
                        Text(
                            text = if (shieldEnabled && blockedCount > 0) "$hostLabel · $blockedCount blocked" else "$hostLabel · Smart Player",
                            color = if (shieldEnabled && blockedCount > 0) Color(0xFF4ADE80) else AppColors.TextSecondary,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Ad/Redirect Shield toggle
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (shieldEnabled) Color(0xFF16A34A).copy(alpha = 0.22f) else AppColors.Surface)
                            .clickable {
                                shieldEnabled = !shieldEnabled
                                Toast.makeText(
                                    context,
                                    if (shieldEnabled) "Pop-up & Ad Shield ON" else "Shield OFF (all redirects allowed)",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .padding(horizontal = 7.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Ad Shield",
                            tint = if (shieldEnabled) Color(0xFF4ADE80) else AppColors.TextMuted,
                            modifier = Modifier.size(17.dp)
                        )
                    }

                    Spacer(Modifier.width(4.dp))

                    // Rotate / Landscape fullscreen toggle
                    IconButton(
                        onClick = { forceLandscape = !forceLandscape },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotation,
                            contentDescription = "Rotate",
                            tint = if (forceLandscape) AppColors.PrimaryLight else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Desktop / Mobile UA toggle
                    IconButton(
                        onClick = {
                            desktopMode = !desktopMode
                            webViewRef?.let { wv ->
                                wv.settings.userAgentString = if (desktopMode) DESKTOP_UA else MOBILE_UA
                                wv.reload()
                            }
                            Toast.makeText(
                                context,
                                if (desktopMode) "Desktop Player Mode" else "Mobile Player Mode",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (desktopMode) Icons.Rounded.DesktopWindows else Icons.Rounded.Smartphone,
                            contentDescription = "Toggle Desktop Mode",
                            tint = if (desktopMode) AppColors.PrimaryLight else Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Reload
                    IconButton(
                        onClick = {
                            hasError = false
                            isLoading = true
                            webViewRef?.reload()
                        },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, "Reload", tint = Color.White, modifier = Modifier.size(18.dp))
                    }

                    // Open in external browser
                    IconButton(
                        onClick = { openExternal(currentUrl.ifBlank { video.streamUrl }) },
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, "Browser", tint = AppColors.PrimaryLight, modifier = Modifier.size(18.dp))
                    }
                }
            }

            if (isLoading && progress < 100 && !hasError) {
                LinearProgressIndicator(
                    progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                    color = AppColors.Primary,
                    trackColor = AppColors.SurfaceSoft,
                    modifier = Modifier.fillMaxWidth().height(2.5.dp)
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AndroidView(
                    factory = { ctx ->
                        WebView(ctx).apply {
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            setBackgroundColor(android.graphics.Color.parseColor("#050507"))
                            setLayerType(View.LAYER_TYPE_HARDWARE, null)
                            keepScreenOn = settings.keepScreenOn

                            // Enable first-party and third-party cookies so embedded players keep session tokens like Chrome
                            runCatching {
                                val cm = CookieManager.getInstance()
                                cm.setAcceptCookie(true)
                                cm.setAcceptThirdPartyCookies(this, true)
                            }

                            this.settings.apply {
                                javaScriptEnabled = true
                                domStorageEnabled = true
                                databaseEnabled = true
                                useWideViewPort = true
                                loadWithOverviewMode = true
                                builtInZoomControls = true
                                displayZoomControls = false
                                mediaPlaybackRequiresUserGesture = false
                                mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                javaScriptCanOpenWindowsAutomatically = false
                                setSupportMultipleWindows(false)
                                allowFileAccess = false
                                allowContentAccess = false
                                cacheMode = WebSettings.LOAD_DEFAULT
                                userAgentString = MOBILE_UA
                            }

                            webViewClient = object : WebViewClient() {
                                override fun shouldInterceptRequest(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): WebResourceResponse? {
                                    if (!shieldEnabledState.value) return null
                                    val host = request?.url?.host ?: return null
                                    if (isBlockedAdHost(host) && !isSameRootDomain(host, initialHost)) {
                                        blockedCount++
                                        return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
                                    }
                                    return null
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val uri = request?.url ?: return false
                                    val scheme = uri.scheme?.lowercase(Locale.US) ?: return true
                                    // Block intent/market/telegram/upi hijack redirects
                                    if (scheme != "http" && scheme != "https") {
                                        blockedCount++
                                        return true
                                    }
                                    val host = uri.host.orEmpty()
                                    if (shieldEnabledState.value) {
                                        if (isBlockedAdHost(host)) {
                                            blockedCount++
                                            return true
                                        }
                                        // Block sudden cross-domain top-frame pop-under hijacks when tapping Play
                                        if (request.isForMainFrame &&
                                            request.hasGesture() &&
                                            initialHost.isNotBlank() &&
                                            !isSameRootDomain(host, initialHost) &&
                                            !isSameRootDomain(host, runCatching { Uri.parse(currentUrl).host.orEmpty() }.getOrDefault("")) &&
                                            !isLikelyPlayerHost(host)
                                        ) {
                                            blockedCount++
                                            return true
                                        }
                                    }
                                    return false
                                }

                                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                    hasError = false
                                    isLoading = true
                                    if (!url.isNullOrBlank() && url != "about:blank") {
                                        currentUrl = url
                                    }
                                    canGoBack = view?.canGoBack() == true
                                    canGoForward = view?.canGoForward() == true
                                }

                                override fun onPageFinished(view: WebView?, url: String?) {
                                    isLoading = false
                                    progress = 100
                                    if (!url.isNullOrBlank() && url != "about:blank") {
                                        currentUrl = url
                                    }
                                    canGoBack = view?.canGoBack() == true
                                    canGoForward = view?.canGoForward() == true
                                    // Helpful CSS polish: smooth dark background & prevent horizontal overflow on mobile
                                    view?.evaluateJavascript(
                                        "(function(){try{document.documentElement.style.background='#050507';var v=document.querySelectorAll('video');v.forEach(function(el){el.setAttribute('playsinline','');el.setAttribute('webkit-playsinline','');});}catch(e){}})();",
                                        null
                                    )
                                }

                                override fun onReceivedError(
                                    view: WebView?,
                                    request: WebResourceRequest?,
                                    error: WebResourceError?
                                ) {
                                    if (request?.isForMainFrame == true) {
                                        hasError = true
                                        isLoading = false
                                        errorMsg = error?.description?.toString() ?: "Connection error"
                                    }
                                }
                            }

                            webChromeClient = object : WebChromeClient() {
                                override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                    progress = newProgress
                                    isLoading = newProgress < 100
                                }

                                override fun onCreateWindow(
                                    view: WebView?,
                                    isDialog: Boolean,
                                    isUserGesture: Boolean,
                                    resultMsg: android.os.Message?
                                ): Boolean {
                                    // Block spam pop-up windows
                                    if (shieldEnabledState.value) {
                                        blockedCount++
                                        return false
                                    }
                                    return super.onCreateWindow(view, isDialog, isUserGesture, resultMsg)
                                }

                                override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                    if (customView != null) {
                                        callback?.onCustomViewHidden()
                                        return
                                    }
                                    customView = view
                                    customViewCallback = callback
                                }

                                override fun onHideCustomView() {
                                    customView = null
                                    customViewCallback = null
                                }
                            }

                            loadUrl(video.streamUrl)
                            webViewRef = this
                        }
                    },
                    update = { wv -> wv.keepScreenOn = settings.keepScreenOn },
                    modifier = Modifier.fillMaxSize()
                )

                // Clean Retry Card when main page fails to load
                if (hasError) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xF0050507))
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.Primary.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, null, tint = AppColors.PrimaryLight, modifier = Modifier.size(34.dp))
                            }
                            Text(
                                text = "Player Page Didn't Load",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = errorMsg.ifBlank { "Please check your internet connection or open directly in browser." },
                                color = AppColors.TextSecondary,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = {
                                        hasError = false
                                        isLoading = true
                                        webViewRef?.loadUrl(currentUrl.ifBlank { video.streamUrl })
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, null, tint = Color.White, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Retry", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { openExternal(currentUrl.ifBlank { video.streamUrl }) },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.OpenInBrowser, null, tint = Color.White, modifier = Modifier.size(17.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Open Browser", color = Color.White, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }

            // Compact bottom quick-action strip in portrait mode
            if (!isImmersive) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.BgElevated)
                        .border(0.5.dp, AppColors.Border)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { webViewRef?.goBack() },
                            enabled = canGoBack,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                "Page Back",
                                tint = if (canGoBack) Color.White else AppColors.TextMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { webViewRef?.goForward() },
                            enabled = canGoForward,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowForward,
                                "Page Forward",
                                tint = if (canGoForward) Color.White else AppColors.TextMuted.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (onToggleLike != null) {
                            IconButton(onClick = { onToggleLike(video) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Rounded.ThumbUp else Icons.Rounded.ThumbUpOffAlt,
                                    contentDescription = "Like",
                                    tint = if (isLiked) AppColors.PrimaryLight else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (onToggleFavorite != null) {
                            IconButton(onClick = { onToggleFavorite(video) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Save",
                                    tint = if (isFavorite) AppColors.PrimaryLight else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (onShare != null) {
                            IconButton(onClick = { onShare(video) }, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    Icons.Rounded.Share,
                                    contentDescription = "Share",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (nextEpisode != null && onOpenNext != null) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(AppColors.Primary)
                                    .clickable { onOpenNext(nextEpisode) }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Next", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Icon(Icons.Rounded.SkipNext, null, tint = Color.White, modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                }
            }
        }

        // Fullscreen HTML5 video container overlay
        customView?.let { fsView ->
            AndroidView(
                factory = { ctx ->
                    FrameLayout(ctx).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        (fsView.parent as? ViewGroup)?.removeView(fsView)
                        addView(
                            fsView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxSize().background(Color.Black)
            )
        }
    }
}
