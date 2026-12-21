package com.example.data.model

data class BlogMeta(
    val title: String = "الفارس العراقي",
    val subtitle: String = "متجر ومدونة الفارس العراقي",
    val url: String = BLOG_BASE_URL,
    val totalResults: Int = 0,
    val categories: List<String> = emptyList(),
)

data class BlogPost(
    val id: String,
    val title: String,
    val snippet: String,
    val contentHtml: String,
    val imageUrl: String?,
    val authorName: String,
    val publishedIso: String,
    val formattedDate: String,
    val link: String,
    val categories: List<String>,
    val readingMinutes: Int,
)

data class BlogPage(
    val id: String,
    val title: String,
    val contentHtml: String,
    val link: String,
    val updatedIso: String,
)

data class CategoryStat(
    val name: String,
    val count: Int,
)

data class BlogFeedResult(
    val meta: BlogMeta,
    val posts: List<BlogPost>,
    val hasMore: Boolean,
)

enum class ThemeMode(val key: String) {
    SYSTEM("system"),
    DARK("dark"),
    LIGHT("light");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

const val BLOG_BASE_URL = "https://iraqiknightstore.blogspot.com/"
