package com.emailapp.feature.cleaning.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.core.domain.usecase.CleaningUseCases
import com.emailapp.feature.cleaning.ui.state.CleaningState
import com.emailapp.feature.cleaning.ui.state.CleaningUiState
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class CleaningViewModel @Inject constructor(
    private val accountUseCases: AccountUseCases,
    private val cleaningUseCases: CleaningUseCases
) : ViewModel() {

    private val _uiState = CleaningUiState()
    val uiState = _uiState.stateFlow

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            val accountsResult = accountUseCases.getEnabledAccounts()
            val accountIds = accountsResult.getOrNull()?.map { it.id } ?: emptyList()

            val lastScan = cleaningUseCases.lastScanFlow.first()

            _uiState.updateState(CleaningState.Content(
                groups = emptyList(), // Would load from last scan result
                totalMessagesScanned = lastScan?.totalMessagesScanned ?: 0,
                estimatedSpaceSavings = lastScan?.estimatedSpaceSavings ?: 0,
                lastScan = lastScan?.scannedAt ?: kotlinx.datetime.Instant.now()
            ))
        }
    }

    fun onScan() {
        _uiState.updateState(
            (_uiState.state as? CleaningState.Content)?.copy(isScanning = true) ?: CleaningState.Loading()
        )

        viewModelScope.launch {
            val accountsResult = accountUseCases.getEnabledAccounts()
            val accountIds = accountsResult.getOrNull()?.map { it.id } ?: emptyList()

            val scanResult = cleaningUseCases.scanInbox(accountIds)

            scanResult.onSuccess { result ->
                // Convert ScanResult to CleaningGroupUi list
                val groups = result.groups.map { group ->
                    // Map domain CleaningGroup to UI CleaningGroupUi
                    mapToUiGroup(group)
                }

                _uiState.updateState(CleaningState.Content(
                    groups = groups,
                    totalMessagesScanned = result.totalMessagesScanned,
                    estimatedSpaceSavings = result.estimatedSpaceSavings,
                    lastScan = result.scannedAt,
                    isScanning = false
                ))
            }.onFailure { error ->
                _uiState.updateState(CleaningState.Content(
                    groups = emptyList(),
                    isScanning = false,
                    error = error.message
                ))
            }
        }
    }

    private fun mapToUiGroup(group: com.emailapp.core.domain.usecase.CleaningGroup): com.emailapp.feature.cleaning.ui.CleaningGroupUi {
        return when (group) {
            is com.emailapp.core.domain.usecase.CleaningUseCases.SenderGroup -> {
                com.emailapp.feature.cleaning.ui.NewsletterGroup(
                    id = group.id,
                    title = group.title,
                    description = group.description,
                    messageCount = group.messageCount,
                    totalSize = group.totalSize,
                    defaultAction = com.emailapp.feature.cleaning.ui.CleaningAction.valueOf(group.action.name),
                    senderEmail = group.senderEmail,
                    senderName = group.senderName,
                    hasUnsubscribeLink = group.hasUnsubscribeLink,
                    unsubscribeLink = group.unsubscribeMethod,
                    sampleSubjects = group.sampleSubjects,
                    dateRange = com.emailapp.feature.cleaning.ui.DateRange(group.dateRange.earliest, group.dateRange.latest)
                )
            }
            is com.emailapp.core.domain.usecase.CleaningUseCases.AttachmentGroup -> {
                com.emailapp.feature.cleaning.ui.AttachmentGroup(
                    id = group.id,
                    title = group.title,
                    description = group.description,
                    messageCount = group.messageCount,
                    totalSize = group.totalSize,
                    defaultAction = com.emailapp.feature.cleaning.ui.CleaningAction.valueOf(group.action.name),
                    minSize = group.minSize,
                    maxSize = group.maxSize,
                    mimeCategories = group.mimeCategories
                )
            }
            is com.emailapp.core.domain.usecase.CleaningUseCases.DateGroup -> {
                com.emailapp.feature.cleaning.ui.DateGroup(
                    id = group.id,
                    title = group.title,
                    description = group.description,
                    messageCount = group.messageCount,
                    totalSize = group.totalSize,
                    defaultAction = com.emailapp.feature.cleaning.ui.CleaningAction.valueOf(group.action.name),
                    olderThan = group.olderThan,
                    folderId = group.folderId
                )
            }
        }
    }
}