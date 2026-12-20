package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class SyncOutcome(
    val fetchedCount: Int,
    val newlyAddedPosts: List<MoviePost>,
    val isInitialSeed: Boolean
)

class ScreenbukaRepository(
    context: Context,
    private val dao: MovieDao = ScreenbukaDatabase.getInstance(context).movieDao(),
    private val preferences: ScreenbukaPreferences = ScreenbukaPreferences(context),
    private val feedClient: ScreenbukaFeedClient = ScreenbukaFeedClient()
) {
    private val syncMutex = Mutex()

    val allPosts: Flow<List<MoviePost>> = dao.observeAllPosts()
    val savedPosts: Flow<List<MoviePost>> = dao.observeSavedPosts()
    val unreadAlerts: Flow<List<MoviePost>> = dao.observeUnreadAlerts()
    val unreadAlertCount: Flow<Int> = dao.observeUnreadCount()
    val settings: Flow<SyncSettings> = preferences.settingsFlow

    fun observePost(id: String): Flow<MoviePost?> = dao.observePostById(id)

    suspend fun getPost(id: String): MoviePost? = dao.getPostById(id)

    suspend fun getSettingsSnapshot(): SyncSettings = preferences.getSnapshot()

    suspend fun toggleSaved(post: MoviePost) {
        dao.setSaved(post.id, !post.isSaved)
    }

    suspend fun markAlertRead(id: String) {
        dao.markAlertRead(id)
    }

    suspend fun markAllAlertsRead() {
        dao.markAllAlertsRead()
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        preferences.setNotificationsEnabled(enabled)
    }

    suspend fun markNotificationPermissionAsked() {
        preferences.markNotificationPermissionAsked()
    }

    suspend fun setSyncIntervalMinutes(minutes: Int) {
        preferences.setSyncIntervalMinutes(minutes)
    }

    /**
     * Fetches the live ScreenbukaHQ feed, merges with Room without overwriting
     * saved bookmarks, and identifies genuinely new posts since the last sync.
     */
    suspend fun syncFromWebsite(): Result<SyncOutcome> = syncMutex.withLock {
        runCatching {
            val prefs = preferences.getSnapshot()
            val existingIds = dao.getAllPostIds().toSet()
            val existingMap = mutableMapOf<String, MoviePost>()
            existingIds.forEach { id ->
                dao.getPostById(id)?.let { existingMap[id] = it }
            }

            val feedResult = feedClient.fetchLatestPosts(maxResults = 50)
            val isInitialSeed = !prefs.hasSeededInitialFeed || existingIds.isEmpty()

            val mergedPosts = feedResult.posts.mapIndexed { index, incoming ->
                val existing = existingMap[incoming.id]
                if (existing != null) {
                    incoming.copy(
                        isSaved = existing.isSaved,
                        isNewUnread = existing.isNewUnread
                    )
                } else {
                    // On initial install, highlight the 2 freshest drops in Alerts without spamming push notifications
                    val markUnread = if (isInitialSeed) index < 2 else true
                    incoming.copy(
                        isSaved = false,
                        isNewUnread = markUnread
                    )
                }
            }

            if (mergedPosts.isNotEmpty()) {
                dao.upsertPosts(mergedPosts)
            }

            val newPosts = if (isInitialSeed) {
                emptyList()
            } else {
                mergedPosts.filter { it.id !in existingIds }
                    .sortedByDescending { it.publishedMillis }
            }

            preferences.recordSyncCompleted(
                syncTimeMillis = System.currentTimeMillis(),
                feedUpdatedIso = feedResult.feedUpdatedIso,
                totalPosts = feedResult.totalResults,
                markSeeded = true
            )

            SyncOutcome(
                fetchedCount = mergedPosts.size,
                newlyAddedPosts = newPosts,
                isInitialSeed = isInitialSeed
            )
        }
    }
}
