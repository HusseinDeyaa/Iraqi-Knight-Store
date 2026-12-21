package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BlogDao {
    @Query("SELECT * FROM cached_posts ORDER BY publishedIso DESC")
    fun observeCachedPosts(): Flow<List<CachedPostEntity>>

    @Query("SELECT * FROM cached_posts ORDER BY publishedIso DESC")
    suspend fun getCachedPostsOnce(): List<CachedPostEntity>

    @Query("SELECT * FROM cached_posts WHERE id = :id LIMIT 1")
    suspend fun getCachedPostById(id: String): CachedPostEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCachedPosts(posts: List<CachedPostEntity>)

    @Query("DELETE FROM cached_posts")
    suspend fun clearCachedPosts()

    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun observeBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT id FROM bookmarks")
    fun observeBookmarkIds(): Flow<List<String>>

    @Query("SELECT * FROM bookmarks WHERE id = :id LIMIT 1")
    suspend fun getBookmarkById(id: String): BookmarkEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteBookmarkById(id: String)

    @Query("SELECT * FROM cached_pages")
    fun observePages(): Flow<List<CachedPageEntity>>

    @Query("SELECT * FROM cached_pages WHERE id = :id LIMIT 1")
    suspend fun getPageById(id: String): CachedPageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPages(pages: List<CachedPageEntity>)

    @Query("DELETE FROM cached_pages")
    suspend fun clearPages()
}
