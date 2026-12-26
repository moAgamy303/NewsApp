package com.agamy.newsapp

import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {

  @GET("articles/")
  suspend fun getArticles(
    @Query("limit") limit: Int = 10,
    @Query("offset") offset: Int = 0,
    @Query("search") search: String? = null
  ): ArticlesResponse

}