package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.components.CinemaPosterCard
import com.example.ui.components.PosterImage
import com.example.ui.components.SectionHeader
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
import com.example.ui.utils.formatReleaseDate
import com.example.ui.utils.openUrlInCustomTab
import com.example.ui.utils.shareMoviePost

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieDetailScreen(
    post: MoviePost,
    relatedPosts: List<MoviePost>,
    onBack: () -> Unit,
    onToggleSave: (MoviePost) -> Unit,
    onOpenRelated: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current

    val infoItems = buildList {
        if (post.director.isNotBlank()) add("Director" to post.director)
        if (post.runtime.isNotBlank()) add("Runtime" to post.runtime)
        if (post.country.isNotBlank()) add("Country" to post.country)
        if (post.language.isNotBlank()) add("Language" to post.language)
        if (post.subtitles.isNotBlank()) add("Subtitles" to post.subtitles)
        if (post.genre.isNotBlank()) add("Genre" to post.genre)
        val published = formatReleaseDate(post.publishedMillis)
        if (published.isNotBlank()) add("Published" to published)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .navigationBarsPadding()
            .testTag("movie_detail_screen"),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        // Edge-to-Edge Poster Backdrop + Floating Actions
        item(key = "detail_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                PosterImage(
                    url = post.bestImageUrl,
                    contentDescription = post.displayTitle,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(ObsidianVoid.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    ObsidianVoid.copy(alpha = 0.7f),
                                    ObsidianVoid
                                )
                            )
                        )
                )

                // Floating Glass Toolbar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ObsidianVoid.copy(alpha = 0.62f),
                        border = BorderStroke(1.dp, ObsidianOutlineSubtle)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = Alabaster
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = ObsidianVoid.copy(alpha = 0.62f),
                            border = BorderStroke(1.dp, ObsidianOutlineSubtle)
                        ) {
                            IconButton(
                                onClick = { shareMoviePost(context, post.displayTitle, post.postUrl) },
                                modifier = Modifier.testTag("detail_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = stringResource(R.string.action_share),
                                    tint = Alabaster
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (post.isSaved) CinemaGold.copy(alpha = 0.22f) else ObsidianVoid.copy(alpha = 0.62f),
                            border = BorderStroke(
                                1.dp,
                                if (post.isSaved) CinemaGold.copy(alpha = 0.75f) else ObsidianOutlineSubtle
                            )
                        ) {
                            IconButton(
                                onClick = { onToggleSave(post) },
                                modifier = Modifier.testTag("detail_save_button")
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

                // Poster thumbnail + Headline anchored at bottom
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Box(
                        modifier = Modifier
                            .width(112.dp)
                            .aspectRatio(0.68f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(ObsidianElevated)
                            .border(1.5.dp, ObsidianOutlineSubtle, RoundedCornerShape(14.dp))
                    ) {
                        PosterImage(
                            url = post.bestImageUrl,
                            contentDescription = post.displayTitle,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (post.primaryCategory.isNotBlank()) {
                                MetaChip(text = post.primaryCategory.uppercase(), isAccent = true)
                            }
                            if (post.releaseYear.isNotBlank()) {
                                MetaChip(text = post.releaseYear)
                            }
                            if (post.ratingText.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CinemaGold.copy(alpha = 0.16f),
                                    border = BorderStroke(0.5.dp, CinemaGold.copy(alpha = 0.6f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = CinemaGold,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = post.ratingText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = CinemaGold
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = post.displayTitle,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = OswaldFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                lineHeight = 32.sp
                            ),
                            color = Alabaster,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Primary CTAs
        item(key = "detail_ctas") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (post.trailerUrl.isNotBlank()) {
                    Button(
                        onClick = { openUrlInCustomTab(context, post.trailerUrl) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ScreenbukaCrimson,
                            contentColor = Alabaster
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("detail_trailer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_watch_trailer),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                OutlinedButton(
                    onClick = { openUrlInCustomTab(context, post.postUrl) },
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ObsidianElevated,
                        contentColor = Alabaster
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("detail_open_site_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = CinemaGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_open_site),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Synopsis Section
        item(key = "detail_synopsis") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = ObsidianElevated,
                border = BorderStroke(1.dp, ObsidianOutline)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "SYNOPSIS",
                        style = MaterialTheme.typography.labelMedium,
                        color = CinemaGold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = post.synopsis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Alabaster
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // Cast Pills
        if (post.castList.isNotEmpty()) {
            item(key = "detail_cast") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "STARRING CAST",
                        style = MaterialTheme.typography.labelMedium,
                        color = CinemaGold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        post.castList.forEach { member ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ObsidianElevated,
                                border = BorderStroke(1.dp, ObsidianOutline)
                            ) {
                                Text(
                                    text = member,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = SilverMist,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        // Cinema Info Bento Grid
        if (infoItems.isNotEmpty()) {
            item(key = "detail_info_grid") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, ObsidianOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "MOVIE INFORMATION",
                            style = MaterialTheme.typography.labelMedium,
                            color = CinemaGold
                        )
                        infoItems.forEach { (label, value) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MutedSlate,
                                    modifier = Modifier.width(98.dp)
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = Alabaster,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        // Post External Links (if present in the website feed)
        val links = post.downloadLinks
        if (links.isNotEmpty()) {
            item(key = "detail_links") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianElevated,
                    border = BorderStroke(1.dp, ObsidianOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "LINKS FROM POST",
                            style = MaterialTheme.typography.labelMedium,
                            color = CinemaGold
                        )
                        links.forEachIndexed { idx, link ->
                            Button(
                                onClick = { openUrlInCustomTab(context, link.url) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ScreenbukaCrimson.copy(alpha = 0.2f),
                                    contentColor = Alabaster
                                ),
                                border = BorderStroke(1.dp, ScreenbukaCrimson.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("detail_link_$idx")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = CinemaGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = link.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
            }
        }

        // More Like This
        if (relatedPosts.isNotEmpty()) {
            item(key = "detail_related") {
                SectionHeader(title = "More Like This")
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(relatedPosts, key = { "rel_${it.id}" }) { related ->
                        CinemaPosterCard(
                            post = related,
                            onClick = { onOpenRelated(related.id) },
                            width = 128.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaChip(
    text: String,
    isAccent: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(6.dp),
        color = if (isAccent) ScreenbukaCrimson else ObsidianVoid.copy(alpha = 0.72f),
        border = if (isAccent) null else BorderStroke(1.dp, ObsidianOutlineSubtle)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = Alabaster,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
