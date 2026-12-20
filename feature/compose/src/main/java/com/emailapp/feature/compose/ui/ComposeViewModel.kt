package com.emailapp.feature.compose.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.EmailAddress
import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.core.domain.usecase.MessageUseCases
import com.emailapp.feature.compose.ui.state.ComposeState
import com.emailapp.feature.compose.ui.state.ComposeUiState
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class ComposeViewModel @Inject constructor(
    private val accountUseCases: AccountUseCases,
    private val messageUseCases: MessageUseCases
) : ViewModel() {

    private val _uiState = ComposeUiState()
    val uiState = _uiState.stateFlow

    private var currentDraftId: String? = null

    init {
        loadDefaultAccount()
    }

    private fun loadDefaultAccount() {
        viewModelScope.launch {
            val accountResult = accountUseCases.getDefaultAccount()
            val account = accountResult.getOrNull()

            if (account != null) {
                _uiState.updateState(ComposeState.Content(
                    fromAccount = account,
                    canSend = false
                ))
            } else {
                // No accounts - would show account setup
                _uiState.updateState(ComposeState.Error("No email accounts configured"))
            }
        }
    }

    fun onToChanged(addresses: List<EmailAddress>) {
        _uiState.updateState(
            (_uiState.state as? ComposeState.Content)?.copy(
                to = addresses,
                canSend = addresses.isNotEmpty(),
                toError = if (addresses.isNotEmpty() && addresses.any { !isValidEmail(it.email) }) "Invalid email address" else null
            ) ?: ComposeState.Loading()
        )
    }

    fun onCcChanged(addresses: List<EmailAddress>) {
        _uiState.updateState(
            (_uiState.state as? ComposeState.Content)?.copy(cc = addresses) ?: ComposeState.Loading()
        )
    }

    fun onBccChanged(addresses: List<EmailAddress>) {
        _uiState.updateState(
            (_uiState.state as? ComposeState.Content)?.copy(bcc = addresses) ?: ComposeState.Loading()
        )
    }

    fun onSubjectChanged(subject: String) {
        _uiState.updateState(
            (_uiState.state as? ComposeState.Content)?.copy(
                subject = subject,
                subjectError = if (subject.isBlank()) "Subject is required" else null
            ) ?: ComposeState.Loading()
        )
    }

    fun onBodyChanged(body: String) {
        _uiState.updateState(
            (_uiState.state as? ComposeState.Content)?.copy(bodyText = body) ?: ComposeState.Loading()
        )
    }

    fun onFromAccountClick() {
        // Show account selector
    }

    fun send() {
        val state = _uiState.state as? ComposeState.Content ?: return
        if (!state.canSend) return

        viewModelScope.launch {
            val result = messageUseCases.sendMessage(
                accountId = state.fromAccount.id,
                folderId = "${state.fromAccount.id}_sent",
                to = state.to,
                cc = state.cc,
                bcc = state.bcc,
                subject = state.subject,
                bodyText = state.bodyText,
                bodyHtml = state.bodyHtml,
                sender = EmailAddress(state.fromAccount.displayName, state.fromAccount.email)
            )
            // Handle result
        }
    }

    fun saveDraft() {
        // Save draft logic
    }

    fun scheduleSend() {
        // Schedule send logic
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }
}