package com.emailapp.feature.compose.ui.state

import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.EmailAddress

sealed interface ComposeState {
    data class Content(
        val fromAccount: Account,
        val to: List<EmailAddress> = emptyList(),
        val cc: List<EmailAddress> = emptyList(),
        val bcc: List<EmailAddress> = emptyList(),
        val subject: String = "",
        val bodyText: String = "",
        val bodyHtml: String = "",
        val attachments: List<EmailAttachmentPreview> = emptyList(),
        val toError: String? = null,
        val subjectError: String? = null,
        val canSend: Boolean = false
    ) : ComposeState

    data class Loading(
        val message: String = "Preparing compose..."
    ) : ComposeState

    data class Error(
        val message: String
    ) : ComposeState
}

data class EmailAttachmentPreview(
    val id: String,
    val filename: String,
    val mimeType: String,
    val size: Long
)

class ComposeUiState {
    private val _state = kotlinx.coroutines.flow.MutableStateFlow<ComposeState>(ComposeState.Loading())
    val stateFlow = _state.asStateFlow()

    val state: ComposeState
        get() = _state.value

    fun updateState(newState: ComposeState) {
        _state.value = newState
    }
}