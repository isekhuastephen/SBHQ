package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MoviePost
import com.example.ui.MainUiState
import com.example.ui.components.CinemaEmptyState
import com.example.ui.components.PosterImage
import com.example.ui.components.SectionHeader
import com.example.ui.theme.Alabaster
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianOutlineSubtle
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.ScreenbukaCrimson
import com.example.ui.theme.SilverMist
import com.example.ui.utils.formatRelativeTime

@Composable
fun AlertsScreen(
    state: MainUiState,
    hasOsPermission: Boolean,
    onRequestPermission: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onSelectInterval: (Int) -> Unit,
    onSyncNow: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenPost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val recentDrops = state.posts.take(20)
    val intervals = listOf(15 to "15m", 30 to "30m", 60 to "1h", 180 to "3h")

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .testTag("alerts_list"),
        contentPadding = PaddingValues(bottom = 112.dp)
    ) {
        // Atmospheric Cinema Header
        item(key = "alerts_header") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_cinema_backdrop_1797747504320),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianVoid.copy(alpha = 0.55f),
                                    ObsidianVoid.copy(alpha = 0.72f),
                                    ObsidianVoid
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "DROP ALERTS",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontFamily = OswaldFontFamily
                        ),
                        color = Alabaster
                    )
                    Text(
                        text = "Auto-syncs every new post published on screenbukahq.name.ng",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SilverMist
                    )
                }
            }
        }

        // Notification & Sync Control Card
        item(key = "sync_control_card") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = ObsidianElevated,
                border = BorderStroke(1.dp, ObsidianOutline)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    // OS Permission Banner if missing
                    if (!hasOsPermission) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ScreenbukaCrimson.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, ScreenbukaCrimson.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Warning,
                                    contentDescription = null,
                                    tint = CinemaGold,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Notification Permission Needed",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Alabaster
                                    )
                                    Text(
                                        text = "Allow alerts so new movie posts notify you right away.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SilverMist
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onRequestPermission,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ScreenbukaCrimson,
                                contentColor = Alabaster
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("request_notification_permission_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.action_enable_alerts),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Push Alerts Toggle Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (state.settings.notificationsEnabled && hasOsPermission) {
                                            LiveEmerald.copy(alpha = 0.16f)
                                        } else {
                                            ObsidianVoid.copy(alpha = 0.6f)
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (state.settings.notificationsEnabled) {
                                        Icons.Filled.NotificationsActive
                                    } else {
                                        Icons.Filled.NotificationsOff
                                    },
                                    contentDescription = null,
                                    tint = if (state.settings.notificationsEnabled && hasOsPermission) {
                                        LiveEmerald
                                    } else {
                                        MutedSlate
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Instant Post Alerts",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Alabaster
                                )
                                Text(
                                    text = if (state.settings.notificationsEnabled && hasOsPermission) {
                                        "Active • Alerts on new drops"
                                    } else {
                                        "Paused"
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (state.settings.notificationsEnabled && hasOsPermission) {
                                        LiveEmerald
                                    } else {
                                        MutedSlate
                                    }
                                )
                            }
                        }
                        Switch(
                            checked = state.settings.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                if (enabled && !hasOsPermission) {
                                    onRequestPermission()
                                }
                                onToggleNotifications(enabled)
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Alabaster,
                                checkedTrackColor = ScreenbukaCrimson,
                                uncheckedThumbColor = SilverMist,
                                uncheckedTrackColor = ObsidianVoid
                            ),
                            modifier = Modifier.testTag("alerts_toggle_switch")
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Background Sync Interval Picker
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Schedule,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Background check interval",
                            style = MaterialTheme.typography.labelLarge,
                            color = SilverMist
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        intervals.forEach { (minutes, label) ->
                            val selected = state.settings.syncIntervalMinutes == minutes
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) ScreenbukaCrimson else ObsidianVoid.copy(alpha = 0.6f))
                                    .border(
                                        1.dp,
                                        if (selected) ScreenbukaCrimson else ObsidianOutline,
                                        RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onSelectInterval(minutes) }
                                    .testTag("interval_chip_$minutes"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Alabaster else SilverMist
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Status + Manual Sync Now Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = LiveEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Last check: ${formatRelativeTime(state.settings.lastSyncMillis)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SilverMist
                            )
                        }
                        OutlinedButton(
                            onClick = onSyncNow,
                            enabled = !state.isSyncing,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, ObsidianOutlineSubtle),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CinemaGold),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("alerts_sync_now_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (state.isSyncing) "Syncing…" else stringResource(R.string.action_check_now),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        // Recent Releases Feed
        item(key = "recent_header") {
            SectionHeader(
                title = "Latest Website Drops",
                subtitle = if (state.unreadAlertCount > 0) {
                    "${state.unreadAlertCount} new unread"
                } else {
                    "Up to date with ScreenbukaHQ"
                },
                actionLabel = if (state.unreadAlertCount > 0) stringResource(R.string.action_mark_all_read) else null,
                onActionClick = if (state.unreadAlertCount > 0) onMarkAllRead else null
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        if (recentDrops.isEmpty()) {
            item(key = "alerts_empty") {
                CinemaEmptyState(
                    title = stringResource(R.string.empty_alerts_title),
                    body = stringResource(R.string.empty_alerts_body)
                )
            }
        } else {
            items(recentDrops, key = { "alert_${it.id}" }) { post ->
                AlertPostRow(
                    post = post,
                    onClick = { onOpenPost(post.id) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun AlertPostRow(
    post: MoviePost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("alert_item_${post.id.takeLast(8)}"),
        shape = RoundedCornerShape(16.dp),
        color = if (post.isNewUnread) ScreenbukaCrimson.copy(alpha = 0.09f) else ObsidianElevated,
        border = BorderStroke(
            1.dp,
            if (post.isNewUnread) ScreenbukaCrimson.copy(alpha = 0.4f) else ObsidianOutline
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(62.dp)
                    .height(88.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ObsidianVoid)
            ) {
                PosterImage(
                    url = post.bestImageUrl,
                    contentDescription = post.displayTitle,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (post.isNewUnread) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(ScreenbukaCrimson)
                        )
                    }
                    Text(
                        text = post.primaryCategory.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (post.isNewUnread) ScreenbukaCrimson else CinemaGold
                    )
                    Text(
                        text = "• ${formatRelativeTime(post.publishedMillis)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSlate
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = post.displayTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = Alabaster,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = post.synopsis,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverMist,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
