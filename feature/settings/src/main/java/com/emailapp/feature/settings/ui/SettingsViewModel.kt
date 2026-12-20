package com.emailapp.feature.settings.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.feature.settings.ui.state.SettingsState
import com.emailapp.feature.settings.ui.state.SettingsUiState
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val accountUseCases: AccountUseCases
) : ViewModel() {

    private val _uiState = SettingsUiState()
    val uiState = _uiState.stateFlow

    init {
        loadSettings()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            val accountsResult = accountUseCases.getAllAccounts()
            val accounts = accountsResult.getOrNull() ?: emptyList()

            _uiState.updateState(SettingsState.Content(
                accounts = accounts
            ))
        }
    }

    fun onNotificationsEnabledChanged(enabled: Boolean) {
        _uiState.updateState(
            (_uiState.state as? SettingsState.Content)?.copy(notificationsEnabled = enabled) ?: SettingsState.Content()
        )
        // Save to DataStore
    }

    fun onAutoSyncChanged(enabled: Boolean) {
        _uiState.updateState(
            (_uiState.state as? SettingsState.Content)?.copy(autoSyncEnabled = enabled) ?: SettingsState.Content()
        )
    }

    fun onAutoScanChanged(enabled: Boolean) {
        _uiState.updateState(
            (_uiState.state as? SettingsState.Content)?.copy(autoScanEnabled = enabled) ?: SettingsState.Content()
        )
    }
}

@HiltViewModel
class AccountDetailViewModel @Inject constructor(
    private val accountUseCases: AccountUseCases
) : ViewModel() {
    // Account detail view model
}