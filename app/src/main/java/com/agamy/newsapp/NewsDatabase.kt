package com.agamy.newsapp

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SavedArticleEntity::class,
        CachedArticleEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NewsDatabase : RoomDatabase() {
    abstract fun savedArticleDao(): SavedArticleDao
    abstract fun cachedArticleDao(): CachedArticleDao

}

