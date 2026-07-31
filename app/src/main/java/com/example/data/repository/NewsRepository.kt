package com.example.data.repository

import com.example.data.PrepopulatedArticles
import com.example.data.db.NewsDao
import com.example.data.db.NewsArticleEntity
import com.example.data.network.BloggerFetcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class NewsRepository(
    private val newsDao: NewsDao,
    private val fetcher: BloggerFetcher = BloggerFetcher()
) {
    val allArticles: Flow<List<NewsArticleEntity>> = newsDao.getAllArticles()
    val bookmarkedArticles: Flow<List<NewsArticleEntity>> = newsDao.getBookmarkedArticles()

    suspend fun initializeDatabaseIfNeeded() {
        withContext(Dispatchers.IO) {
            val count = newsDao.getArticleCount()
            if (count == 0) {
                newsDao.insertArticles(PrepopulatedArticles.getInitialArticles())
            }
        }
    }

    fun getArticlesByCategory(category: String): Flow<List<NewsArticleEntity>> {
        return if (category == "सभी" || category == "All") {
            newsDao.getAllArticles()
        } else {
            newsDao.getArticlesByCategory(category)
        }
    }

    fun getArticleById(id: String): Flow<NewsArticleEntity?> {
        return newsDao.getArticleById(id)
    }

    fun searchArticles(query: String): Flow<List<NewsArticleEntity>> {
        return newsDao.searchArticles(query)
    }

    suspend fun toggleBookmark(id: String, currentStatus: Boolean) {
        withContext(Dispatchers.IO) {
            newsDao.updateBookmark(id, !currentStatus)
        }
    }

    suspend fun markAsRead(id: String) {
        withContext(Dispatchers.IO) {
            newsDao.markAsRead(id)
        }
    }

    suspend fun refreshNewsFromBlog(): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val remoteArticles = fetcher.fetchBlogPosts("https://janvaanihub.blogspot.com")
                if (remoteArticles.isNotEmpty()) {
                    newsDao.insertArticles(remoteArticles)
                    true
                } else {
                    false
                }
            } catch (e: Exception) {
                false
            }
        }
    }

    suspend fun clearCache() {
        withContext(Dispatchers.IO) {
            newsDao.clearUnbookmarkedCache()
        }
    }
}
