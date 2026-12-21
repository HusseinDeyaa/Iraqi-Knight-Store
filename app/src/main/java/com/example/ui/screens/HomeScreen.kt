package com.example.ui.screens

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.BlogPost
import com.example.ui.components.BrandCrestAvatar
import com.example.ui.components.FeaturedPostCard
import com.example.ui.components.FeedStatusCard
import com.example.ui.components.OfflineBanner
import com.example.ui.components.PostListCard
import com.example.ui.viewmodel.HomeUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    bookmarkIds: Set<String>,
    onRefresh: () -> Unit,
    onSelectCategory: (String?) -> Unit,
    onPostClick: (BlogPost) -> Unit,
    onBookmarkClick: (BlogPost) -> Unit,
    onLoadMore: () -> Unit,
    onOpenLiveSite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Branded Editorial Top Bar
        Surface(
            color = MaterialTheme.colorScheme.background,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BrandCrestAvatar(sizeDp = 42)
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.meta.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = state.meta.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onOpenLiveSite,
                    modifier = Modifier.testTag("home_live_site_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Language,
                        contentDescription = stringResource(R.string.open_live_site),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier.testTag("home_refresh_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Refresh,
                        contentDescription = stringResource(R.string.refresh),
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter,
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 720.dp)
                        .testTag("home_posts_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    if (state.isOfflineFallback) {
                        item(key = "offline_banner") {
                            OfflineBanner()
                        }
                    }

                    if (state.categories.isNotEmpty()) {
                        item(key = "category_chips") {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                item(key = "cat_all") {
                                    FilterChip(
                                        selected = state.selectedCategory == null,
                                        onClick = { onSelectCategory(null) },
                                        label = {
                                            Text(
                                                text = stringResource(R.string.tab_all),
                                                style = MaterialTheme.typography.labelLarge,
                                            )
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                        modifier = Modifier.testTag("category_chip_all"),
                                    )
                                }
                                items(state.categories, key = { "cat_$it" }) { category ->
                                    FilterChip(
                                        selected = state.selectedCategory == category,
                                        onClick = { onSelectCategory(category) },
                                        label = {
                                            Text(
                                                text = category,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 1,
                                            )
                                        },
                                        shape = RoundedCornerShape(50),
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                                            selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                        ),
                                    )
                                }
                            }
                        }
                    }

                    when {
                        state.isLoading && state.posts.isEmpty() -> {
                            item(key = "loading_state") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(340.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.primary,
                                        strokeWidth = 3.dp,
                                    )
                                }
                            }
                        }

                        state.errorMessage != null && state.posts.isEmpty() -> {
                            item(key = "error_state") {
                                Spacer(modifier = Modifier.height(12.dp))
                                FeedStatusCard(
                                    title = stringResource(R.string.error_network_title),
                                    subtitle = stringResource(R.string.error_network_subtitle),
                                    isError = true,
                                    onRetry = onRefresh,
                                    onOpenLiveSite = onOpenLiveSite,
                                )
                            }
                        }

                        state.posts.isEmpty() -> {
                            item(key = "empty_state") {
                                Spacer(modifier = Modifier.height(12.dp))
                                FeedStatusCard(
                                    title = stringResource(R.string.empty_feed_title),
                                    subtitle = stringResource(R.string.empty_feed_subtitle),
                                    isError = false,
                                    onRetry = onRefresh,
                                    onOpenLiveSite = onOpenLiveSite,
                                )
                            }
                        }

                        else -> {
                            val featured = state.posts.first()
                            val rest = state.posts.drop(1)

                            item(key = "featured_${featured.id}") {
                                FeaturedPostCard(
                                    post = featured,
                                    isBookmarked = featured.id in bookmarkIds,
                                    onClick = { onPostClick(featured) },
                                    onBookmarkClick = { onBookmarkClick(featured) },
                                )
                            }

                            if (rest.isNotEmpty()) {
                                item(key = "recent_header") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = stringResource(R.string.recent_posts),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                        )
                                        Text(
                                            text = stringResource(R.string.posts_count_format, state.meta.totalResults),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }

                                items(rest, key = { it.id }) { post ->
                                    PostListCard(
                                        post = post,
                                        isBookmarked = post.id in bookmarkIds,
                                        onClick = { onPostClick(post) },
                                        onBookmarkClick = { onBookmarkClick(post) },
                                    )
                                }
                            }

                            if (state.hasMore) {
                                item(key = "load_more") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (state.isLoadingMore) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(28.dp),
                                                strokeWidth = 2.5.dp,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        } else {
                                            OutlinedButton(
                                                onClick = onLoadMore,
                                                shape = RoundedCornerShape(50),
                                                modifier = Modifier.testTag("load_more_button"),
                                            ) {
                                                Text(
                                                    text = stringResource(R.string.load_more),
                                                    style = MaterialTheme.typography.labelLarge,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
