package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.MoviePost
import com.example.data.ScreenbukaNetwork
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Request

object PostNotificationHelper {
    const val CHANNEL_ID = "screenbuka_new_drops"
    const val EXTRA_POST_ID = "extra_screenbuka_post_id"
    private const val SUMMARY_GROUP = "screenbuka_drops_group"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.notif_channel_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.notif_channel_desc)
                    enableLights(true)
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        }
    }

    suspend fun notifyNewPosts(context: Context, newPosts: List<MoviePost>) {
        if (newPosts.isEmpty() || !hasNotificationPermission(context)) return
        ensureChannel(context)

        val manager = NotificationManagerCompat.from(context)
        val postsToAlert = newPosts.take(3)

        postsToAlert.forEach { post ->
            val bitmap = fetchPosterBitmap(post.bestImageUrl)
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_POST_ID, post.id)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                post.id.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val subtitleMeta = buildList {
                if (post.primaryCategory.isNotBlank()) add(post.primaryCategory)
                if (post.releaseYear.isNotBlank()) add(post.releaseYear)
                if (post.runtime.isNotBlank()) add(post.runtime)
            }.joinToString(" • ")

            val bodyText = post.synopsis.take(150).let {
                if (post.synopsis.length > 150) "$it…" else it
            }

            val builder = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_stat_screenbuka)
                .setColor(0xFFE50914.toInt())
                .setContentTitle("New on Screenbuka: ${post.displayTitle}")
                .setContentText(if (subtitleMeta.isNotBlank()) "$subtitleMeta — $bodyText" else bodyText)
                .setSubText("Just Published")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setGroup(SUMMARY_GROUP)
                .setContentIntent(pendingIntent)

            if (bitmap != null) {
                builder.setLargeIcon(bitmap)
                builder.setStyle(
                    NotificationCompat.BigPictureStyle()
                        .bigPicture(bitmap)
                        .bigLargeIcon(null as Bitmap?)
                        .setBigContentTitle(post.displayTitle)
                        .setSummaryText(subtitleMeta.ifBlank { "Fresh drop on ScreenbukaHQ" })
                )
            } else {
                builder.setStyle(
                    NotificationCompat.BigTextStyle()
                        .bigText(bodyText)
                        .setSummaryText(subtitleMeta.ifBlank { "Fresh drop on ScreenbukaHQ" })
                )
            }

            runCatching {
                manager.notify(post.id.hashCode(), builder.build())
            }
        }
    }

    private suspend fun fetchPosterBitmap(url: String): Bitmap? = withContext(Dispatchers.IO) {
        if (url.isBlank()) return@withContext null
        runCatching {
            val request = Request.Builder().url(url).build()
            ScreenbukaNetwork.okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext null
                val bytes = response.body?.bytes() ?: return@withContext null
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
        }.getOrNull()
    }
}
