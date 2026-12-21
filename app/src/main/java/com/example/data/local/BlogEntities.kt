package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.BlogPage
import com.example.data.model.BlogPost

private const val CATEGORY_DELIMITER = "|||"

@Entity(tableName = "cached_posts")
data class CachedPostEntity(
    @PrimaryKey val id: String,
    val title: String,
    val snippet: String,
    val contentHtml: String,
    val imageUrl: String?,
    val authorName: String,
    val publishedIso: String,
    val formattedDate: String,
    val link: String,
    val categoriesJoined: String,
    val readingMinutes: Int,
    val cachedAt: Long,
) {
    fun toDomain(): BlogPost = BlogPost(
        id = id,
        title = title,
        snippet = snippet,
        contentHtml = contentHtml,
        imageUrl = imageUrl,
        authorName = authorName,
        publishedIso = publishedIso,
        formattedDate = formattedDate,
        link = link,
        categories = categoriesJoined.split(CATEGORY_DELIMITER).filter { it.isNotBlank() },
        readingMinutes = readingMinutes,
    )
}

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val title: String,
    val snippet: String,
    val contentHtml: String,
    val imageUrl: String?,
    val authorName: String,
    val publishedIso: String,
    val formattedDate: String,
    val link: String,
    val categoriesJoined: String,
    val readingMinutes: Int,
    val savedAt: Long,
) {
    fun toDomain(): BlogPost = BlogPost(
        id = id,
        title = title,
        snippet = snippet,
        contentHtml = contentHtml,
        imageUrl = imageUrl,
        authorName = authorName,
        publishedIso = publishedIso,
        formattedDate = formattedDate,
        link = link,
        categories = categoriesJoined.split(CATEGORY_DELIMITER).filter { it.isNotBlank() },
        readingMinutes = readingMinutes,
    )
}

@Entity(tableName = "cached_pages")
data class CachedPageEntity(
    @PrimaryKey val id: String,
    val title: String,
    val contentHtml: String,
    val link: String,
    val updatedIso: String,
) {
    fun toDomain(): BlogPage = BlogPage(
        id = id,
        title = title,
        contentHtml = contentHtml,
        link = link,
        updatedIso = updatedIso,
    )
}

fun BlogPost.toCachedEntity(now: Long = System.currentTimeMillis()): CachedPostEntity =
    CachedPostEntity(
        id = id,
        title = title,
        snippet = snippet,
        contentHtml = contentHtml,
        imageUrl = imageUrl,
        authorName = authorName,
        publishedIso = publishedIso,
        formattedDate = formattedDate,
        link = link,
        categoriesJoined = categories.joinToString(CATEGORY_DELIMITER),
        readingMinutes = readingMinutes,
        cachedAt = now,
    )

fun BlogPost.toBookmarkEntity(now: Long = System.currentTimeMillis()): BookmarkEntity =
    BookmarkEntity(
        id = id,
        title = title,
        snippet = snippet,
        contentHtml = contentHtml,
        imageUrl = imageUrl,
        authorName = authorName,
        publishedIso = publishedIso,
        formattedDate = formattedDate,
        link = link,
        categoriesJoined = categories.joinToString(CATEGORY_DELIMITER),
        readingMinutes = readingMinutes,
        savedAt = now,
    )

fun BlogPage.toEntity(): CachedPageEntity = CachedPageEntity(
    id = id,
    title = title,
    contentHtml = contentHtml,
    link = link,
    updatedIso = updatedIso,
)
