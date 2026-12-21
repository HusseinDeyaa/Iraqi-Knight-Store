package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.BlogMeta
import com.example.data.model.BlogPage
import com.example.data.model.BlogPost
import com.example.data.model.CategoryStat
import com.example.data.model.ThemeMode
import com.example.data.preferences.AppPreferences
import com.example.data.remote.BloggerApiService
import com.example.data.repository.BlogRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val meta: BlogMeta = BlogMeta(),
    val posts: List<BlogPost> = emptyList(),
    val categories: List<String> = emptyList(),
    val selectedCategory: String? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMore: Boolean = false,
    val isOfflineFallback: Boolean = false,
    val errorMessage: String? = null,
)

data class ExploreUiState(
    val query: String = "",
    val selectedCategory: String? = null,
    val results: List<BlogPost> = emptyList(),
    val isSearching: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null,
    val categoryStats: List<CategoryStat> = emptyList(),
)

class BlogViewModel(application: Application) : AndroidViewModel(application) {
    private val preferences = AppPreferences(application)
    private val database = AppDatabase.getInstance(application)
    private val repository = BlogRepository(
        api = BloggerApiService(),
        dao = database.blogDao(),
    )

    private val _homeState = MutableStateFlow(
        HomeUiState(
            meta = BlogMeta(
                title = preferences.blogTitle.value,
                subtitle = preferences.blogSubtitle.value,
            )
        )
    )
    val homeState: StateFlow<HomeUiState> = _homeState.asStateFlow()

    private val _exploreState = MutableStateFlow(ExploreUiState())
    val exploreState: StateFlow<ExploreUiState> = _exploreState.asStateFlow()

    val bookmarks: StateFlow<List<BlogPost>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookmarkIds: StateFlow<Set<String>> = repository.bookmarkIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val pages: StateFlow<List<BlogPage>> = repository.cachedPages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val themeMode: StateFlow<ThemeMode> = preferences.themeMode
    val readerFontScale: StateFlow<Float> = preferences.readerFontScale

    private val _activePost = MutableStateFlow<BlogPost?>(null)
    val activePost: StateFlow<BlogPost?> = _activePost.asStateFlow()

    private val _activePage = MutableStateFlow<BlogPage?>(null)
    val activePage: StateFlow<BlogPage?> = _activePage.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val inMemoryPosts = mutableMapOf<String, BlogPost>()
    private var currentStartIndex = 1
    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            combine(repository.cachedPosts, _homeState) { cached, home ->
                val source = if (home.posts.isNotEmpty()) home.posts else cached
                val counts = linkedMapOf<String, Int>()
                source.forEach { post ->
                    post.categories.forEach { cat ->
                        counts[cat] = (counts[cat] ?: 0) + 1
                    }
                }
                home.categories.forEach { cat ->
                    if (cat !in counts) counts[cat] = 0
                }
                counts.entries
                    .sortedByDescending { it.value }
                    .map { CategoryStat(it.key, it.value) }
            }.collect { stats ->
                _exploreState.update { it.copy(categoryStats = stats) }
            }
        }

        loadInitial()
    }

    private fun loadInitial() {
        viewModelScope.launch {
            val cached = repository.getCachedPostsOnce()
            if (cached.isNotEmpty()) {
                cached.forEach { inMemoryPosts[it.id] = it }
                val cachedCategories = cached.flatMap { it.categories }.distinct()
                _homeState.update {
                    it.copy(
                        posts = cached,
                        categories = (it.categories + cachedCategories).distinct(),
                        isLoading = false,
                    )
                }
            }
            fetchPosts(reset = true, showRefreshIndicator = false)
            repository.refreshPages()
        }
    }

    fun refreshFeed() {
        fetchPosts(reset = true, showRefreshIndicator = true)
        viewModelScope.launch {
            repository.refreshPages()
        }
    }

    fun selectCategory(category: String?) {
        if (_homeState.value.selectedCategory == category) return
        _homeState.update { it.copy(selectedCategory = category) }
        fetchPosts(reset = true, showRefreshIndicator = false)
    }

    fun loadMorePosts() {
        val state = _homeState.value
        if (state.isLoading || state.isLoadingMore || !state.hasMore) return
        fetchPosts(reset = false, showRefreshIndicator = false)
    }

    private fun fetchPosts(reset: Boolean, showRefreshIndicator: Boolean) {
        val selectedCategory = _homeState.value.selectedCategory
        val startIndex = if (reset) 1 else currentStartIndex

        _homeState.update {
            it.copy(
                isLoading = reset && it.posts.isEmpty() && !showRefreshIndicator,
                isRefreshing = showRefreshIndicator,
                isLoadingMore = !reset,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            val result = repository.fetchFeed(
                startIndex = startIndex,
                maxResults = PAGE_SIZE,
                label = selectedCategory,
            )
            result.onSuccess { feed ->
                feed.posts.forEach { inMemoryPosts[it.id] = it }
                preferences.saveBlogMeta(feed.meta.title, feed.meta.subtitle)

                val mergedPosts = if (reset) {
                    feed.posts
                } else {
                    (_homeState.value.posts + feed.posts).distinctBy { it.id }
                }
                val discoveredCategories = (
                    feed.meta.categories +
                        _homeState.value.categories +
                        mergedPosts.flatMap { it.categories }
                    ).distinct()

                currentStartIndex = startIndex + feed.posts.size

                _homeState.update {
                    it.copy(
                        meta = feed.meta,
                        posts = mergedPosts,
                        categories = discoveredCategories,
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        hasMore = feed.hasMore,
                        isOfflineFallback = false,
                        errorMessage = null,
                    )
                }
            }.onFailure { err ->
                val fallbackCached = if (reset) {
                    repository.getCachedPostsOnce().let { list ->
                        if (selectedCategory.isNullOrBlank()) list
                        else list.filter { selectedCategory in it.categories }
                    }
                } else {
                    _homeState.value.posts
                }

                fallbackCached.forEach { inMemoryPosts[it.id] = it }

                _homeState.update {
                    it.copy(
                        posts = fallbackCached,
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        isOfflineFallback = fallbackCached.isNotEmpty(),
                        errorMessage = if (fallbackCached.isEmpty()) {
                            err.localizedMessage ?: "خطأ في الاتصال بالمدونة"
                        } else {
                            null
                        },
                    )
                }
            }
        }
    }

    fun updateSearchQuery(query: String) {
        _exploreState.update { it.copy(query = query, errorMessage = null) }
        if (query.isBlank() && _exploreState.value.selectedCategory == null) {
            searchJob?.cancel()
            _exploreState.update {
                it.copy(results = emptyList(), isSearching = false, hasSearched = false)
            }
        }
    }

    fun executeSearch(queryOverride: String? = null, categoryOverride: String? = null) {
        val targetQuery = (queryOverride ?: _exploreState.value.query).trim()
        val targetCategory = categoryOverride ?: _exploreState.value.selectedCategory
        if (targetQuery.isBlank() && targetCategory.isNullOrBlank()) {
            _exploreState.update {
                it.copy(results = emptyList(), isSearching = false, hasSearched = false)
            }
            return
        }

        _exploreState.update {
            it.copy(
                query = targetQuery,
                selectedCategory = targetCategory,
                isSearching = true,
                hasSearched = true,
                errorMessage = null,
            )
        }

        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            val result = repository.fetchFeed(
                startIndex = 1,
                maxResults = 25,
                label = targetCategory,
                query = targetQuery.ifBlank { null },
                cacheOnSuccess = false,
            )
            result.onSuccess { feed ->
                feed.posts.forEach { inMemoryPosts[it.id] = it }
                _exploreState.update {
                    it.copy(
                        results = feed.posts,
                        isSearching = false,
                        errorMessage = null,
                    )
                }
            }.onFailure {
                val localMatches = repository.getCachedPostsOnce().filter { post ->
                    val matchesCategory = targetCategory.isNullOrBlank() || targetCategory in post.categories
                    val matchesQuery = targetQuery.isBlank() ||
                        post.title.contains(targetQuery, ignoreCase = true) ||
                        post.snippet.contains(targetQuery, ignoreCase = true)
                    matchesCategory && matchesQuery
                }
                _exploreState.update {
                    it.copy(
                        results = localMatches,
                        isSearching = false,
                        errorMessage = if (localMatches.isEmpty()) "تعذر البحث حالياً" else null,
                    )
                }
            }
        }
    }

    fun clearExploreFilter() {
        searchJob?.cancel()
        _exploreState.update {
            it.copy(
                query = "",
                selectedCategory = null,
                results = emptyList(),
                isSearching = false,
                hasSearched = false,
                errorMessage = null,
            )
        }
    }

    fun openPost(postId: String) {
        inMemoryPosts[postId]?.let {
            _activePost.value = it
            return
        }
        viewModelScope.launch {
            _activePost.value = repository.findPostById(postId)
        }
    }

    fun openPage(pageId: String) {
        pages.value.firstOrNull { it.id == pageId }?.let {
            _activePage.value = it
            return
        }
        viewModelScope.launch {
            _activePage.value = repository.findPageById(pageId)
        }
    }

    fun toggleBookmark(post: BlogPost) {
        viewModelScope.launch {
            val saved = repository.toggleBookmark(post)
            inMemoryPosts[post.id] = post
            _snackbarMessage.value = if (saved) {
                "تم الحفظ في المحفوظات"
            } else {
                "تمت الإزالة من المحفوظات"
            }
        }
    }

    fun removeBookmark(postId: String) {
        viewModelScope.launch {
            repository.removeBookmark(postId)
            _snackbarMessage.value = "تمت الإزالة من المحفوظات"
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        preferences.setThemeMode(mode)
    }

    fun setReaderFontScale(scale: Float) {
        preferences.setReaderFontScale(scale)
    }

    fun clearCache() {
        viewModelScope.launch {
            repository.clearCache()
            _snackbarMessage.value = "تم مسح الذاكرة المؤقتة بنجاح"
            fetchPosts(reset = true, showRefreshIndicator = true)
            repository.refreshPages()
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    private companion object {
        const val PAGE_SIZE = 15
    }
}
