package com.agamy.newsapp

import com.google.gson.annotations.SerializedName

data class Article(
    val id: Int,
    val title: String,
    val summary: String,
    val url: String,

    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("news_site") val newsSite: String,
    @SerializedName("published_at") val publishedAt: String
)
