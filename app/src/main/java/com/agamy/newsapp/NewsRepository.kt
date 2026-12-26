package com.agamy.newsapp

import javax.inject.Inject

class NewsRepository @Inject constructor(
    private val newsApi: NewsApi
) {
    suspend fun getArticles(offset : Int = 0): ArticlesResponse {
        return newsApi.getArticles(offset = offset)
    }
}
