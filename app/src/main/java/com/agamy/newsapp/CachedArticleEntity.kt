package com.agamy.newsapp

import androidx.room.Entity

@Entity(
    tableName = "cached_articles",
    primaryKeys = ["searchKey", "id"]
)
data class CachedArticleEntity(
    val searchKey: String,
    val id: Int,
    val title: String,
    val summary: String,
    val url: String,
    val imageUrl: String,
    val newsSite: String,
    val publishedAt: String,
    val position: Int
){
    fun toArticle() = Article(
        id = id,
        title = title,
        summary = summary,
        url = url,
        imageUrl = imageUrl,
        newsSite = newsSite,
        publishedAt = publishedAt
    )
}
fun Article.toCachedEntity(searchKey: String, position: Int) =
    CachedArticleEntity(
        searchKey = searchKey,
        id = id,
        title = title,
        summary = summary,
        url = url,
        imageUrl = imageUrl,
        newsSite = newsSite,
        publishedAt = publishedAt,
        position = position
    )