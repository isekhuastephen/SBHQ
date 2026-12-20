package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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
import com.example.ui.theme.Alabaster
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianOutlineSubtle
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.ScreenbukaCrimson
import com.example.ui.theme.SilverMist
import com.example.ui.utils.formatRelativeTime
import com.example.ui.utils.openUrlInCustomTab

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: MainUiState,
    onSelectCategory: (String) -> Unit,
    onExploreCategory: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    onToggleSave: (MoviePost) -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    PullToRefreshBox(
        isRefreshing = state.isSyncing && state.posts.isNotEmpty(),
        onRefresh = onRefresh,
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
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

                // Build distinct editorial category rails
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
                    contentPadding = PaddingValues(bottom = 112.dp)
                ) {
                    // Full-bleed Spotlight Hero Stage
                    item(key = "hero_stage") {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            if (heroPosts.isNotEmpty()) {
                                HeroSpotlightCarousel(
                                    posts = heroPosts,
                                    onOpenPost = onOpenPost,
                                    onWatchTrailer = { post ->
                                        val url = post.trailerUrl.ifBlank { post.postUrl }
                                        openUrlInCustomTab(context, url)
                                    },
                                    onToggleSave = onToggleSave
                                )
                            } else {
                                Spacer(modifier = Modifier.height(120.dp))
                            }

                            // Floating Glass Top Bar overlaid cleanly over the hero stage
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .statusBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ScreenbukaWordmark(isSyncing = state.isSyncing)
                                Surface(
                                    shape = CircleShape,
                                    color = ObsidianVoid.copy(alpha = 0.58f),
                                    border = BorderStroke(1.dp, ObsidianOutlineSubtle)
                                ) {
                                    IconButton(
                                        onClick = onRefresh,
                                        modifier = Modifier.testTag("home_refresh_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Refresh,
                                            contentDescription = stringResource(R.string.action_check_now),
                                            tint = Alabaster,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Category Filter Pills
                    item(key = "category_pills") {
                        Spacer(modifier = Modifier.height(14.dp))
                        CategoryPillRow(
                            categories = state.availableCategories,
                            selectedCategory = state.selectedHomeCategory,
                            onSelect = onSelectCategory
                        )
                    }

                    // Sync status micro-caption
                    item(key = "sync_caption") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "screenbukahq.name.ng • ${state.posts.size} titles synced",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedSlate
                            )
                            Text(
                                text = if (state.settings.lastSyncMillis > 0) {
                                    "Updated ${formatRelativeTime(state.settings.lastSyncMillis)}"
                                } else {
                                    "Live Feed"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = CinemaGold
                            )
                        }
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
                                subtitle = "Straight from ScreenbukaHQ"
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
                            Spacer(modifier = Modifier.height(26.dp))
                        }
                    }

                    // Just Published Rail
                    if (latestRail.isNotEmpty()) {
                        item(key = "latest_header") {
                            SectionHeader(
                                title = "Just Published",
                                subtitle = "Auto-updated as new posts go live",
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
                            Spacer(modifier = Modifier.height(26.dp))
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
                                    "Bollywood" -> "Bollywood Beats"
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
                                        width = 132.dp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(24.dp))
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
                .height(490.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val post = posts[page]
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onOpenPost(post.id) }
                ) {
                    // Ambient full-bleed poster
                    PosterImage(
                        url = post.bestImageUrl,
                        contentDescription = post.displayTitle,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top dark gradient for status bar + wordmark legibility
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .align(Alignment.TopCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianVoid.copy(alpha = 0.88f),
                                        ObsidianVoid.copy(alpha = 0.35f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    // Cinematic bottom vignette with subtle crimson spotlight glow
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(310.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        ObsidianVoid.copy(alpha = 0.65f),
                                        ObsidianVoid.copy(alpha = 0.94f),
                                        ObsidianVoid
                                    )
                                )
                            )
                    )

                    // Hero Metadata + Actions
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        // Editorial eyebrow pills
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (post.isNewUnread) ScreenbukaCrimson else CinemaGold
                            ) {
                                Text(
                                    text = if (post.isNewUnread) "NEW DROP" else "FEATURED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (post.isNewUnread) Alabaster else ObsidianVoid,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            if (post.primaryCategory.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ObsidianVoid.copy(alpha = 0.65f),
                                    border = BorderStroke(1.dp, ObsidianOutlineSubtle)
                                ) {
                                    Text(
                                        text = post.primaryCategory.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SilverMist,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (post.ratingText.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = CinemaGold,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = post.ratingText,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = CinemaGold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = post.displayTitle,
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontFamily = OswaldFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                                lineHeight = 38.sp
                            ),
                            color = Alabaster,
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
                                color = SilverMist,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Action Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onWatchTrailer(post) },
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScreenbukaCrimson,
                                    contentColor = Alabaster
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("hero_primary_cta")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (post.trailerYoutubeId.isNotBlank()) {
                                        stringResource(R.string.action_trailer)
                                    } else {
                                        stringResource(R.string.action_details)
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }

                            OutlinedButton(
                                onClick = { onOpenPost(post.id) },
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ObsidianOutlineSubtle),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = ObsidianVoid.copy(alpha = 0.55f),
                                    contentColor = Alabaster
                                ),
                                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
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

                            Surface(
                                shape = CircleShape,
                                color = if (post.isSaved) CinemaGold.copy(alpha = 0.18f) else ObsidianVoid.copy(alpha = 0.55f),
                                border = BorderStroke(
                                    1.dp,
                                    if (post.isSaved) CinemaGold.copy(alpha = 0.7f) else ObsidianOutlineSubtle
                                )
                            ) {
                                IconButton(
                                    onClick = { onToggleSave(post) },
                                    modifier = Modifier.testTag("hero_save_button")
                                ) {
                                    Icon(
                                        imageVector = if (post.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                        contentDescription = stringResource(R.string.action_save),
                                        tint = if (post.isSaved) CinemaGold else Alabaster
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sleek Hero Pager Dots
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
                        targetValue = if (selected) ScreenbukaCrimson else ObsidianOutline,
                        label = "dot_color"
                    )
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .height(4.dp)
                            .width(if (selected) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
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
            .background(ObsidianVoid)
    ) {
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(460.dp)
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
                        .clip(RoundedCornerShape(16.dp))
                )
            }
        }
    }
}
