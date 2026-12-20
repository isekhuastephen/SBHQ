package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MoviePost
import com.example.data.ScreenbukaRepository
import com.example.data.SyncSettings
import com.example.notifications.PostNotificationHelper
import com.example.notifications.SyncScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppDestination(val route: String) {
    HOME("home"),
    DISCOVER("discover"),
    SAVED("saved"),
    ALERTS("alerts")
}

data class SyncBannerEvent(
    val id: Long = System.currentTimeMillis(),
    val count: Int,
    val newestPostId: String,
    val newestTitle: String
)

data class MainUiState(
    val posts: List<MoviePost> = emptyList(),
    val savedPosts: List<MoviePost> = emptyList(),
    val unreadAlertCount: Int = 0,
    val settings: SyncSettings = SyncSettings(),
    val selectedHomeCategory: String = "All",
    val selectedDiscoverCategory: String = "All",
    val searchQuery: String = "",
    val isSyncing: Boolean = false,
    val isInitialLoading: Boolean = true,
    val errorMessage: String? = null,
    val newDropBanner: SyncBannerEvent? = null,
    val showNotificationPrompt: Boolean = false
) {
    val availableCategories: List<String>
        get() {
            val found = posts.flatMap { it.categories }
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.equals("Movies", ignoreCase = true) }
                .groupingBy { it }
                .eachCount()
                .entries
                .sortedByDescending { it.value }
                .map { it.key }
            return listOf("All") + found
        }

    val heroPosts: List<MoviePost>
        get() {
            val filtered = filteredHomePosts
            return filtered.filter { it.bestImageUrl.isNotBlank() }.take(5).ifEmpty {
                filtered.take(5)
            }
        }

    val filteredHomePosts: List<MoviePost>
        get() = if (selectedHomeCategory == "All") {
            posts
        } else {
            posts.filter { post ->
                post.categories.any { it.equals(selectedHomeCategory, ignoreCase = true) } ||
                    post.genre.contains(selectedHomeCategory, ignoreCase = true)
            }
        }

    val filteredDiscoverPosts: List<MoviePost>
        get() {
            val byCategory = if (selectedDiscoverCategory == "All") {
                posts
            } else {
                posts.filter { post ->
                    post.categories.any { it.equals(selectedDiscoverCategory, ignoreCase = true) } ||
                        post.genre.contains(selectedDiscoverCategory, ignoreCase = true)
                }
            }
            val q = searchQuery.trim()
            if (q.isBlank()) return byCategory
            return byCategory.filter { post ->
                post.title.contains(q, ignoreCase = true) ||
                    post.displayTitle.contains(q, ignoreCase = true) ||
                    post.cast.contains(q, ignoreCase = true) ||
                    post.director.contains(q, ignoreCase = true) ||
                    post.genre.contains(q, ignoreCase = true) ||
                    post.country.contains(q, ignoreCase = true) ||
                    post.categoriesCsv.contains(q, ignoreCase = true) ||
                    post.releaseYear.contains(q, ignoreCase = true)
            }
        }
}

class ScreenbukaViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = ScreenbukaRepository(application)

    private val _selectedHomeCategory = MutableStateFlow("All")
    private val _selectedDiscoverCategory = MutableStateFlow("All")
    private val _searchQuery = MutableStateFlow("")
    private val _isSyncing = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _newDropBanner = MutableStateFlow<SyncBannerEvent?>(null)
    private val _showNotificationPrompt = MutableStateFlow(false)
    private val _hasCompletedFirstFetch = MutableStateFlow(false)

    val uiState: StateFlow<MainUiState> = combine(
        repository.allPosts,
        repository.savedPosts,
        repository.unreadAlertCount,
        repository.settings,
        combine(
            _selectedHomeCategory,
            _selectedDiscoverCategory,
            _searchQuery,
            _isSyncing,
            combine(_errorMessage, _newDropBanner, _showNotificationPrompt, _hasCompletedFirstFetch) { err, banner, prompt, firstDone ->
                LocalMetaState(err, banner, prompt, firstDone)
            }
        ) { homeCat, discCat, query, syncing, meta ->
            FilterAndSyncState(homeCat, discCat, query, syncing, meta)
        }
    ) { posts, saved, unreadCount, settings, filters ->
        MainUiState(
            posts = posts,
            savedPosts = saved,
            unreadAlertCount = unreadCount,
            settings = settings,
            selectedHomeCategory = filters.homeCategory,
            selectedDiscoverCategory = filters.discoverCategory,
            searchQuery = filters.searchQuery,
            isSyncing = filters.isSyncing,
            isInitialLoading = posts.isEmpty() && !filters.meta.hasCompletedFirstFetch,
            errorMessage = filters.meta.errorMessage,
            newDropBanner = filters.meta.newDropBanner,
            showNotificationPrompt = filters.meta.showNotificationPrompt
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    private val _selectedPostId = MutableStateFlow<String?>(null)
    val selectedPostId: StateFlow<String?> = _selectedPostId.asStateFlow()

    init {
        checkInitialNotificationPrompt()
        refreshNow(userInitiated = false)
        startForegroundLivePolling()
    }

    private fun checkInitialNotificationPrompt() {
        viewModelScope.launch {
            val settings = repository.getSettingsSnapshot()
            val hasPermission = PostNotificationHelper.hasNotificationPermission(getApplication())
            if (!settings.hasAskedNotificationPermission && !hasPermission) {
                delay(650)
                _showNotificationPrompt.value = true
            }
        }
    }

    private fun startForegroundLivePolling() {
        viewModelScope.launch {
            while (true) {
                delay(120_000L) // Poll every 2 minutes while app is open so new posts appear immediately
                refreshNow(userInitiated = false)
            }
        }
    }

    fun refreshNow(userInitiated: Boolean = true) {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            if (userInitiated) _errorMessage.value = null

            val result = repository.syncFromWebsite()
            result.fold(
                onSuccess = { outcome ->
                    _errorMessage.value = null
                    if (outcome.newlyAddedPosts.isNotEmpty() && !outcome.isInitialSeed) {
                        val newest = outcome.newlyAddedPosts.first()
                        _newDropBanner.value = SyncBannerEvent(
                            count = outcome.newlyAddedPosts.size,
                            newestPostId = newest.id,
                            newestTitle = newest.displayTitle
                        )
                        val settings = repository.getSettingsSnapshot()
                        if (settings.notificationsEnabled) {
                            PostNotificationHelper.notifyNewPosts(
                                context = getApplication(),
                                newPosts = outcome.newlyAddedPosts
                            )
                        }
                    }
                },
                onFailure = { throwable ->
                    if (uiState.value.posts.isEmpty() || userInitiated) {
                        _errorMessage.value = throwable.message ?: "Unable to sync ScreenbukaHQ"
                    }
                }
            )
            _hasCompletedFirstFetch.value = true
            _isSyncing.value = false
        }
    }

    fun selectHomeCategory(category: String) {
        _selectedHomeCategory.value = category
    }

    fun selectDiscoverCategory(category: String) {
        _selectedDiscoverCategory.value = category
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleSaved(post: MoviePost) {
        viewModelScope.launch {
            repository.toggleSaved(post)
        }
    }

    fun openPost(postId: String) {
        _selectedPostId.value = postId
        viewModelScope.launch {
            repository.markAlertRead(postId)
        }
    }

    fun closePost() {
        _selectedPostId.value = null
    }

    fun dismissBanner() {
        _newDropBanner.value = null
    }

    fun markAllAlertsRead() {
        viewModelScope.launch {
            repository.markAllAlertsRead()
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationsEnabled(enabled)
        }
    }

    fun setSyncIntervalMinutes(minutes: Int) {
        viewModelScope.launch {
            repository.setSyncIntervalMinutes(minutes)
            SyncScheduler.schedulePeriodicSync(
                context = getApplication(),
                intervalMinutes = minutes,
                replaceExisting = true
            )
        }
    }

    fun onNotificationPromptCompleted(granted: Boolean) {
        viewModelScope.launch {
            repository.markNotificationPermissionAsked()
            repository.setNotificationsEnabled(granted)
            _showNotificationPrompt.value = false
            if (granted) {
                SyncScheduler.schedulePeriodicSync(
                    context = getApplication(),
                    intervalMinutes = repository.getSettingsSnapshot().syncIntervalMinutes,
                    replaceExisting = true
                )
            }
        }
    }

    fun dismissNotificationPrompt() {
        viewModelScope.launch {
            repository.markNotificationPermissionAsked()
            _showNotificationPrompt.value = false
        }
    }

    fun observePost(postId: String) = repository.observePost(postId)

    private data class LocalMetaState(
        val errorMessage: String?,
        val newDropBanner: SyncBannerEvent?,
        val showNotificationPrompt: Boolean,
        val hasCompletedFirstFetch: Boolean
    )

    private data class FilterAndSyncState(
        val homeCategory: String,
        val discoverCategory: String,
        val searchQuery: String,
        val isSyncing: Boolean,
        val meta: LocalMetaState
    )
}
