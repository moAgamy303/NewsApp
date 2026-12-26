package com.agamy.newsapp

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NewsRepository @Inject constructor(
    private val newsApi: NewsApi,
    private val savedArticleDao: SavedArticleDao,
    private val cachedArticleDao: CachedArticleDao


) {

    val savedArticles: Flow<List<SavedArticleEntity>> =
        savedArticleDao.getSavedArticles()

    suspend fun getArticles(
        offset: Int = 0,
        search: String? = null
    ): ArticlesResponse {
        val response = newsApi.getArticles(
            offset = offset,
            search = search
        )
        if (offset == 0) {
            val searchKey = search ?: "all"
            cachedArticleDao.clear(searchKey)
            cachedArticleDao.insertAll(
                response.results.mapIndexed { index, article ->
                    article.toCachedEntity(searchKey, index)
                }
            )
        }

        return response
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


    suspend fun getCachedArticles(
        search: String?
    ): List<Article> {
        val searchKey = search ?: "all"
        return cachedArticleDao
            .getCachedArticles(searchKey)
            .map { it.toArticle() }
    }
}
