package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.MainUiState
import com.example.ui.components.CategoryPillRow
import com.example.ui.components.CinemaEmptyState
import com.example.ui.components.CinemaPosterCard
import com.example.ui.theme.Alabaster
import com.example.ui.theme.CinemaGold
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.OswaldFontFamily
import com.example.ui.theme.ScreenbukaCrimson
import com.example.ui.theme.SilverMist

@Composable
fun DiscoverScreen(
    state: MainUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onOpenPost: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val results = state.filteredDiscoverPosts

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .statusBarsPadding()
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "DISCOVER",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontFamily = OswaldFontFamily
                    ),
                    color = Alabaster
                )
                Text(
                    text = "${results.size} titles",
                    style = MaterialTheme.typography.labelLarge,
                    color = CinemaGold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Sleek Search Capsule
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(26.dp),
                color = ObsidianElevated,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (state.searchQuery.isNotBlank()) ScreenbukaCrimson.copy(alpha = 0.7f) else ObsidianOutline
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 16.dp, end = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = if (state.searchQuery.isNotBlank()) ScreenbukaCrimson else SilverMist,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (state.searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MutedSlate
                            )
                        }
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = onSearchQueryChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = Alabaster),
                            cursorBrush = SolidColor(ScreenbukaCrimson),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("discover_search_input")
                        )
                    }
                    if (state.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = stringResource(R.string.action_clear_search),
                                tint = SilverMist,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        CategoryPillRow(
            categories = state.availableCategories,
            selectedCategory = state.selectedDiscoverCategory,
            onSelect = onSelectCategory
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (results.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CinemaEmptyState(
                    title = stringResource(R.string.empty_search_title),
                    body = stringResource(R.string.empty_search_body),
                    actionLabel = if (state.searchQuery.isNotBlank() || state.selectedDiscoverCategory != "All") {
                        "Reset Filters"
                    } else {
                        null
                    },
                    onAction = {
                        onSearchQueryChange("")
                        onSelectCategory("All")
                    }
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 112.dp, top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("discover_grid")
            ) {
                items(results, key = { it.id }) { post ->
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
