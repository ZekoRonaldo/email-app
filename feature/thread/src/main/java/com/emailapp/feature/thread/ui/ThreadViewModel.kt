package com.emailapp.feature.thread.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emailapp.core.domain.usecase.MessageUseCases
import com.emailapp.core.domain.usecase.ThreadUseCases
import com.emailapp.feature.thread.ui.state.ThreadState
import com.emailapp.feature.thread.ui.state.ThreadUiState
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class ThreadViewModel @Inject constructor(
    private val threadUseCases: ThreadUseCases,
    private val messageUseCases: MessageUseCases
) : ViewModel() {

    private val _uiState = ThreadUiState()
    val uiState = _uiState.stateFlow

    private var currentThreadId: String? = null

    fun loadThread(threadId: String) {
        currentThreadId = threadId
        _uiState.updateState(ThreadState.Loading())

        viewModelScope.launch {
            val threadResult = threadUseCases.getThread(threadId)
            val messagesResult = messageUseCases.getMessagesByThread(threadId)

            val thread = threadResult
            val messages = messagesResult

            if (thread != null) {
                _uiState.updateState(ThreadState.Content(
                    thread = thread,
                    messages = messages
                ))
            } else {
                _uiState.updateState(ThreadState.Error(
                    message = "Thread not found"
                ))
            }
        }
    }

    fun onReply() {
        // Navigate to compose with reply context
    }

    fun onReplyAll() {
        // Navigate to compose with reply-all context
    }

    fun onForward() {
        // Navigate to compose with forward context
    }

    fun onMoreOptions() {
        // Show bottom sheet with options
    }
}