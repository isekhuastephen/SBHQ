package com.example

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.notifications.PostNotificationHelper
import com.example.ui.AppDestination
import com.example.ui.ScreenbukaViewModel
import com.example.ui.SyncBannerEvent
import com.example.ui.components.FloatingGlassBottomBar
import com.example.ui.components.NotificationPermissionOverlay
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.DiscoverScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MovieDetailScreen
import com.example.ui.screens.SavedScreen
import com.example.ui.theme.Alabaster
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.ScreenbukaCrimson
import com.example.ui.theme.ScreenbukaTheme
import com.example.ui.theme.SilverMist

class MainActivity : ComponentActivity() {
    private val viewModel: ScreenbukaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        handleNotificationIntent(intent)

        setContent {
            ScreenbukaTheme {
                ScreenbukaRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val postId = intent?.getStringExtra(PostNotificationHelper.EXTRA_POST_ID)
        if (!postId.isNullOrBlank()) {
            viewModel.openPost(postId)
            intent.removeExtra(PostNotificationHelper.EXTRA_POST_ID)
        }
    }
}

@Composable
private fun ScreenbukaRoot(viewModel: ScreenbukaViewModel) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedPostId by viewModel.selectedPostId.collectAsStateWithLifecycle()
    var currentDestination by remember { mutableStateOf(AppDestination.HOME) }
    var hasOsNotifPermission by remember {
        mutableStateOf(PostNotificationHelper.hasNotificationPermission(context))
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasOsNotifPermission = granted || PostNotificationHelper.hasNotificationPermission(context)
        viewModel.onNotificationPromptCompleted(granted)
    }

    val triggerPermissionFlow = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasOsNotifPermission = PostNotificationHelper.hasNotificationPermission(context)
            viewModel.onNotificationPromptCompleted(hasOsNotifPermission)
        }
    }

    // Re-check permission whenever Alerts screen opens
    LaunchedEffect(currentDestination) {
        hasOsNotifPermission = PostNotificationHelper.hasNotificationPermission(context)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail) {
                ScreenbukaNavRail(
                    current = currentDestination,
                    unreadAlertCount = state.unreadAlertCount,
                    onSelect = {
                        currentDestination = it
                        if (selectedPostId != null) viewModel.closePost()
                    }
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                when (currentDestination) {
                    AppDestination.HOME -> HomeScreen(
                        state = state,
                        onSelectCategory = viewModel::selectHomeCategory,
                        onExploreCategory = { category ->
                            viewModel.selectDiscoverCategory(category)
                            currentDestination = AppDestination.DISCOVER
                        },
                        onOpenPost = viewModel::openPost,
                        onToggleSave = viewModel::toggleSaved,
                        onRefresh = { viewModel.refreshNow(userInitiated = true) }
                    )

                    AppDestination.DISCOVER -> DiscoverScreen(
                        state = state,
                        onSearchQueryChange = viewModel::updateSearchQuery,
                        onSelectCategory = viewModel::selectDiscoverCategory,
                        onOpenPost = viewModel::openPost
                    )

                    AppDestination.SAVED -> SavedScreen(
                        savedPosts = state.savedPosts,
                        onOpenPost = viewModel::openPost,
                        onExploreClick = { currentDestination = AppDestination.DISCOVER }
                    )

                    AppDestination.ALERTS -> AlertsScreen(
                        state = state,
                        hasOsPermission = hasOsNotifPermission,
                        onRequestPermission = triggerPermissionFlow,
                        onToggleNotifications = viewModel::setNotificationsEnabled,
                        onSelectInterval = viewModel::setSyncIntervalMinutes,
                        onSyncNow = { viewModel.refreshNow(userInitiated = true) },
                        onMarkAllRead = viewModel::markAllAlertsRead,
                        onOpenPost = viewModel::openPost
                    )
                }

                // Floating Glass Bottom Bar (Phone / Compact)
                if (!useNavRail && selectedPostId == null) {
                    FloatingGlassBottomBar(
                        current = currentDestination,
                        unreadAlertCount = state.unreadAlertCount,
                        onSelect = { currentDestination = it },
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                // Live New-Drop In-App Toast Banner
                androidx.compose.animation.AnimatedVisibility(
                    visible = state.newDropBanner != null && selectedPostId == null,
                    enter = slideInVertically { -it } + fadeIn(),
                    exit = slideOutVertically { -it } + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    state.newDropBanner?.let { banner ->
                        NewDropBanner(
                            event = banner,
                            onTap = {
                                viewModel.dismissBanner()
                                viewModel.openPost(banner.newestPostId)
                            },
                            onDismiss = viewModel::dismissBanner
                        )
                    }
                }

                // Slide-over Movie Detail Screen
                androidx.compose.animation.AnimatedVisibility(
                    visible = selectedPostId != null,
                    enter = slideInHorizontally { it / 2 } + fadeIn(),
                    exit = slideOutHorizontally { it / 2 } + fadeOut()
                ) {
                    val activeId = selectedPostId
                    if (activeId != null) {
                        val observedPost by viewModel.observePost(activeId)
                            .collectAsStateWithLifecycle(initialValue = state.posts.firstOrNull { it.id == activeId })
                        val post = observedPost
                        if (post != null) {
                            val related = remember(post.id, state.posts) {
                                state.posts
                                    .filter { it.id != post.id }
                                    .sortedByDescending { candidate ->
                                        val sharedCats = candidate.categories.count { c ->
                                            post.categories.any { it.equals(c, ignoreCase = true) }
                                        }
                                        sharedCats
                                    }
                                    .take(10)
                            }
                            MovieDetailScreen(
                                post = post,
                                relatedPosts = related,
                                onBack = viewModel::closePost,
                                onToggleSave = viewModel::toggleSaved,
                                onOpenRelated = viewModel::openPost
                            )
                        }
                    }
                }
            }
        }

        // First-launch notification permission welcome modal
        AnimatedVisibility(
            visible = state.showNotificationPrompt,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            NotificationPermissionOverlay(
                onEnable = triggerPermissionFlow,
                onDismiss = viewModel::dismissNotificationPrompt
            )
        }
    }
}

@Composable
private fun NewDropBanner(
    event: SyncBannerEvent,
    onTap: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onTap),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianElevated,
        border = BorderStroke(1.dp, ScreenbukaCrimson.copy(alpha = 0.7f)),
        shadowElevation = 18.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.NotificationsActive,
                contentDescription = null,
                tint = CinemaGold,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = if (event.count == 1) {
                    "New drop: ${event.newestTitle}"
                } else {
                    "${event.count} new posts added — ${event.newestTitle}"
                },
                style = MaterialTheme.typography.labelLarge,
                color = Alabaster,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Filled.Close,
                    contentDescription = stringResource(R.string.action_close),
                    tint = SilverMist,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ScreenbukaNavRail(
    current: AppDestination,
    unreadAlertCount: Int,
    onSelect: (AppDestination) -> Unit
) {
    NavigationRail(
        containerColor = ObsidianSurface,
        contentColor = Alabaster
    ) {
        Spacer(modifier = Modifier.weight(1f))
        AppDestination.entries.forEach { dest ->
            val selected = dest == current
            val label = when (dest) {
                AppDestination.HOME -> stringResource(R.string.nav_home)
                AppDestination.DISCOVER -> stringResource(R.string.nav_discover)
                AppDestination.SAVED -> stringResource(R.string.nav_saved)
                AppDestination.ALERTS -> stringResource(R.string.nav_alerts)
            }
            val icon = when (dest) {
                AppDestination.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                AppDestination.DISCOVER -> if (selected) Icons.Filled.Explore else Icons.Outlined.Explore
                AppDestination.SAVED -> if (selected) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder
                AppDestination.ALERTS -> if (selected) Icons.Filled.Notifications else Icons.Outlined.Notifications
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelect(dest) },
                icon = {
                    if (dest == AppDestination.ALERTS && unreadAlertCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = ScreenbukaCrimson) {
                                    Text(if (unreadAlertCount > 9) "9+" else unreadAlertCount.toString())
                                }
                            }
                        ) {
                            Icon(imageVector = icon, contentDescription = label)
                        }
                    } else {
                        Icon(imageVector = icon, contentDescription = label)
                    }
                },
                label = { Text(label) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = ScreenbukaCrimson,
                    selectedTextColor = Alabaster,
                    indicatorColor = ScreenbukaCrimson.copy(alpha = 0.2f),
                    unselectedIconColor = SilverMist,
                    unselectedTextColor = SilverMist
                )
            )
        }
        Spacer(modifier = Modifier.weight(1f))
    }
}
