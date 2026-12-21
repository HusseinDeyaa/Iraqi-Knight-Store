package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.ThemeMode
import com.example.ui.navigation.Routes
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LiveSiteScreen
import com.example.ui.screens.MoreScreen
import com.example.ui.screens.PageDetailScreen
import com.example.ui.screens.PostDetailScreen
import com.example.ui.theme.IraqiKnightTheme
import com.example.ui.viewmodel.BlogViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: BlogViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            val darkTheme = when (themeMode) {
                ThemeMode.DARK -> true
                ThemeMode.LIGHT -> false
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
            }

            IraqiKnightTheme(darkTheme = darkTheme) {
                IraqiKnightApp(viewModel = viewModel)
            }
        }
    }
}

private data class NavTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val TopTabs = listOf(
    NavTab(
        route = Routes.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home",
    ),
    NavTab(
        route = Routes.EXPLORE,
        labelRes = R.string.nav_explore,
        selectedIcon = Icons.Rounded.Explore,
        unselectedIcon = Icons.Outlined.Explore,
        testTag = "nav_tab_explore",
    ),
    NavTab(
        route = Routes.BOOKMARKS,
        labelRes = R.string.nav_bookmarks,
        selectedIcon = Icons.Rounded.Bookmark,
        unselectedIcon = Icons.Outlined.BookmarkBorder,
        testTag = "nav_tab_bookmarks",
    ),
    NavTab(
        route = Routes.MORE,
        labelRes = R.string.nav_more,
        selectedIcon = Icons.Rounded.Menu,
        unselectedIcon = Icons.Outlined.Menu,
        testTag = "nav_tab_more",
    ),
)

@Composable
private fun IraqiKnightApp(viewModel: BlogViewModel) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showChrome = TopTabs.any { it.route == currentRoute }

    val homeState by viewModel.homeState.collectAsStateWithLifecycle()
    val exploreState by viewModel.exploreState.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val bookmarkIds by viewModel.bookmarkIds.collectAsStateWithLifecycle()
    val pages by viewModel.pages.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val fontScale by viewModel.readerFontScale.collectAsStateWithLifecycle()
    val activePost by viewModel.activePost.collectAsStateWithLifecycle()
    val activePage by viewModel.activePage.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.consumeSnackbar()
    }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showChrome && !useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 2.dp,
                    ) {
                        TopTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (showChrome && useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
                    ) {
                        TopTabs.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes),
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(tab.labelRes),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                    )
                                },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                state = homeState,
                                bookmarkIds = bookmarkIds,
                                onRefresh = viewModel::refreshFeed,
                                onSelectCategory = viewModel::selectCategory,
                                onPostClick = { post ->
                                    viewModel.openPost(post.id)
                                    navController.navigate(Routes.postDetail(post.id))
                                },
                                onBookmarkClick = viewModel::toggleBookmark,
                                onLoadMore = viewModel::loadMorePosts,
                                onOpenLiveSite = { navController.navigate(Routes.LIVE_SITE) },
                            )
                        }

                        composable(Routes.EXPLORE) {
                            ExploreScreen(
                                state = exploreState,
                                bookmarkIds = bookmarkIds,
                                onQueryChange = viewModel::updateSearchQuery,
                                onSearch = { viewModel.executeSearch() },
                                onSelectCategory = { cat -> viewModel.executeSearch(categoryOverride = cat) },
                                onClearFilter = viewModel::clearExploreFilter,
                                onPostClick = { post ->
                                    viewModel.openPost(post.id)
                                    navController.navigate(Routes.postDetail(post.id))
                                },
                                onBookmarkClick = viewModel::toggleBookmark,
                            )
                        }

                        composable(Routes.BOOKMARKS) {
                            BookmarksScreen(
                                bookmarks = bookmarks,
                                onPostClick = { post ->
                                    viewModel.openPost(post.id)
                                    navController.navigate(Routes.postDetail(post.id))
                                },
                                onRemoveBookmark = viewModel::removeBookmark,
                            )
                        }

                        composable(Routes.MORE) {
                            MoreScreen(
                                meta = homeState.meta,
                                pages = pages,
                                themeMode = themeMode,
                                fontScale = fontScale,
                                onOpenLiveSite = { navController.navigate(Routes.LIVE_SITE) },
                                onOpenPage = { page ->
                                    viewModel.openPage(page.id)
                                    navController.navigate(Routes.pageDetail(page.id))
                                },
                                onThemeModeChange = viewModel::setThemeMode,
                                onFontScaleChange = viewModel::setReaderFontScale,
                                onClearCache = viewModel::clearCache,
                            )
                        }

                        composable(
                            route = Routes.POST_DETAIL,
                            arguments = listOf(navArgument("postId") { type = NavType.StringType }),
                        ) { entry ->
                            val postId = entry.arguments?.getString("postId")
                            LaunchedEffect(postId) {
                                if (!postId.isNullOrBlank()) viewModel.openPost(postId)
                            }
                            val currentPost = activePost?.takeIf { it.id == postId } ?: activePost
                            PostDetailScreen(
                                post = currentPost,
                                isBookmarked = currentPost != null && currentPost.id in bookmarkIds,
                                fontScale = fontScale,
                                onBack = { navController.popBackStack() },
                                onToggleBookmark = viewModel::toggleBookmark,
                                onFontScaleChange = viewModel::setReaderFontScale,
                            )
                        }

                        composable(
                            route = Routes.PAGE_DETAIL,
                            arguments = listOf(navArgument("pageId") { type = NavType.StringType }),
                        ) { entry ->
                            val pageId = entry.arguments?.getString("pageId")
                            LaunchedEffect(pageId) {
                                if (!pageId.isNullOrBlank()) viewModel.openPage(pageId)
                            }
                            PageDetailScreen(
                                page = activePage,
                                fontScale = fontScale,
                                onBack = { navController.popBackStack() },
                            )
                        }

                        composable(Routes.LIVE_SITE) {
                            LiveSiteScreen(
                                onBack = { navController.popBackStack() },
                            )
                        }
                    }
                }
            }
        }
    }
}
