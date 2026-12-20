package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PaintingStyle
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.MoviePost
import com.example.ui.AppDestination
import com.example.ui.theme.Alabaster
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.LiveEmerald
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianGlass
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianOutlineSubtle
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ScreenbukaCrimson
import com.example.ui.theme.SilverMist

@Composable
fun ScreenbukaWordmark(
    isSyncing: Boolean,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "live_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isSyncing) 450 else 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Signature crimson cinema aperture bar
        Box(
            modifier = Modifier
                .width(6.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(
                    Brush.verticalGradient(listOf(ScreenbukaCrimson, CinemaGold))
                )
        )
        Text(
            text = stringResource(R.string.brand_wordmark),
            style = MaterialTheme.typography.headlineLarge.copy(
                fontFamily = OswaldFontFamily,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.2.sp,
                fontSize = 22.sp
            ),
            color = Alabaster
        )
        Surface(
            shape = CircleShape,
            color = if (isSyncing) ScreenbukaCrimson.copy(alpha = 0.22f) else LiveEmerald.copy(alpha = 0.14f),
            border = BorderStroke(
                width = 1.dp,
                color = if (isSyncing) ScreenbukaCrimson.copy(alpha = 0.65f) else LiveEmerald.copy(alpha = 0.45f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .alpha(pulseAlpha)
                        .clip(CircleShape)
                        .background(if (isSyncing) ScreenbukaCrimson else LiveEmerald)
                )
                Text(
                    text = if (isSyncing) "SYNC" else "LIVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSyncing) ScreenbukaCrimson else LiveEmerald
                )
            }
        }
    }
}

@Composable
fun CategoryPillRow(
    categories: List<String>,
    selectedCategory: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories, key = { it }) { category ->
            val selected = category.equals(selectedCategory, ignoreCase = true)
            val bgColor by animateColorAsState(
                targetValue = if (selected) ScreenbukaCrimson else ObsidianElevated,
                animationSpec = tween(180),
                label = "pill_bg"
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) ScreenbukaCrimson else ObsidianOutline,
                animationSpec = tween(180),
                label = "pill_border"
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(50))
                    .clickable { onSelect(category) }
                    .padding(horizontal = 16.dp, vertical = 9.dp)
                    .testTag("category_pill_${category.lowercase().replace(" ", "_")}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Alabaster else SilverMist,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CinemaPosterCard(
    post: MoviePost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 136.dp
) {
    Column(
        modifier = modifier
            .width(width)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("movie_card_${post.id.takeLast(8)}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianElevated)
                .border(1.dp, ObsidianOutlineSubtle, RoundedCornerShape(16.dp))
        ) {
            PosterImage(
                url = post.bestImageUrl,
                contentDescription = post.displayTitle,
                modifier = Modifier.fillMaxSize()
            )

            // Subtle bottom vignette for legibility
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.88f))
                        )
                    )
            )

            if (post.isNewUnread) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = ScreenbukaCrimson
                ) {
                    Text(
                        text = "NEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = Alabaster,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            if (post.ratingText.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = ObsidianVoid.copy(alpha = 0.78f),
                    border = BorderStroke(0.5.dp, CinemaGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = CinemaGold,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = post.ratingText.substringBefore("/").trim(),
                            style = MaterialTheme.typography.labelSmall,
                            color = CinemaGold
                        )
                    }
                }
            }

            if (post.releaseYear.isNotBlank()) {
                Text(
                    text = post.releaseYear,
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverMist,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 9.dp, vertical = 7.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = post.displayTitle,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.5.sp),
            color = Alabaster,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = post.primaryCategory,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
            color = MutedSlate,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun RankedPosterCard(
    rank: Int,
    post: MoviePost,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(172.dp)
            .clickable(onClick = onClick)
            .testTag("ranked_card_$rank"),
        contentAlignment = Alignment.BottomStart
    ) {
        // Poster offset to the right so the oversized rank digit overlaps editorially
        Box(
            modifier = Modifier
                .padding(start = 34.dp)
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(16.dp))
                .background(ObsidianElevated)
                .border(1.dp, ObsidianOutlineSubtle, RoundedCornerShape(16.dp))
        ) {
            PosterImage(
                url = post.bestImageUrl,
                contentDescription = post.displayTitle,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.92f))
                        )
                    )
            )
            Text(
                text = post.displayTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                color = Alabaster,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 10.dp, vertical = 9.dp)
            )
            if (post.isNewUnread) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = ScreenbukaCrimson
                ) {
                    Text(
                        text = "FRESH",
                        style = MaterialTheme.typography.labelSmall,
                        color = Alabaster,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Dramatic outlined cinema numeral
        val rankStr = rank.toString()
        Box(
            modifier = Modifier.offset(x = (-2).dp, y = 10.dp)
        ) {
            Text(
                text = rankStr,
                style = TextStyle(
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 96.sp,
                    lineHeight = 96.sp,
                    color = ObsidianVoid.copy(alpha = 0.85f)
                )
            )
            Text(
                text = rankStr,
                style = TextStyle(
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 96.sp,
                    lineHeight = 96.sp,
                    brush = Brush.verticalGradient(
                        listOf(CinemaGold, ScreenbukaCrimson)
                    ),
                    drawStyle = Stroke(
                        width = 4.5f,
                        join = StrokeJoin.Round
                    )
                )
            )
        }
    }
}

@Composable
fun PosterImage(
    url: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    if (url.isBlank()) {
        Image(
            painter = painterResource(id = R.drawable.img_cinema_backdrop_1797747504320),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        SubcomposeAsyncImage(
            model = url,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier,
            loading = { ShimmerBox(modifier = Modifier.fillMaxSize()) },
            error = {
                Image(
                    painter = painterResource(id = R.drawable.img_cinema_backdrop_1797747504320),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        )
    }
}

@Composable
fun ShimmerBox(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_shift"
    )
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    ObsidianElevated,
                    Color(0xFF252534),
                    ObsidianElevated
                ),
                start = androidx.compose.ui.geometry.Offset(shift - 300f, 0f),
                end = androidx.compose.ui.geometry.Offset(shift, 300f)
            )
        )
    )
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(ScreenbukaCrimson)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = Alabaster
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate,
                    modifier = Modifier.padding(start = 11.dp, top = 2.dp)
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = CinemaGold
                )
            }
        }
    }
}

@Composable
fun FloatingGlassBottomBar(
    current: AppDestination,
    unreadAlertCount: Int,
    onSelect: (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp),
            shape = RoundedCornerShape(33.dp),
            color = ObsidianGlass,
            border = BorderStroke(1.dp, ObsidianOutlineSubtle),
            shadowElevation = 18.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavPillItem(
                    label = stringResource(R.string.nav_home),
                    selected = current == AppDestination.HOME,
                    selectedIcon = Icons.Filled.Home,
                    unselectedIcon = Icons.Outlined.Home,
                    badgeCount = 0,
                    testTag = "nav_home",
                    onClick = { onSelect(AppDestination.HOME) }
                )
                NavPillItem(
                    label = stringResource(R.string.nav_discover),
                    selected = current == AppDestination.DISCOVER,
                    selectedIcon = Icons.Filled.Explore,
                    unselectedIcon = Icons.Outlined.Explore,
                    badgeCount = 0,
                    testTag = "nav_discover",
                    onClick = { onSelect(AppDestination.DISCOVER) }
                )
                NavPillItem(
                    label = stringResource(R.string.nav_saved),
                    selected = current == AppDestination.SAVED,
                    selectedIcon = Icons.Filled.Bookmark,
                    unselectedIcon = Icons.Outlined.BookmarkBorder,
                    badgeCount = 0,
                    testTag = "nav_saved",
                    onClick = { onSelect(AppDestination.SAVED) }
                )
                NavPillItem(
                    label = stringResource(R.string.nav_alerts),
                    selected = current == AppDestination.ALERTS,
                    selectedIcon = Icons.Filled.Notifications,
                    unselectedIcon = Icons.Outlined.Notifications,
                    badgeCount = unreadAlertCount,
                    testTag = "nav_alerts",
                    onClick = { onSelect(AppDestination.ALERTS) }
                )
            }
        }
    }
}

@Composable
private fun NavPillItem(
    label: String,
    selected: Boolean,
    selectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    unselectedIcon: androidx.compose.ui.graphics.vector.ImageVector,
    badgeCount: Int,
    testTag: String,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue = if (selected) ScreenbukaCrimson.copy(alpha = 0.2f) else Color.Transparent,
        animationSpec = tween(180),
        label = "nav_bg"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) ScreenbukaCrimson else SilverMist,
        animationSpec = tween(180),
        label = "nav_tint"
    )
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = if (selected) 14.dp else 12.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box {
            Icon(
                imageVector = if (selected) selectedIcon else unselectedIcon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier.size(22.dp)
            )
            if (badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-4).dp)
                        .size(if (badgeCount > 9) 18.dp else 16.dp)
                        .clip(CircleShape)
                        .background(ScreenbukaCrimson)
                        .border(1.dp, ObsidianVoid, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        color = Alabaster
                    )
                }
            }
        }
        if (selected) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = OutfitFontFamily,
                    fontSize = 13.sp
                ),
                color = Alabaster,
                maxLines = 1
            )
        }
    }
}

@Composable
fun CinemaEmptyState(
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_empty_reel_1797747506229),
            contentDescription = title,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(168.dp)
                .clip(RoundedCornerShape(24.dp))
        )
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = Alabaster,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = SilverMist,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ScreenbukaCrimson,
                    contentColor = Alabaster
                ),
                modifier = Modifier.height(48.dp)
            ) {
                Text(text = actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun NotificationPermissionOverlay(
    onEnable: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.78f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = ObsidianElevated,
            border = BorderStroke(1.dp, ObsidianOutline),
            shadowElevation = 24.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(ScreenbukaCrimson.copy(alpha = 0.35f), Color.Transparent)
                            )
                        )
                        .border(1.5.dp, ScreenbukaCrimson.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = stringResource(R.string.notif_prompt_title),
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontFamily = OswaldFontFamily,
                        letterSpacing = 0.6.sp
                    ),
                    color = Alabaster,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.notif_prompt_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverMist,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onEnable,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ScreenbukaCrimson,
                        contentColor = Alabaster
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("enable_notifications_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_enable_alerts),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("dismiss_notifications_button")
                ) {
                    Text(
                        text = stringResource(R.string.action_not_now),
                        style = MaterialTheme.typography.labelLarge,
                        color = MutedSlate
                    )
                }
            }
        }
    }
}
