package com.agamy.newsapp

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(private val newsRepository: NewsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val uiState: StateFlow<NewsUiState> = _uiState

    val savedArticles: StateFlow<List<SavedArticleEntity>> =
        newsRepository.savedArticles.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun toggleSaved(article: Article, isSaved: Boolean) {
        viewModelScope.launch {
            newsRepository.toggleSaved(article, isSaved)
        }
    }


    init {
        loadArticles()
    }

    fun loadArticles() {
        viewModelScope.launch {
            _uiState.value = NewsUiState.Loading
            try {
                val response = newsRepository.getArticles()
                _uiState.value = NewsUiState.Success(
                    articles = response.results,
                    hasMore = response.next != null
                )
            } catch (e: Exception) {
                Log.e("NewsViewModel", "Failed to load articles", e)
                _uiState.value = NewsUiState.Error(
                    "Could not load news. Check your connection."
                )
            }
        }
    }

    fun loadMoreArticles() {
        val current = _uiState.value as? NewsUiState.Success ?: return
        if (current.isLoadingMore || !current.hasMore) return

        viewModelScope.launch {
            _uiState.value = current.copy(
                isLoadingMore = true,
                loadMoreError = null
            )
            try {
                val response = newsRepository.getArticles(
                    offset = current.articles.size
                )
                val merged = (current.articles + response.results)
                    .distinctBy { it.id }

                _uiState.value = NewsUiState.Success(
                    articles = merged,
                    hasMore = response.next != null
                )
            } catch (e: Exception) {
                Log.e("NewsViewModel", "Failed to load more articles", e)
                _uiState.value = current.copy(
                    isLoadingMore = false,
                    loadMoreError = "Could not load more news."
                )
            }
        }
    }
}