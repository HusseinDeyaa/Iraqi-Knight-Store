package com.example.data.repository

import com.example.data.local.BlogDao
import com.example.data.local.toBookmarkEntity
import com.example.data.local.toCachedEntity
import com.example.data.local.toEntity
import com.example.data.model.BlogFeedResult
import com.example.data.model.BlogPage
import com.example.data.model.BlogPost
import com.example.data.remote.BloggerApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class BlogRepository(
    private val api: BloggerApiService,
    private val dao: BlogDao,
) {
    val cachedPosts: Flow<List<BlogPost>> =
        dao.observeCachedPosts().map { list -> list.map { it.toDomain() } }

    val bookmarks: Flow<List<BlogPost>> =
        dao.observeBookmarks().map { list -> list.map { it.toDomain() } }

    val bookmarkIds: Flow<Set<String>> =
        dao.observeBookmarkIds().map { it.toSet() }

    val cachedPages: Flow<List<BlogPage>> =
        dao.observePages().map { list -> list.map { it.toDomain() } }

    suspend fun fetchFeed(
        startIndex: Int = 1,
        maxResults: Int = 15,
        label: String? = null,
        query: String? = null,
        cacheOnSuccess: Boolean = label.isNullOrBlank() && query.isNullOrBlank(),
    ): Result<BlogFeedResult> {
        return try {
            val result = api.fetchPosts(
                startIndex = startIndex,
                maxResults = maxResults,
                label = label,
                query = query,
            )
            if (cacheOnSuccess) {
                if (startIndex == 1 && result.posts.isNotEmpty()) {
                    dao.clearCachedPosts()
                }
                if (result.posts.isNotEmpty()) {
                    dao.insertCachedPosts(result.posts.map { it.toCachedEntity() })
                }
            }
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getCachedPostsOnce(): List<BlogPost> =
        dao.getCachedPostsOnce().map { it.toDomain() }

    suspend fun refreshPages(): Result<List<BlogPage>> {
        return try {
            val pages = api.fetchPages()
            dao.clearPages()
            if (pages.isNotEmpty()) {
                dao.insertPages(pages.map { it.toEntity() })
            }
            Result.success(pages)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun findPostById(id: String): BlogPost? {
        dao.getBookmarkById(id)?.let { return it.toDomain() }
        dao.getCachedPostById(id)?.let { return it.toDomain() }
        return null
    }

    suspend fun findPageById(id: String): BlogPage? =
        dao.getPageById(id)?.toDomain()

    suspend fun toggleBookmark(post: BlogPost): Boolean {
        val existing = dao.getBookmarkById(post.id)
        return if (existing != null) {
            dao.deleteBookmarkById(post.id)
            false
        } else {
            dao.insertBookmark(post.toBookmarkEntity())
            true
        }
    }

    suspend fun removeBookmark(postId: String) {
        dao.deleteBookmarkById(postId)
    }

    suspend fun clearCache() {
        dao.clearCachedPosts()
        dao.clearPages()
    }
}
