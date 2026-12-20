package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.screenbukaDataStore by preferencesDataStore(name = "screenbuka_prefs")

data class SyncSettings(
    val notificationsEnabled: Boolean = true,
    val hasAskedNotificationPermission: Boolean = false,
    val syncIntervalMinutes: Int = 15,
    val lastSyncMillis: Long = 0L,
    val hasSeededInitialFeed: Boolean = false,
    val lastKnownFeedUpdatedIso: String = "",
    val totalReportedPosts: Int = 0
)

class ScreenbukaPreferences(private val context: Context) {
    private object Keys {
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val ASKED_NOTIF_PERMISSION = booleanPreferencesKey("asked_notif_permission")
        val SYNC_INTERVAL_MINUTES = intPreferencesKey("sync_interval_minutes")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
        val HAS_SEEDED_FEED = booleanPreferencesKey("has_seeded_feed")
        val LAST_FEED_UPDATED = stringPreferencesKey("last_feed_updated")
        val TOTAL_REPORTED_POSTS = intPreferencesKey("total_reported_posts")
    }

    val settingsFlow: Flow<SyncSettings> = context.screenbukaDataStore.data.map { prefs ->
        SyncSettings(
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            hasAskedNotificationPermission = prefs[Keys.ASKED_NOTIF_PERMISSION] ?: false,
            syncIntervalMinutes = (prefs[Keys.SYNC_INTERVAL_MINUTES] ?: 15).coerceAtLeast(15),
            lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L,
            hasSeededInitialFeed = prefs[Keys.HAS_SEEDED_FEED] ?: false,
            lastKnownFeedUpdatedIso = prefs[Keys.LAST_FEED_UPDATED] ?: "",
            totalReportedPosts = prefs[Keys.TOTAL_REPORTED_POSTS] ?: 0
        )
    }

    suspend fun getSnapshot(): SyncSettings = settingsFlow.first()

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.screenbukaDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun markNotificationPermissionAsked() {
        context.screenbukaDataStore.edit { it[Keys.ASKED_NOTIF_PERMISSION] = true }
    }

    suspend fun setSyncIntervalMinutes(minutes: Int) {
        context.screenbukaDataStore.edit {
            it[Keys.SYNC_INTERVAL_MINUTES] = minutes.coerceAtLeast(15)
        }
    }

    suspend fun recordSyncCompleted(
        syncTimeMillis: Long,
        feedUpdatedIso: String,
        totalPosts: Int,
        markSeeded: Boolean
    ) {
        context.screenbukaDataStore.edit { prefs ->
            prefs[Keys.LAST_SYNC_MILLIS] = syncTimeMillis
            if (feedUpdatedIso.isNotBlank()) {
                prefs[Keys.LAST_FEED_UPDATED] = feedUpdatedIso
            }
            if (totalPosts > 0) {
                prefs[Keys.TOTAL_REPORTED_POSTS] = totalPosts
            }
            if (markSeeded) {
                prefs[Keys.HAS_SEEDED_FEED] = true
            }
        }
    }
}
