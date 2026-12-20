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
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.IceMist
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.SapphireElevated
import com.example.ui.theme.SapphireGlass
import com.example.ui.theme.SapphireOutline
import com.example.ui.theme.SapphireOutlineSubtle
import com.example.ui.theme.SkyGlow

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
            animation = tween(durationMillis = if (isSyncing) 450 else 1350, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(9.dp)
    ) {
        // Signature Blue-White-Green cinema prism bar
        Box(
            modifier = Modifier
                .width(6.dp)
                .height(26.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(
                    Brush.verticalGradient(listOf(ElectricBlue, PureWhite, EmeraldGreen))
                )
        )
        Column {
            Text(
                text = "SCREENBUKA",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    fontSize = 20.sp,
                    lineHeight = 20.sp
                ),
                color = PureWhite
            )
            Text(
                text = "MOVIE HQ",
                style = MaterialTheme.typography.labelSmall.copy(
                    letterSpacing = 2.8.sp,
                    fontSize = 8.5.sp
                ),
                color = SkyGlow
            )
        }
        Surface(
            shape = CircleShape,
            color = if (isSyncing) ElectricBlue.copy(alpha = 0.24f) else EmeraldGreen.copy(alpha = 0.16f),
            border = BorderStroke(
                width = 1.dp,
                color = if (isSyncing) ElectricBlue.copy(alpha = 0.7f) else EmeraldBright.copy(alpha = 0.55f)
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
                        .background(if (isSyncing) SkyGlow else EmeraldBright)
                )
                Text(
                    text = if (isSyncing) "SYNC" else "LIVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSyncing) SkyGlow else EmeraldBright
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
            val borderColor by animateColorAsState(
                targetValue = if (selected) PureWhite.copy(alpha = 0.55f) else SapphireOutline,
                animationSpec = tween(180),
                label = "pill_border"
            )
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (selected) {
                            Brush.horizontalGradient(listOf(ElectricBlue, EmeraldGreen))
                        } else {
                            Brush.horizontalGradient(listOf(SapphireElevated, SapphireElevated))
                        }
                    )
                    .border(1.dp, borderColor, RoundedCornerShape(50))
                    .clickable { onSelect(category) }
                    .padding(horizontal = 17.dp, vertical = 9.dp)
                    .testTag("category_pill_${category.lowercase().replace(" ", "_")}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) PureWhite else IceMist,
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
    width: Dp = 138.dp
) {
    Column(
        modifier = modifier
            .width(width)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("movie_card_${post.id.takeLast(8)}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(18.dp))
                .background(SapphireElevated)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(
                            PureWhite.copy(alpha = 0.24f),
                            ElectricBlue.copy(alpha = 0.18f),
                            EmeraldGreen.copy(alpha = 0.22f)
                        )
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            PosterImage(
                url = post.bestImageUrl,
                contentDescription = post.displayTitle,
                modifier = Modifier.fillMaxSize()
            )

            // Crisp sapphire bottom vignette
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, MidnightVoid.copy(alpha = 0.90f))
                        )
                    )
            )

            if (post.isNewUnread) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(7.dp),
                    color = EmeraldGreen
                ) {
                    Text(
                        text = "NEW",
                        style = MaterialTheme.typography.labelSmall,
                        color = MidnightVoid,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            if (post.ratingText.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    shape = RoundedCornerShape(8.dp),
                    color = MidnightVoid.copy(alpha = 0.80f),
                    border = BorderStroke(0.6.dp, SkyGlow.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = EmeraldBright,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = post.ratingText.substringBefore("/").trim(),
                            style = MaterialTheme.typography.labelSmall,
                            color = PureWhite
                        )
                    }
                }
            }

            if (post.releaseYear.isNotBlank()) {
                Text(
                    text = post.releaseYear,
                    style = MaterialTheme.typography.labelSmall,
                    color = SkyGlow,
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
            color = PureWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = post.primaryCategory,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
            color = CoolSlate,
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
            .width(176.dp)
            .clickable(onClick = onClick)
            .testTag("ranked_card_$rank"),
        contentAlignment = Alignment.BottomStart
    ) {
        Box(
            modifier = Modifier
                .padding(start = 36.dp)
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .clip(RoundedCornerShape(18.dp))
                .background(SapphireElevated)
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(PureWhite.copy(alpha = 0.28f), ElectricBlue.copy(alpha = 0.35f))
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            PosterImage(
                url = post.bestImageUrl,
                contentDescription = post.displayTitle,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, MidnightVoid.copy(alpha = 0.94f))
                        )
                    )
            )
            Text(
                text = post.displayTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                color = PureWhite,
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
                    color = EmeraldGreen
                ) {
                    Text(
                        text = "FRESH",
                        style = MaterialTheme.typography.labelSmall,
                        color = MidnightVoid,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }

        val rankStr = rank.toString()
        Box(modifier = Modifier.offset(x = (-2).dp, y = 10.dp)) {
            Text(
                text = rankStr,
                style = TextStyle(
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 98.sp,
                    lineHeight = 98.sp,
                    color = MidnightVoid.copy(alpha = 0.88f)
                )
            )
            Text(
                text = rankStr,
                style = TextStyle(
                    fontFamily = OswaldFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 98.sp,
                    lineHeight = 98.sp,
                    brush = Brush.verticalGradient(
                        listOf(PureWhite, SkyGlow, EmeraldBright)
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
            painter = painterResource(id = R.drawable.img_blue_cinema_backdrop_1797749662099),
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
                    painter = painterResource(id = R.drawable.img_blue_cinema_backdrop_1797749662099),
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
                    SapphireElevated,
                    Color(0xFF1A3566),
                    SapphireElevated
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
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(4.dp)
                        .height(18.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            Brush.verticalGradient(listOf(ElectricBlue, EmeraldBright))
                        )
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite
                )
            }
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoolSlate,
                    modifier = Modifier.padding(start = 13.dp, top = 2.dp)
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
                    color = EmeraldBright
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
            color = SapphireGlass,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.horizontalGradient(
                    listOf(
                        ElectricBlue.copy(alpha = 0.5f),
                        PureWhite.copy(alpha = 0.25f),
                        EmeraldGreen.copy(alpha = 0.5f)
                    )
                )
            ),
            shadowElevation = 20.dp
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
    val contentColor by animateColorAsState(
        targetValue = if (selected) PureWhite else IceMist.copy(alpha = 0.78f),
        animationSpec = tween(180),
        label = "nav_tint"
    )
    Row(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(24.dp))
            .background(
                if (selected) {
                    Brush.horizontalGradient(listOf(ElectricBlue, RoyalBlueDeep))
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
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
                        .background(EmeraldGreen)
                        .border(1.dp, MidnightVoid, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        color = MidnightVoid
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
                color = PureWhite,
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
        Box(
            modifier = Modifier
                .size(148.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(
                    Brush.radialGradient(
                        listOf(ElectricBlue.copy(alpha = 0.25f), EmeraldGreen.copy(alpha = 0.14f), SapphireElevated)
                    )
                )
                .border(1.dp, SapphireOutlineSubtle, RoundedCornerShape(28.dp)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_blue_cinema_backdrop_1797749662099),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(28.dp))
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = PureWhite,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = IceMist,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(modifier = Modifier.height(22.dp))
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = PureWhite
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
            .background(MidnightVoid.copy(alpha = 0.80f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = SapphireElevated,
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.horizontalGradient(
                    listOf(ElectricBlue.copy(alpha = 0.7f), PureWhite.copy(alpha = 0.3f), EmeraldGreen.copy(alpha = 0.7f))
                )
            ),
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
                                listOf(EmeraldGreen.copy(alpha = 0.35f), ElectricBlue.copy(alpha = 0.16f), Color.Transparent)
                            )
                        )
                        .border(1.5.dp, EmeraldBright.copy(alpha = 0.75f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = PureWhite,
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
                    color = PureWhite,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.notif_prompt_body),
                    style = MaterialTheme.typography.bodyMedium,
                    color = IceMist,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onEnable,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldGreen,
                        contentColor = MidnightVoid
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
                        color = CoolSlate
                    )
                }
            }
        }
    }
}
