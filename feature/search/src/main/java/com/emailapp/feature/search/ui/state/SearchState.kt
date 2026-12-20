package com.emailapp.feature.search.ui.state

import com.emailapp.core.domain.model.Message
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

sealed interface SearchState {
    data class Idle(
        val recentSearches: List<String> = emptyList()
    ) : SearchState

    data class Loading(
        val message: String = "Searching..."
    ) : SearchState

    data class Results(
        val query: String,
        val results: List<Message> = emptyList(),
        val totalEstimate: Long = 0,
        val tookMs: Long = 0,
        val suggestions: List<String> = emptyList()
    ) : SearchState

    data class Error(
        val message: String,
        val isRecoverable: Boolean = true,
        val retryAction: (() -> Unit)? = null
    ) : SearchState
}

class SearchUiState {
    private val _state = MutableStateFlow<SearchState>(SearchState.Idle())
    val stateFlow = _state.asStateFlow()

    val state: SearchState
        get() = _state.value

    fun updateState(newState: SearchState) {
        _state.value = newState
    }
}