package com.emailapp.feature.search.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.usecase.SearchUseCases
import com.emailapp.feature.search.ui.state.SearchState
import com.emailapp.feature.search.ui.state.SearchUiState
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val searchUseCases: SearchUseCases
) : ViewModel() {

    private val _uiState = SearchUiState()
    val uiState = _uiState.stateFlow

    fun search(query: String) {
        if (query.trim().isEmpty()) {
            _uiState.updateState(SearchState.Idle(recentSearches = searchUseCases.recentSearchesFlow.first() ?: emptyList()))
            return
        }

        _uiState.updateState(SearchState.Loading())

        viewModelScope.launch {
            val result = searchUseCases.search(
                query = query,
                accountId = null,
                folderId = null,
                limit = 50,
                offset = 0
            )

            result.onSuccess { searchResult ->
                searchUseCases.addRecentSearch(query)
                _uiState.updateState(SearchState.Results(
                    query = query,
                    results = searchResult.messages,
                    totalEstimate = searchResult.totalEstimate,
                    tookMs = searchResult.tookMs,
                    suggestions = searchResult.suggestions
                ))
            }.onFailure { error ->
                _uiState.updateState(SearchState.Error(
                    message = error.message
                ))
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            searchUseCases.clearRecentSearches()
        }
    }
}