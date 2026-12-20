package com.emailapp.feature.account.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.feature.account.ui.state.AccountState
import com.emailapp.feature.account.ui.state.AccountUiState
import com.emailapp.feature.settings.ui.state.SyncFrequency
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class AccountViewModel @Inject constructor(
    private val accountUseCases: AccountUseCases
) : ViewModel() {

    private val _uiState = AccountUiState()
    val uiState = _uiState.stateFlow

    private var currentAccountId: String? = null

    fun loadAccount(accountId: String) {
        currentAccountId = accountId
        _uiState.updateState(AccountState.Loading())

        viewModelScope.launch {
            val accountResult = accountUseCases.getAccount(accountId)
            val account = accountResult

            if (account != null) {
                // In production, load folders from FolderUseCases
                _uiState.updateState(AccountState.Content(
                    account = account,
                    folders = emptyList()
                ))
            } else {
                _uiState.updateState(AccountState.Error("Account not found"))
            }
        }
    }

    fun onSyncEnabledChanged(enabled: Boolean) {
        currentAccountId?.let { accountId ->
            viewModelScope.launch {
                accountUseCases.setSyncEnabled(accountId, enabled)
            }
        }
        _uiState.updateState(
            (_uiState.state as? AccountState.Content)?.copy(
                account = (_uiState.state as? AccountState.Content)?.account?.copy(syncEnabled = enabled)
            ) ?: AccountState.Loading()
        )
    }

    fun onSync() {
        currentAccountId?.let { accountId ->
            viewModelScope.launch {
                accountUseCases.syncAccount(accountId)
            }
        }
    }

    fun onRemoveAccount() {
        currentAccountId?.let { accountId ->
            viewModelScope.launch {
                accountUseCases.removeAccount(accountId)
            }
        }
    }
}