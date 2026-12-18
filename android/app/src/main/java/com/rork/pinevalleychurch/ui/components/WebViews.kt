package com.rork.pinevalleychurch.ui.components

import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView

/**
 * A general-purpose WebView (used for the Overflow giving embed).
 * JavaScript + DOM storage enabled, inline media allowed.
 */
@Composable
fun EmbeddedWebView(
    url: String,
    modifier: Modifier = Modifier,
    onLoaded: () -> Unit = {}
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        onLoaded()
                    }
                }
                loadUrl(url)
            }
        }
    )
}

/** Inline YouTube embed player for a given video id. */
@Composable
fun YouTubeEmbedView(
    videoId: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                webViewClient = WebViewClient()
                setBackgroundColor(android.graphics.Color.BLACK)
                loadUrl(
                    "https://www.youtube.com/embed/$videoId?playsinline=1&rel=0&modestbranding=1&autoplay=1&fs=1",
                    mapOf("Referer" to "https://www.youtube.com")
                )
            }
        },
        update = { webView ->
            val target = "https://www.youtube.com/embed/$videoId"
            if (webView.url?.startsWith(target) != true) {
                webView.loadUrl(
                    "$target?playsinline=1&rel=0&modestbranding=1&autoplay=1&fs=1",
                    mapOf("Referer" to "https://www.youtube.com")
                )
            }
        }
    )
}
