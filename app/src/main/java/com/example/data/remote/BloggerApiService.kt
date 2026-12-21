package com.example.data.remote

import android.net.Uri
import android.text.Html
import com.example.data.model.BLOG_BASE_URL
import com.example.data.model.BlogFeedResult
import com.example.data.model.BlogMeta
import com.example.data.model.BlogPage
import com.example.data.model.BlogPost
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

class BloggerApiService(
    private val baseUrl: String = BLOG_BASE_URL.trimEnd('/'),
) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun fetchPosts(
        startIndex: Int = 1,
        maxResults: Int = 15,
        label: String? = null,
        query: String? = null,
    ): BlogFeedResult = withContext(Dispatchers.IO) {
        val urlBuilder = Uri.parse(baseUrl).buildUpon()
            .appendPath("feeds")
            .appendPath("posts")
            .appendPath("default")

        if (!label.isNullOrBlank()) {
            urlBuilder.appendPath("-").appendPath(label)
        }

        urlBuilder
            .appendQueryParameter("alt", "json")
            .appendQueryParameter("start-index", startIndex.toString())
            .appendQueryParameter("max-results", maxResults.toString())

        if (!query.isNullOrBlank()) {
            urlBuilder.appendQueryParameter("q", query.trim())
        }

        val url = urlBuilder.build().toString()
        val body = executeGet(url)
        parsePostsFeed(body, startIndex, maxResults)
    }

    suspend fun fetchPages(): List<BlogPage> = withContext(Dispatchers.IO) {
        val url = "$baseUrl/feeds/pages/default?alt=json&max-results=25"
        val body = executeGet(url)
        parsePagesFeed(body)
    }

    private fun executeGet(url: String): String {
        val request = Request.Builder()
            .url(url)
            .header("Accept", "application/json")
            .header("User-Agent", "IraqiKnightStoreAndroid/1.0")
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code}")
            }
            return response.body?.string()
                ?: throw IOException("Empty response body")
        }
    }

    private fun parsePostsFeed(
        jsonRaw: String,
        startIndex: Int,
        maxResults: Int,
    ): BlogFeedResult {
        val root = JSONObject(jsonRaw)
        val feed = root.optJSONObject("feed")
            ?: throw IOException("Invalid Blogger feed structure")

        val title = feed.optJSONObject("title")?.optString("\$t").orEmpty()
            .ifBlank { "الفارس العراقي" }
        val subtitle = feed.optJSONObject("subtitle")?.optString("\$t").orEmpty()
            .ifBlank { "متجر ومدونة الفارس العراقي" }
        val totalResults = feed.optJSONObject("openSearch\$totalResults")
            ?.optString("\$t")?.toIntOrNull() ?: 0

        val feedCategories = extractCategories(feed.optJSONArray("category"))
        val entries = feed.optJSONArray("entry") ?: JSONArray()

        val posts = ArrayList<BlogPost>(entries.length())
        for (i in 0 until entries.length()) {
            val entry = entries.optJSONObject(i) ?: continue
            posts.add(parseEntry(entry))
        }

        val hasMore = (startIndex - 1 + posts.size) < totalResults && posts.size >= maxResults

        val meta = BlogMeta(
            title = title,
            subtitle = subtitle,
            url = BLOG_BASE_URL,
            totalResults = max(totalResults, posts.size),
            categories = feedCategories,
        )
        return BlogFeedResult(meta = meta, posts = posts, hasMore = hasMore)
    }

    private fun parseEntry(entry: JSONObject): BlogPost {
        val rawId = entry.optJSONObject("id")?.optString("\$t").orEmpty()
        val id = rawId.substringAfterLast("post-").ifBlank { rawId.hashCode().toString() }
        val title = entry.optJSONObject("title")?.optString("\$t").orEmpty()
            .ifBlank { "بدون عنوان" }

        val contentHtml = entry.optJSONObject("content")?.optString("\$t")
            ?.takeIf { it.isNotBlank() }
            ?: entry.optJSONObject("summary")?.optString("\$t").orEmpty()

        val plainText = stripHtml(contentHtml)
        val snippet = if (plainText.length > 150) {
            plainText.take(150).substringBeforeLast(" ").trim() + "…"
        } else {
            plainText
        }

        val rawThumb = entry.optJSONObject("media\$thumbnail")?.optString("url")
        val imageUrl = upgradeBloggerImageUrl(
            rawThumb?.takeIf { it.isNotBlank() } ?: extractFirstImageUrl(contentHtml)
        )

        val authorName = entry.optJSONArray("author")
            ?.optJSONObject(0)
            ?.optJSONObject("name")
            ?.optString("\$t")
            .orEmpty()
            .ifBlank { "الفارس العراقي" }

        val publishedIso = entry.optJSONObject("published")?.optString("\$t").orEmpty()
        val formattedDate = formatArabicDate(publishedIso)

        val link = extractAlternateLink(entry.optJSONArray("link"))
            .ifBlank { BLOG_BASE_URL }

        val categories = extractCategories(entry.optJSONArray("category"))
        val wordCount = plainText.split(Regex("\\s+")).count { it.isNotBlank() }
        val readingMinutes = max(1, (wordCount + 179) / 180)

        return BlogPost(
            id = id,
            title = title,
            snippet = snippet,
            contentHtml = contentHtml,
            imageUrl = imageUrl,
            authorName = authorName,
            publishedIso = publishedIso,
            formattedDate = formattedDate,
            link = link,
            categories = categories,
            readingMinutes = readingMinutes,
        )
    }

    private fun parsePagesFeed(jsonRaw: String): List<BlogPage> {
        val root = JSONObject(jsonRaw)
        val feed = root.optJSONObject("feed") ?: return emptyList()
        val entries = feed.optJSONArray("entry") ?: return emptyList()

        val pages = ArrayList<BlogPage>(entries.length())
        for (i in 0 until entries.length()) {
            val entry = entries.optJSONObject(i) ?: continue
            val rawId = entry.optJSONObject("id")?.optString("\$t").orEmpty()
            val id = rawId.substringAfterLast("page-").ifBlank { rawId.hashCode().toString() }
            val title = entry.optJSONObject("title")?.optString("\$t").orEmpty()
                .ifBlank { "صفحة" }
            val contentHtml = entry.optJSONObject("content")?.optString("\$t").orEmpty()
            val link = extractAlternateLink(entry.optJSONArray("link"))
                .ifBlank { BLOG_BASE_URL }
            val updatedIso = entry.optJSONObject("updated")?.optString("\$t").orEmpty()
            pages.add(
                BlogPage(
                    id = id,
                    title = title,
                    contentHtml = contentHtml,
                    link = link,
                    updatedIso = updatedIso,
                )
            )
        }
        return pages
    }

    private fun extractCategories(array: JSONArray?): List<String> {
        if (array == null) return emptyList()
        val list = ArrayList<String>(array.length())
        for (i in 0 until array.length()) {
            val term = array.optJSONObject(i)?.optString("term")?.trim().orEmpty()
            if (term.isNotEmpty() && term !in list) {
                list.add(term)
            }
        }
        return list
    }

    private fun extractAlternateLink(links: JSONArray?): String {
        if (links == null) return ""
        for (i in 0 until links.length()) {
            val linkObj = links.optJSONObject(i) ?: continue
            if (linkObj.optString("rel") == "alternate") {
                return linkObj.optString("href").orEmpty()
            }
        }
        return ""
    }

    private fun stripHtml(html: String): String {
        if (html.isBlank()) return ""
        return Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT)
            .toString()
            .replace('\u00A0', ' ')
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun extractFirstImageUrl(html: String): String? {
        val regex = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE)
        return regex.find(html)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() }
    }

    private fun upgradeBloggerImageUrl(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val normalized = if (url.startsWith("//")) "https:$url" else url
        return normalized
            .replace(Regex("""/s\d+(-c)?/"""), "/s1200/")
            .replace(Regex("""/w\d+-h\d+[^/]*/"""), "/s1200/")
            .replace(Regex("""=s\d+(-c)?$"""), "=s1200")
            .replace(Regex("""=w\d+-h\d+[^&]*$"""), "=s1200")
    }

    private fun formatArabicDate(iso: String): String {
        if (iso.isBlank()) return ""
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
            "yyyy-MM-dd'T'HH:mm:ssZ",
        )
        for (pattern in patterns) {
            try {
                val parser = SimpleDateFormat(pattern, Locale.US)
                parser.timeZone = TimeZone.getTimeZone("UTC")
                val date = parser.parse(iso) ?: continue
                val formatter = SimpleDateFormat("d MMMM yyyy", Locale.forLanguageTag("ar"))
                return formatter.format(date)
            } catch (_: Exception) {
                // Try next pattern
            }
        }
        return iso.take(10)
    }
}
