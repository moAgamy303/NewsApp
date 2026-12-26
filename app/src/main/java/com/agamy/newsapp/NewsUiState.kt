package com.agamy.newsapp

sealed interface NewsUiState {
    data object Loading : NewsUiState
    data class Success(
        val articles: List<Article>,
        val isLoadingMore: Boolean = false,
        val hasMore: Boolean = true,
        val loadMoreError: String? = null
    ) : NewsUiState

    data class Error(val message: String) : NewsUiState
}
