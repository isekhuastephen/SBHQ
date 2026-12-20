package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.ScreenbukaNetwork
import com.example.data.ScreenbukaPreferences
import com.example.notifications.PostNotificationHelper
import com.example.notifications.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ScreenbukaApp : Application(), ImageLoaderFactory {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        PostNotificationHelper.ensureChannel(this)
        appScope.launch {
            val prefs = ScreenbukaPreferences(this@ScreenbukaApp).getSnapshot()
            SyncScheduler.schedulePeriodicSync(
                context = this@ScreenbukaApp,
                intervalMinutes = prefs.syncIntervalMinutes,
                replaceExisting = false
            )
        }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient(ScreenbukaNetwork.okHttpClient)
            .crossfade(true)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("poster_cache"))
                    .maxSizePercent(0.05)
                    .build()
            }
            .build()
    }
}
