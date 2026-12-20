package com.emailapp.feature.cleaning.ui.state

import com.emailapp.feature.cleaning.ui.CleaningGroupUi
import com.emailapp.feature.cleaning.ui.CleaningGroupType
import kotlinx.datetime.Instant

sealed interface CleaningState {
    data class Loading(
        val isInitialLoad: Boolean = true,
        val message: String = "Preparing cleaning mode..."
    ) : CleaningState

    data class Content(
        val groups: List<CleaningGroupUi> = emptyList(),
        val totalMessagesScanned: Int = 0,
        val estimatedSpaceSavings: Long = 0,
        val lastScan: Instant = Instant.now(),
        val isScanning: Boolean = false,
        val error: String? = null
    ) : CleaningState

    data class Error(
        val message: String,
        val isRecoverable: Boolean = true,
        val retryAction: (() -> Unit)? = null
    ) : CleaningState
}

class CleaningUiState {
    private val _state = kotlinx.coroutines.flow.MutableStateFlow<CleaningState>(CleaningState.Loading())
    val stateFlow = _state.asStateFlow()

    val state: CleaningState
        get() = _state.value

    fun updateState(newState: CleaningState) {
        _state.value = newState
    }
}