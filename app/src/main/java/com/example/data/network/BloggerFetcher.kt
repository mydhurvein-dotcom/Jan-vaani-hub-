package com.example.data.network

import android.util.Log
import com.example.data.db.NewsArticleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class BloggerFetcher {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    suspend fun fetchBlogPosts(blogUrl: String = "https://janvaanihub.blogspot.com"): List<NewsArticleEntity> {
        return withContext(Dispatchers.IO) {
            val feedUrl = "$blogUrl/feeds/posts/default?alt=json"
            val request = Request.Builder()
                .url(feedUrl)
                .header("User-Agent", "JanVaaniHubAndroidApp/1.0")
                .build()

            try {
                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    Log.e("BloggerFetcher", "HTTP error code: ${response.code}")
                    return@withContext emptyList()
                }

                val jsonString = response.body?.string() ?: return@withContext emptyList()
                parseBloggerJson(jsonString, blogUrl)
            } catch (e: Exception) {
                Log.e("BloggerFetcher", "Error fetching RSS/JSON feed from $feedUrl", e)
                emptyList()
            }
        }
    }

    private fun parseBloggerJson(jsonString: String, defaultBlogUrl: String): List<NewsArticleEntity> {
        val articles = mutableListOf<NewsArticleEntity>()
        try {
            val root = JSONObject(jsonString)
            val feed = root.optJSONObject("feed") ?: return emptyList()
            val entries = feed.optJSONArray("entry") ?: return emptyList()

            for (i in 0 until entries.length()) {
                val entry = entries.optJSONObject(i) ?: continue

                // ID
                val rawId = entry.optJSONObject("id")?.optString("\$t") ?: "post_$i"
                val cleanId = rawId.substringAfterLast("post-").takeIf { it.isNotEmpty() } ?: "jv_remote_$i"

                // Title
                val title = entry.optJSONObject("title")?.optString("\$t") ?: "क्षेत्रीय अपडेट"

                // Content / Summary
                val contentObj = entry.optJSONObject("content") ?: entry.optJSONObject("summary")
                val contentHtml = contentObj?.optString("\$t") ?: "विस्तृत विवरण जानने के लिए ब्लॉक पोस्ट देखें।"
                
                // Strip HTML tags for concise summary
                val summary = contentHtml
                    .replace(Regex("<[^>]*>"), " ")
                    .replace(Regex("\\s+"), " ")
                    .trim()
                    .take(180) + "..."

                // Author
                val authorsArray = entry.optJSONArray("author")
                val authorName = if (authorsArray != null && authorsArray.length() > 0) {
                    authorsArray.optJSONObject(0)?.optJSONObject("name")?.optString("\$t") ?: "Jan Vaani Team"
                } else "Jan Vaani Team"

                // Date
                val publishedRaw = entry.optJSONObject("published")?.optString("\$t") ?: ""
                val displayDate = formatPublishedDate(publishedRaw)

                // Category
                val categoryArray = entry.optJSONArray("category")
                val category = if (categoryArray != null && categoryArray.length() > 0) {
                    categoryArray.optJSONObject(0)?.optString("term") ?: "क्षेत्रीय समाचार"
                } else "क्षेत्रीय समाचार"

                // Article Web Link
                var articleUrl = defaultBlogUrl
                val links = entry.optJSONArray("link")
                var thumbnailFromLinks = ""
                if (links != null) {
                    for (j in 0 until links.length()) {
                        val linkObj = links.optJSONObject(j) ?: continue
                        val rel = linkObj.optString("rel")
                        if (rel == "alternate") {
                            articleUrl = linkObj.optString("href", defaultBlogUrl)
                        } else if (rel == "media\$thumbnail" || linkObj.optString("type").startsWith("image/")) {
                            thumbnailFromLinks = linkObj.optString("href")
                        }
                    }
                }

                // Extract image URL from content if thumbnail not found
                val imageUrl = when {
                    thumbnailFromLinks.isNotEmpty() -> thumbnailFromLinks.replace("s72-c", "s640")
                    contentHtml.contains("<img") -> {
                        val imgRegex = Regex("""src=["']([^"']+)["']""")
                        imgRegex.find(contentHtml)?.groupValues?.get(1) ?: ""
                    }
                    else -> ""
                }

                articles.add(
                    NewsArticleEntity(
                        id = cleanId,
                        title = title,
                        summary = summary,
                        contentHtml = contentHtml,
                        author = authorName,
                        publishedDate = displayDate,
                        timestamp = System.currentTimeMillis() - (i * 3600000L),
                        category = category,
                        imageUrl = imageUrl,
                        sourceUrl = articleUrl,
                        isBookmarked = false,
                        isRead = false,
                        isBreaking = i == 0
                    )
                )
            }
        } catch (e: Exception) {
            Log.e("BloggerFetcher", "Error parsing Blogger JSON", e)
        }
        return articles
    }

    private fun formatPublishedDate(rawDate: String): String {
        return try {
            if (rawDate.length >= 10) {
                val parts = rawDate.substring(0, 10).split("-")
                if (parts.size == 3) {
                    val year = parts[0]
                    val month = parts[1]
                    val day = parts[2]
                    "$day/$month/$year"
                } else rawDate.substring(0, 10)
            } else "हाल ही में"
        } catch (e: Exception) {
            "हाल ही में"
        }
    }
}
