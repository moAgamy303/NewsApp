package com.agamy.newsapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface CachedArticleDao {

    @Query(
        "SELECT * FROM cached_articles " +
                "WHERE searchKey = :searchKey ORDER BY position ASC"
    )
    suspend fun getCachedArticles(
        searchKey: String
    ): List<CachedArticleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(articles: List<CachedArticleEntity>)

    @Query("DELETE FROM cached_articles WHERE searchKey = :searchKey")
    suspend fun clear(searchKey: String)
}