package com.agamy.newsapp

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NewsRepository @Inject constructor(
    private val newsApi: NewsApi,
    private val savedArticleDao: SavedArticleDao

) {

    val savedArticles: Flow<List<SavedArticleEntity>> =
        savedArticleDao.getSavedArticles()

    suspend fun getArticles(offset: Int = 0, search: String? = null): ArticlesResponse {
        return newsApi.getArticles(offset = offset, search = search)
    }

    suspend fun toggleSaved(article: Article, isSaved: Boolean) {
        val entity = SavedArticleEntity(
            id = article.id,
            title = article.title,
            summary = article.summary,
            url = article.url,
            imageUrl = article.imageUrl,
            newsSite = article.newsSite,
            publishedAt = article.publishedAt,
            savedAt = System.currentTimeMillis()
        )
        if (isSaved) savedArticleDao.delete(entity)
        else savedArticleDao.insert(entity)
    }
}
