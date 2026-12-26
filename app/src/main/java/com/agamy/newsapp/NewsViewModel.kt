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
class NewsViewModel @Inject constructor(
    private val newsRepository: NewsRepository,
    private val themeSettingsRepository: ThemeSettingsRepository

) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val uiState: StateFlow<NewsUiState> = _uiState

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing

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

    private var currentSearch: String? = null
    fun selectCategory(category: String) {
        currentSearch = when (category) {
            "Launches" -> "launch"
            "Crewed Missions" -> "astronaut"
            "Science" -> "telescope"
            "Mars" -> "Mars"
            "Deep Space" -> "galaxy"
            else -> null
        }
        loadArticles()
    }


    init {
        loadArticles()
    }

    fun loadArticles() {
        viewModelScope.launch {
            _uiState.value = NewsUiState.Loading
            try {
                val response = newsRepository.getArticles(search = currentSearch)
                _uiState.value = NewsUiState.Success(
                    articles = response.results,
                    hasMore = response.next != null
                )
            } catch (e: Exception) {
                val cached = newsRepository.getCachedArticles(currentSearch)

                _uiState.value = if (cached.isNotEmpty()) {
                    NewsUiState.Success(
                        articles = cached,
                        hasMore = false,
                        loadMoreError = "You are offline. Showing saved news."
                    )
                } else {
                    NewsUiState.Error("Could not load articles")
                }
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
                    offset = current.articles.size,
                    search = currentSearch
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

    fun refreshArticles() {
        if (_isRefreshing.value) return

        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val response = newsRepository.getArticles(
                    search = currentSearch
                )
                _uiState.value = NewsUiState.Success(
                    articles = response.results,
                    hasMore = response.next != null
                )
            } catch (e: Exception) {
                val current = _uiState.value as? NewsUiState.Success
                if (current != null) {
                    _uiState.value = current.copy(
                        loadMoreError = "Could not refresh articles"
                    )
                }
            } finally {
                _isRefreshing.value = false
            }
        }
    }


    val darkMode: StateFlow<Boolean> =
        themeSettingsRepository.darkMode.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            themeSettingsRepository.setDarkMode(enabled)
        }
    }
}