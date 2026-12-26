package com.agamy.newsapp

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideNewsApi(): NewsApi{
        return RetrofitClient.newsApi
    }

    @Provides
    @Singleton
    fun provideNewsDatabase(
        @ApplicationContext context: Context
    ): NewsDatabase {
        return Room.databaseBuilder(
            context,
            NewsDatabase::class.java,
            "news_database"
        ).addMigrations(MIGRATION_1_2).build()
    }

    @Provides
    fun provideSavedArticleDao(
        database: NewsDatabase
    ): SavedArticleDao = database.savedArticleDao()


    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
            CREATE TABLE IF NOT EXISTS cached_articles (
                searchKey TEXT NOT NULL,
                id INTEGER NOT NULL,
                title TEXT NOT NULL,
                summary TEXT NOT NULL,
                url TEXT NOT NULL,
                imageUrl TEXT NOT NULL,
                newsSite TEXT NOT NULL,
                publishedAt TEXT NOT NULL,
                position INTEGER NOT NULL,
                PRIMARY KEY(searchKey, id)
            )
            """.trimIndent()
            )
        }
    }

    @Provides
    @Singleton
    fun provideCachedArticleDao(
        database: NewsDatabase
    ): CachedArticleDao = database.cachedArticleDao()


    @Provides
    @Singleton
    fun provideThemeSettingsRepository(
        repository: DataStoreThemeSettingsRepository
    ): ThemeSettingsRepository = repository
}