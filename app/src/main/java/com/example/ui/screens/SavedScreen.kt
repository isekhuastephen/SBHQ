package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MoviePost
import com.example.ui.components.CinemaEmptyState
import com.example.ui.components.CinemaPosterCard
import com.example.ui.theme.CoolSlate
import com.example.ui.theme.EmeraldBright
import com.example.ui.theme.MidnightVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.PureWhite

@Composable
fun SavedScreen(
    savedPosts: List<MoviePost>,
    onOpenPost: (String) -> Unit,
    onExploreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MidnightVoid)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "MY WATCHLIST",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = OswaldFontFamily
                    ),
                    color = PureWhite
                )
                if (savedPosts.isNotEmpty()) {
                    Text(
                        text = "${savedPosts.size} saved",
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldBright,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Your personal queue saved offline on this device",
                style = MaterialTheme.typography.bodyMedium,
                color = CoolSlate
            )
        }

        if (savedPosts.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CinemaEmptyState(
                    title = stringResource(R.string.empty_saved_title),
                    body = stringResource(R.string.empty_saved_body),
                    actionLabel = "Browse Movies",
                    onAction = onExploreClick
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 116.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("saved_grid")
            ) {
                items(savedPosts, key = { it.id }) { post ->
                    CinemaPosterCard(
                        post = post,
                        onClick = { onOpenPost(post.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
