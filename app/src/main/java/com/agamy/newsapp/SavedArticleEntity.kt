package com.agamy.newsapp

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_articles")
data class SavedArticleEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val summary: String,
    val url: String,
    val imageUrl: String,
    val newsSite: String,
    val publishedAt: String,
    val savedAt: Long
)
