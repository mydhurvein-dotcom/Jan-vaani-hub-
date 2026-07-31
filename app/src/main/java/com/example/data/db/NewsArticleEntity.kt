package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "news_articles")
data class NewsArticleEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val summary: String,
    val contentHtml: String,
    val author: String = "Jan Vaani Team",
    val publishedDate: String,
    val timestamp: Long = System.currentTimeMillis(),
    val category: String = "क्षेत्रीय समाचार",
    val imageUrl: String = "",
    val sourceUrl: String = "https://janvaanihub.blogspot.com",
    val isBookmarked: Boolean = false,
    val isRead: Boolean = false,
    val isBreaking: Boolean = false
)
