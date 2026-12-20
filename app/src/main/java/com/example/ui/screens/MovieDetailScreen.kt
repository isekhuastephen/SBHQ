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
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.EmeraldGreen
import com.example.ui.theme.IceMist
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SapphireElevated
import com.example.ui.theme.SapphireOutline
import com.example.ui.theme.SapphireOutlineSubtle
import com.example.ui.theme.SkyGlow
import com.example.ui.utils.formatReleaseDate
import com.example.ui.utils.openUrlInCustomTab
import com.example.ui.utils.shareMoviePost

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieDetailScreen(
    post: MoviePost,
    relatedPosts: List<MoviePost>,
    onBack: () -> Unit,
    onWatchTrailer: (MoviePost) -> Unit,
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
            .background(MidnightVoid)
            .navigationBarsPadding()
            .testTag("movie_detail_screen"),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        item(key = "detail_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(424.dp)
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
                                listOf(MidnightVoid.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(265.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    MidnightVoid.copy(alpha = 0.75f),
                                    MidnightVoid
                                )
                            )
                        )
                )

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
                        color = MidnightVoid.copy(alpha = 0.62f),
                        border = BorderStroke(1.dp, SapphireOutlineSubtle)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("detail_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = PureWhite
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = MidnightVoid.copy(alpha = 0.62f),
                            border = BorderStroke(1.dp, SapphireOutlineSubtle)
                        ) {
                            IconButton(
                                onClick = { shareMoviePost(context, post.displayTitle, post.postUrl) },
                                modifier = Modifier.testTag("detail_share_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = stringResource(R.string.action_share),
                                    tint = PureWhite
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = if (post.isSaved) EmeraldGreen.copy(alpha = 0.24f) else MidnightVoid.copy(alpha = 0.62f),
                            border = BorderStroke(
                                1.dp,
                                if (post.isSaved) EmeraldBright else SapphireOutlineSubtle
                            )
                        ) {
                            IconButton(
                                onClick = { onToggleSave(post) },
                                modifier = Modifier.testTag("detail_save_button")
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
                            .background(SapphireElevated)
                            .border(
                                1.5.dp,
                                Brush.verticalGradient(listOf(PureWhite.copy(alpha = 0.5f), ElectricBlue)),
                                RoundedCornerShape(14.dp)
                            )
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
                                    color = EmeraldGreen.copy(alpha = 0.18f),
                                    border = BorderStroke(0.6.dp, EmeraldBright.copy(alpha = 0.65f))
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
                                            modifier = Modifier.size(12.dp)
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

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = post.displayTitle,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontFamily = OswaldFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                lineHeight = 32.sp
                            ),
                            color = PureWhite,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Primary CTAs — Watch Trailer opens right IN-APP with zero redirect!
        item(key = "detail_ctas") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (post.trailerYoutubeId.isNotBlank()) {
                    Button(
                        onClick = { onWatchTrailer(post) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PureWhite,
                            contentColor = MidnightVoid
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("detail_trailer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = ElectricBlue,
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
                    border = BorderStroke(1.dp, SkyGlow.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = ElectricBlue.copy(alpha = 0.16f),
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("detail_open_site_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        tint = EmeraldBright,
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

        item(key = "detail_synopsis") {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(20.dp),
                color = SapphireElevated,
                border = BorderStroke(1.dp, SapphireOutline)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "SYNOPSIS",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldBright
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = post.synopsis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = PureWhite
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (post.castList.isNotEmpty()) {
            item(key = "detail_cast") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "STARRING CAST",
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldBright
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        post.castList.forEach { member ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SapphireElevated,
                                border = BorderStroke(1.dp, SapphireOutline)
                            ) {
                                Text(
                                    text = member,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = IceMist,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        if (infoItems.isNotEmpty()) {
            item(key = "detail_info_grid") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = SapphireElevated,
                    border = BorderStroke(1.dp, SapphireOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "MOVIE INFORMATION",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldBright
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
                                    color = CoolSlate,
                                    modifier = Modifier.width(98.dp)
                                )
                                Text(
                                    text = value,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = PureWhite,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        val links = post.downloadLinks
        if (links.isNotEmpty()) {
            item(key = "detail_links") {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(20.dp),
                    color = SapphireElevated,
                    border = BorderStroke(1.dp, SapphireOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "LINKS FROM POST",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldBright
                        )
                        links.forEachIndexed { idx, link ->
                            Button(
                                onClick = { openUrlInCustomTab(context, link.url) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = EmeraldGreen.copy(alpha = 0.2f),
                                    contentColor = PureWhite
                                ),
                                border = BorderStroke(1.dp, EmeraldBright.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("detail_link_$idx")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = EmeraldBright,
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
        color = if (isAccent) ElectricBlue else MidnightVoid.copy(alpha = 0.72f),
        border = if (isAccent) null else BorderStroke(1.dp, SapphireOutlineSubtle)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
