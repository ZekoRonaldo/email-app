package com.emailapp.feature.inbox.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Thread
import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.core.domain.usecase.ThreadUseCases
import com.emailapp.feature.inbox.ui.state.InboxState
import com.emailapp.feature.inbox.ui.state.InboxUiState
import com.emailapp.feature.inbox.ui.state.ThreadSort
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class InboxViewModel @Inject constructor(
    private val accountUseCases: AccountUseCases,
    private val threadUseCases: ThreadUseCases
) : ViewModel() {

    private val _uiState = InboxUiState()
    val uiState = _uiState.stateFlow

    // In-memory sort preference (would be persisted in DataStore in production)
    private var currentSort: ThreadSort = ThreadSort.LAST_MESSAGE_AT_DESC

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            // Load accounts and folders
            val accountsResult = accountUseCases.getEnabledAccounts()
            val foldersResult = accountUseCases.getAllAccounts()
                .flatMap { account ->
                    // In production, get folders from FolderUseCases
                    emptyList<Folder>()
                }

            // Observe unified inbox
            val accountIds = accountsResult.getOrNull()?.map { it.id } ?: emptyList()
            val folderTypes = listOf(com.emailapp.core.domain.model.Folder.FolderType.INBOX)

            threadUseCases.unifiedInboxFlow(accountIds, folderTypes, currentSort)
                .distinctUntilChanged()
                .collect { threads ->
                    val unreadCount = threadUseCases.getUnreadThreadCount().getOrNull() ?: 0

                    _uiState.updateState(InboxState.Content(
                        threads = threads,
                        accounts = accountsResult.getOrNull() ?: emptyList(),
                        folders = foldersResult.getOrNull() ?: emptyList(),
                        sortBy = currentSort,
                        hasMore = threads.size >= 50,
                        unreadCount = unreadCount
                    ))
                }
        }
    }

    fun onRefresh() {
        _uiState.updateContent { it.copy(isRefreshing = true) }
        viewModelScope.launch {
            val result = accountUseCases.syncAllAccounts()
            _uiState.updateContent { it.copy(isRefreshing = false) }
            // Sync result would trigger flow update automatically
        }
    }

    fun onLoadMore() {
        _uiState.updateContent { it.copy(isLoadingMore = true) }
        viewModelScope.launch {
            // In production, load next page
            _uiState.updateContent { it.copy(isLoadingMore = false, hasMore = false) }
        }
    }

    fun onAccountSelected(accountId: String?) {
        _uiState.updateContent { it.copy(selectedAccountId = accountId) }
        // Flow will update based on new filter
    }

    fun onFolderSelected(folderId: String?) {
        _uiState.updateContent { it.copy(selectedFolderId = folderId) }
    }

    fun onSortChanged(sort: ThreadSort) {
        currentSort = sort
        _uiState.updateContent { it.copy(sortBy = sort) }
    }

    fun onThreadClick(thread: Thread) {
        // Navigation handled by UI
    }

    fun onThreadLongClick(thread: Thread) {
        // Show context menu
    }
}