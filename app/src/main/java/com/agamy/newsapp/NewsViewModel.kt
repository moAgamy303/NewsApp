package com.agamy.newsapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class NewsViewModel : ViewModel() {

    private val _articles = MutableStateFlow<List<Article>>(emptyList())
    val articles: StateFlow<List<Article>> = _articles


    init {
        loadArticles()
    }

    fun loadArticles() {
        viewModelScope.launch {
            try {

                val response = RetrofitClient.newsApi.getArticles()
                _articles.value = response.results
            } catch (e: Exception) {
                android.util.Log.e("NewsViewModel", "Error loading articles", e)
            }
        }
    }
}