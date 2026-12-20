package com.emailapp.feature.account.ui.state

import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.Folder
import com.emailapp.feature.settings.ui.state.SyncFrequency

sealed interface AccountState {
    data class Content(
        val account: Account,
        val folders: List<Folder> = emptyList(),
        val syncFrequency: SyncFrequency = SyncFrequency.EVERY_15_MIN
    ) : AccountState

    data class Loading(
        val message: String = "Loading account..."
    ) : AccountState

    data class Error(
        val message: String
    ) : AccountState
}

class AccountUiState {
    private val _state = kotlinx.coroutines.flow.MutableStateFlow<AccountState>(AccountState.Loading())
    val stateFlow = _state.asStateFlow()

    val state: AccountState
        get() = _state.value

    fun updateState(newState: AccountState) {
        _state.value = newState
    }
}