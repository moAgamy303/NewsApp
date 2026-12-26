package com.agamy.newsapp

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class NewsViewModel @Inject constructor(private val newsRepository: NewsRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)
    val uiState: StateFlow<NewsUiState> = _uiState


    init {
        loadArticles()
    }

    fun loadArticles() {
        viewModelScope.launch {
            _uiState.value = NewsUiState.Loading
            try {
                val response = newsRepository.getArticles()
                _uiState.value = NewsUiState.Success(response)
            } catch (e: Exception) {
                Log.e("NewsViewModel", "Failed to load articles", e)
                _uiState.value = NewsUiState.Error("Could not load news. Check your connection.")
            }
        }
    }
}