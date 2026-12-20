package com.emailapp.feature.thread.ui.state

import com.emailapp.core.domain.model.Attachment
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.model.Thread

// ===== Thread State =====

sealed interface ThreadState {
    data class Loading(
        val isInitialLoad: Boolean = true,
        val message: String = "Loading conversation..."
    ) : ThreadState

    data class Content(
        val thread: Thread,
        val messages: List<Message> = emptyList(),
        val attachments: List<Attachment> = emptyList(),
        val isLoadingMore: Boolean = false,
        val error: String? = null
    ) : ThreadState

    data class Error(
        val message: String,
        val isRecoverable: Boolean = true,
        val retryAction: (() -> Unit)? = null
    ) : ThreadState
}

// ===== UI State Holder =====

class ThreadUiState {
    private val _state = kotlinx.coroutines.flow.MutableStateFlow<ThreadState>(ThreadState.Loading())
    val stateFlow = _state.asStateFlow()

    val state: ThreadState
        get() = _state.value

    fun updateState(newState: ThreadState) {
        _state.value = newState
    }

    fun updateContent(block: (ThreadState.Content) -> ThreadState.Content) {
        val current = _state.value as? ThreadState.Content ?: return
        _state.value = block(current)
    }
}