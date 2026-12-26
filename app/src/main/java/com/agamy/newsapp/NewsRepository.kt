package com.agamy.newsapp

import javax.inject.Inject

class NewsRepository @Inject constructor(
    private val newsApi: NewsApi
) {
    suspend fun getArticles(): List<Article> {
        return newsApi.getArticles().results
    }
}
