package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.MoviePost
import com.example.ui.MainUiState
import com.example.ui.components.CategoryPillRow
import com.example.ui.components.CinemaEmptyState
import com.example.ui.components.CinemaPosterCard
import com.example.ui.components.PosterImage
import com.example.ui.components.RankedPosterCard
import com.example.ui.components.ScreenbukaWordmark
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShimmerBox
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.IceMist
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RoyalBlueDeep
import com.example.ui.theme.SapphireElevated
import com.example.ui.theme.SapphireOutline
import com.example.ui.theme.SapphireOutlineSubtle
import com.example.ui.theme.SkyGlow
import com.example.ui.utils.formatRelativeTime
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: MainUiState,
    onSelectCategory: (String) -> Unit,
    onExploreCategory: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    onWatchTrailer: (MoviePost) -> Unit,
    onToggleSave: (MoviePost) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Subtle breathing aurora effect behind the homepage
    val auroraTransition = rememberInfiniteTransition(label = "home_aurora")
    val auroraShift by auroraTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aurora_shift"
    )

    PullToRefreshBox(
        isRefreshing = state.isSyncing && state.posts.isNotEmpty(),
        onRefresh = onRefresh,
        modifier = modifier
            .fillMaxSize()
            .background(MidnightVoid)
    ) {
        // Luxury ambient Blue & Green spotlight glow layer
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ElectricBlue.copy(alpha = 0.22f),
                        RoyalBlueDeep.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.18f + auroraShift * 0.25f), h * 0.56f),
                    radius = w * 0.9f
                )
            )
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        EmeraldGreen.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(w * (0.86f - auroraShift * 0.22f), h * 0.78f),
                    radius = w * 0.75f
                )
            )
        }

        when {
            state.isInitialLoading -> {
                HomeLoadingSkeleton()
            }

            state.posts.isEmpty() && state.errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding(),
                    contentAlignment = Alignment.Center
                ) {
                    CinemaEmptyState(
                        title = stringResource(R.string.error_load_title),
                        body = stringResource(R.string.error_load_body),
                        actionLabel = stringResource(R.string.action_retry),
                        onAction = onRefresh
                    )
                }
            }

            else -> {
                val filteredPosts = state.filteredHomePosts
                val heroPosts = state.heroPosts
                val topDrops = filteredPosts.take(6)
                val latestRail = filteredPosts.take(14)

                val railCategories = listOf(
                    "Nollywood",
                    "Hollywood",
                    "TV Series",
                    "Korean",
                    "Anime",
                    "Bollywood",
                    "Action",
                    "Comedy"
                ).mapNotNull { cat ->
                    val matching = state.posts.filter { post ->
                        post.categories.any { it.equals(cat, ignoreCase = true) } ||
                            post.genre.contains(cat, ignoreCase = true)
                    }
                    if (matching.size >= 2 && state.selectedHomeCategory == "All") {
                        cat to matching
                    } else {
                        null
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_feed_list"),
                    contentPadding = PaddingValues(bottom = 116.dp)
                ) {
                    // Full-bleed Parallax Spotlight Hero Stage
                    item(key = "hero_stage") {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (heroPosts.isNotEmpty()) {
                                HeroSpotlightCarousel(
                                    posts = heroPosts,
                                    onOpenPost = onOpenPost,
                                    onWatchTrailer = { post ->
                                        if (post.trailerYoutubeId.isNotBlank()) {
                                            onWatchTrailer(post)
                                        } else {
                                            onOpenPost(post.id)
                                        }
                                    },
                                    onToggleSave = onToggleSave
                                )
                            } else {
                                Spacer(modifier = Modifier.height(120.dp))
                            }

                            // Floating Frosted Glass Header
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                shape = RoundedCornerShape(22.dp),
                                color = MidnightVoid.copy(alpha = 0.56f),
                                border = BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.horizontalGradient(
                                        listOf(
                                            ElectricBlue.copy(alpha = 0.45f),
                                            PureWhite.copy(alpha = 0.25f),
                                            EmeraldGreen.copy(alpha = 0.45f)
                                        )
                                    )
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    ScreenbukaWordmark(isSyncing = state.isSyncing)
                                    IconButton(
                                        onClick = onRefresh,
                                        modifier = Modifier.testTag("home_refresh_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = stringResource(R.string.action_check_now),
                                            tint = PureWhite,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Executive Live Sync Status Card
                    item(key = "live_status_strip") {
                        Spacer(modifier = Modifier.height(14.dp))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = SapphireElevated.copy(alpha = 0.85f),
                            border = BorderStroke(
                                1.dp,
                                Brush.horizontalGradient(
                                    listOf(ElectricBlue.copy(alpha = 0.5f), EmeraldGreen.copy(alpha = 0.5f))
                                )
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = EmeraldBright,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "ScreenbukaHQ Live Feed",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = "${state.posts.size} movies & shows synced",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = IceMist
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = ElectricBlue.copy(alpha = 0.18f),
                                    border = BorderStroke(0.8.dp, SkyGlow.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = if (state.settings.lastSyncMillis > 0) {
                                            formatRelativeTime(state.settings.lastSyncMillis)
                                        } else {
                                            "Active"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Gradient Category Filter Pills
                    item(key = "category_pills") {
                        Spacer(modifier = Modifier.height(16.dp))
                        CategoryPillRow(
                            categories = state.availableCategories,
                            selectedCategory = state.selectedHomeCategory,
                            onSelect = onSelectCategory
                        )
                        Spacer(modifier = Modifier.height(22.dp))
                    }

                    // Top Drops Ranked Editorial Carousel
                    if (topDrops.isNotEmpty()) {
                        item(key = "top_drops_header") {
                            SectionHeader(
                                title = if (state.selectedHomeCategory == "All") {
                                    "Tonight's Top Drops"
                                } else {
                                    "Top ${state.selectedHomeCategory}"
                                },
                                subtitle = "Trending premieres from Screenbuka Movie HQ"
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        item(key = "top_drops_row") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                itemsIndexed(
                                    items = topDrops,
                                    key = { _, post -> "ranked_${post.id}" }
                                ) { idx, post ->
                                    RankedPosterCard(
                                        rank = idx + 1,
                                        post = post,
                                        onClick = { onOpenPost(post.id) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(28.dp))
                        }
                    }

                    // Just Published Rail
                    if (latestRail.isNotEmpty()) {
                        item(key = "latest_header") {
                            SectionHeader(
                                title = "Just Published",
                                subtitle = "Automatically pulled live from the website",
                                actionLabel = "See All",
                                onActionClick = { onExploreCategory(state.selectedHomeCategory) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                        item(key = "latest_row") {
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(latestRail, key = { "latest_${it.id}" }) { post ->
                                    CinemaPosterCard(
                                        post = post,
                                        onClick = { onOpenPost(post.id) }
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(28.dp))
                        }
                    }

                    // Category Spotlights
                    items(
                        items = railCategories,
                        key = { (cat, _) -> "rail_$cat" }
                    ) { (category, posts) ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            SectionHeader(
                                title = when (category) {
                                    "Nollywood" -> "Nollywood Spotlight"
                                    "Hollywood" -> "Hollywood Premieres"
                                    "Korean" -> "Korean & K-Drama"
                                    "TV Series" -> "TV Series to Binge"
                                    "Anime" -> "Anime Zone"
                                    "Bollywood" -> "Bollywood Hits"
                                    else -> "$category Picks"
                                },
                                actionLabel = "Explore",
                                onActionClick = { onExploreCategory(category) }
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                items(posts.take(12), key = { "${category}_${it.id}" }) { post ->
                                    CinemaPosterCard(
                                        post = post,
                                        onClick = { onOpenPost(post.id) },
                                        width = 134.dp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(26.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroSpotlightCarousel(
    posts: List<MoviePost>,
    onOpenPost: (String) -> Unit,
    onWatchTrailer: (MoviePost) -> Unit,
    onToggleSave: (MoviePost) -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { posts.size })

    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(500.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val post = posts[page]
                val pageOffset = (
                    (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                    ).absoluteValue.coerceIn(0f, 1f)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onOpenPost(post.id) }
                ) {
                    // Subtle parallax scale depth on the full-bleed poster
                    PosterImage(
                        url = post.bestImageUrl,
                        contentDescription = post.displayTitle,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                val scale = 1.0f + pageOffset * 0.08f
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (pageOffset * 0.28f)
                            }
                    )

                    // Top sapphire atmospheric shade
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MidnightVoid.copy(alpha = 0.86f),
                                        MidnightVoid.copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Bottom cinematic sapphire-emerald fade
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(330.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        RoyalBlueDeep.copy(alpha = 0.24f),
                                        MidnightVoid.copy(alpha = 0.90f),
                                        MidnightVoid
                                    )
                                )
                            )
                    )

                    // Hero Metadata + High-Class Actions
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(7.dp),
                                color = if (post.isNewUnread) EmeraldGreen else ElectricBlue
                            ) {
                                Text(
                                    text = if (post.isNewUnread) "NEW DROP" else "FEATURED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (post.isNewUnread) MidnightVoid else PureWhite,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                            if (post.primaryCategory.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = PureWhite.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, SapphireOutlineSubtle)
                                ) {
                                    Text(
                                        text = post.primaryCategory.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PureWhite,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (post.ratingText.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(7.dp),
                                    color = MidnightVoid.copy(alpha = 0.65f),
                                    border = BorderStroke(0.8.dp, EmeraldBright.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = EmeraldBright,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = post.ratingText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = post.displayTitle,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = OswaldFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 36.sp,
                                lineHeight = 40.sp
                            ),
                            color = PureWhite,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val metaLine = buildList {
                            if (post.releaseYear.isNotBlank()) add(post.releaseYear)
                            if (post.genre.isNotBlank()) add(post.genre.substringBefore(",").trim())
                            if (post.runtime.isNotBlank()) add(post.runtime)
                            if (post.country.isNotBlank()) add(post.country.substringBefore(",").trim())
                        }.joinToString("  •  ")

                        if (metaLine.isNotBlank()) {
                            Text(
                                text = metaLine,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IceMist,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Crisp Pure White Play Trailer CTA (launches in-app player!)
                            Button(
                                onClick = { onWatchTrailer(post) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PureWhite,
                                    contentColor = MidnightVoid
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1.08f)
                                    .height(50.dp)
                                    .testTag("hero_primary_cta")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = ElectricBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (post.trailerYoutubeId.isNotBlank()) {
                                        "Watch Trailer"
                                    } else {
                                        stringResource(R.string.action_details)
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            // Royal Blue Glass Details Button
                            OutlinedButton(
                                onClick = { onOpenPost(post.id) },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, SkyGlow.copy(alpha = 0.6f)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ElectricBlue.copy(alpha = 0.22f),
                                    contentColor = PureWhite
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(0.92f)
                                    .height(50.dp)
                                    .testTag("hero_details_cta")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Info,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.action_details),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            // Save Button with Emerald active state
                            Surface(
                                shape = CircleShape,
                                color = if (post.isSaved) EmeraldGreen.copy(alpha = 0.24f) else MidnightVoid.copy(alpha = 0.56f),
                                border = BorderStroke(
                                    1.dp,
                                    if (post.isSaved) EmeraldBright else SapphireOutlineSubtle
                                )
                            ) {
                                IconButton(
                                    onClick = { onToggleSave(post) },
                                    modifier = Modifier.testTag("hero_save_button")
                                ) {
                                    Icon(
                                        imageVector = if (post.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = stringResource(R.string.action_save),
                                        tint = if (post.isSaved) EmeraldBright else PureWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sleek Blue-Green Hero Indicator Dots
        if (posts.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(posts.size) { index ->
                    val selected = pagerState.currentPage == index
                    val dotColor by animateColorAsState(
                        targetValue = if (selected) EmeraldBright else SapphireOutline,
                        label = "dot_color"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(4.dp)
                            .width(if (selected) 26.dp else 8.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) {
                                    Brush.horizontalGradient(listOf(ElectricBlue, PureWhite, EmeraldBright))
                                } else {
                                    Brush.horizontalGradient(listOf(dotColor, dotColor))
                                }
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeLoadingSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MidnightVoid)
    ) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(470.dp)
        )
        Spacer(modifier = Modifier.height(18.dp))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            repeat(4) {
                ShimmerBox(
                    modifier = Modifier
                        .width(84.dp)
                        .height(38.dp)
                        .clip(RoundedCornerShape(50))
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            modifier = Modifier.padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(3) {
                ShimmerBox(
                    modifier = Modifier
                        .width(132.dp)
                        .height(196.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
            }
        }
    }
}
