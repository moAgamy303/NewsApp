package com.agamy.newsapp

import retrofit2.http.GET

interface NewsApi {

  @GET("articles/")
  suspend fun getArticles(): ArticlesResponse

}