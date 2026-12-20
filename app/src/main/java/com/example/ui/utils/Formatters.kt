package com.example.ui.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.browser.customtabs.CustomTabColorSchemeParams
import androidx.browser.customtabs.CustomTabsIntent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatRelativeTime(timestampMillis: Long): String {
    if (timestampMillis <= 0L) return "Never"
    val now = System.currentTimeMillis()
    val diff = (now - timestampMillis).coerceAtLeast(0L)
    val minute = 60_000L
    val hour = 60 * minute
    val day = 24 * hour

    return when {
        diff < minute -> "Just now"
        diff < hour -> "${diff / minute}m ago"
        diff < day -> "${diff / hour}h ago"
        diff < 2 * day -> "Yesterday"
        diff < 7 * day -> "${diff / day}d ago"
        else -> SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(timestampMillis))
    }
}

fun formatReleaseDate(timestampMillis: Long): String {
    if (timestampMillis <= 0L) return ""
    return SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date(timestampMillis))
}

fun openUrlInCustomTab(context: Context, url: String) {
    if (!url.startsWith("https://") && !url.startsWith("http://")) return
    val uri = Uri.parse(url)
    runCatching {
        val colorParams = CustomTabColorSchemeParams.Builder()
            .setToolbarColor(0xFF050C1B.toInt())
            .setNavigationBarColor(0xFF050C1B.toInt())
            .build()
        val intent = CustomTabsIntent.Builder()
            .setDefaultColorSchemeParams(colorParams)
            .setShowTitle(true)
            .build()
        intent.launchUrl(context, uri)
    }.onFailure {
        runCatching {
            val fallback = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        }
    }
}

fun shareMoviePost(context: Context, title: String, postUrl: String) {
    val safeUrl = if (postUrl.startsWith("http")) postUrl else "https://www.screenbukahq.name.ng/"
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, "$title — check it out on Screenbuka:\n$safeUrl")
    }
    val chooser = Intent.createChooser(sendIntent, "Share movie")
    runCatching { context.startActivity(chooser) }
}
