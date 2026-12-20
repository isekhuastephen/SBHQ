package com.example.ui.components

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.MoviePost
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.IceMist
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireElevated
import com.example.ui.theme.SapphireOutline
import com.example.ui.theme.SapphireOutlineSubtle
import com.example.ui.utils.openUrlInCustomTab

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun InAppTrailerPlayerOverlay(
    post: MoviePost,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val videoId = post.trailerYoutubeId.trim()
    var isBuffering by remember(videoId) { mutableStateOf(true) }
    var customFullscreenView by remember { mutableStateOf<View?>(null) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    BackHandler {
        if (customFullscreenView != null) {
            customFullscreenView = null
        } else {
            onDismiss()
        }
    }

    DisposableEffect(videoId) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                loadUrl("about:blank")
                onPause()
                clearHistory()
                removeAllViews()
                destroy()
            }
            webViewRef = null
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightVoid.copy(alpha = 0.94f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (customFullscreenView == null) onDismiss() }
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("in_app_trailer_overlay"),
        contentAlignment = Alignment.Center
    ) {
        if (customFullscreenView != null) {
            AndroidView(
                factory = {
                    FrameLayout(it).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { container ->
                    container.removeAllViews()
                    customFullscreenView?.let { fsView ->
                        (fsView.parent as? ViewGroup)?.removeView(fsView)
                        container.addView(
                            fsView,
                            ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                shape = RoundedCornerShape(24.dp),
                color = SapphireElevated,
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.horizontalGradient(
                        listOf(ElectricBlue.copy(alpha = 0.8f), PureWhite.copy(alpha = 0.35f), EmeraldGreen.copy(alpha = 0.8f))
                    )
                ),
                shadowElevation = 28.dp
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(EmeraldBright)
                                )
                                Text(
                                    text = "IN-APP TRAILER PLAYER",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldBright
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = post.displayTitle,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = OswaldFontFamily
                                ),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("close_trailer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Close trailer",
                                tint = PureWhite
                            )
                        }
                    }

                    // Embedded 16:9 YouTube Player (plays automatically in-app without leaving!)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(MidnightVoid),
                        contentAlignment = Alignment.Center
                    ) {
                        if (videoId.isNotBlank()) {
                            val embedHtml = remember(videoId) {
                                val safeId = videoId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }
                                """
                                <!DOCTYPE html>
                                <html>
                                <head>
                                  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
                                  <style>
                                    * { margin: 0; padding: 0; box-sizing: border-box; }
                                    html, body { width: 100%; height: 100%; background: #050C1B; overflow: hidden; }
                                    iframe { width: 100%; height: 100%; border: 0; }
                                  </style>
                                </head>
                                <body>
                                  <iframe
                                    src="https://www.youtube-nocookie.com/embed/$safeId?autoplay=1&playsinline=1&rel=0&modestbranding=1&controls=1&fs=1&enablejsapi=1"
                                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen"
                                    allowfullscreen
                                    referrerpolicy="strict-origin-when-cross-origin">
                                  </iframe>
                                </body>
                                </html>
                                """.trimIndent()
                            }

                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        webViewRef = this
                                        setBackgroundColor(android.graphics.Color.parseColor("#050C1B"))
                                        settings.apply {
                                            javaScriptEnabled = true
                                            domStorageEnabled = true
                                            mediaPlaybackRequiresUserGesture = false
                                            loadWithOverviewMode = true
                                            useWideViewPort = true
                                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                            userAgentString =
                                                "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
                                        }
                                        webChromeClient = object : WebChromeClient() {
                                            override fun onShowCustomView(
                                                view: View?,
                                                callback: CustomViewCallback?
                                            ) {
                                                customFullscreenView = view
                                            }

                                            override fun onHideCustomView() {
                                                customFullscreenView = null
                                            }
                                        }
                                        webViewClient = object : WebViewClient() {
                                            override fun onPageFinished(view: WebView?, url: String?) {
                                                isBuffering = false
                                            }

                                            // Keep user strictly inside the app — block external redirects to YouTube app
                                            override fun shouldOverrideUrlLoading(
                                                view: WebView?,
                                                request: WebResourceRequest?
                                            ): Boolean {
                                                val host = request?.url?.host.orEmpty().lowercase()
                                                val scheme = request?.url?.scheme.orEmpty().lowercase()
                                                if (scheme != "https" && scheme != "http") return true
                                                return !(host.contains("youtube-nocookie.com") ||
                                                    host.contains("youtube.com") ||
                                                    host.contains("googlevideo.com") ||
                                                    host.contains("screenbukahq.name.ng"))
                                            }
                                        }
                                        loadDataWithBaseURL(
                                            "https://www.screenbukahq.name.ng/",
                                            embedHtml,
                                            "text/html",
                                            "UTF-8",
                                            null
                                        )
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )

                            if (isBuffering) {
                                CircularProgressIndicator(
                                    color = EmeraldBright,
                                    trackColor = ElectricBlue.copy(alpha = 0.25f),
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayCircle,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "No embedded trailer available for this title.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = IceMist
                                )
                            }
                        }
                    }

                    // Footer Info Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MidnightVoid.copy(alpha = 0.45f))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val meta = buildList {
                            if (post.primaryCategory.isNotBlank()) add(post.primaryCategory)
                            if (post.releaseYear.isNotBlank()) add(post.releaseYear)
                            if (post.runtime.isNotBlank()) add(post.runtime)
                        }.joinToString(" • ")

                        Text(
                            text = meta.ifBlank { "Screenbuka Movie HQ" },
                            style = MaterialTheme.typography.labelMedium,
                            color = IceMist,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (post.trailerUrl.isNotBlank()) {
                            TextButton(
                                onClick = { openUrlInCustomTab(context, post.trailerUrl) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Browser",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricBlue
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
