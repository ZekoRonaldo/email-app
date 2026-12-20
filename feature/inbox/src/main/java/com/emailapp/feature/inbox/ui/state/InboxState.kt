package com.emailapp.feature.inbox.ui.state

import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Thread
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// ===== Inbox State =====

sealed interface InboxState {
    data class Loading(
        val isInitialLoad: Boolean = true,
        val message: String = "Loading inbox..."
    ) : InboxState

    data class Content(
        val threads: List<Thread> = emptyList(),
        val accounts: List<Account> = emptyList(),
        val folders: List<Folder> = emptyList(),
        val selectedAccountId: String? = null, // null = unified inbox
        val selectedFolderId: String? = null,
        val sortBy: ThreadSort = ThreadSort.LAST_MESSAGE_AT_DESC,
        val hasMore: Boolean = false,
        val isRefreshing: Boolean = false,
        val isLoadingMore: Boolean = false,
        val unreadCount: Int = 0,
        val error: String? = null
    ) : InboxState

    data class Error(
        val message: String,
        val isRecoverable: Boolean = true,
        val retryAction: (() -> Unit)? = null
    ) : InboxState

    data class Empty(
        val message: String = "No messages in this folder",
        val action: (() -> Unit)? = null,
        val actionLabel: String? = null
    ) : InboxState
}

// ===== Thread Sort Options =====

enum class ThreadSort(
    val label: String,
    val description: String
) {
    LAST_MESSAGE_AT_DESC("Newest first", "Most recent messages at top"),
    LAST_MESSAGE_AT_ASC("Oldest first", "Oldest messages at top"),
    SUBJECT_ASC("Subject A-Z", "Alphabetical by subject"),
    UNREAD_COUNT_DESC("Most unread", "Threads with most unread messages"),
    MESSAGE_COUNT_DESC("Most messages", "Longest threads first")
}

// ===== UI State Holder (for ViewModel) =====

class InboxUiState {
    val state = MutableStateFlow<InboxState>(InboxState.Loading())
    val stateFlow = state.asStateFlow()

    // Derived state
    val isLoading: Boolean
        get() = state.value is InboxState.Loading

    val isRefreshing: Boolean
        get() = state.value is InboxState.Content && (state.value as InboxState.Content).isRefreshing

    val threads: List<Thread>
        get() = (state.value as? InboxState.Content)?.threads ?: emptyList()

    val accounts: List<Account>
        get() = (state.value as? InboxState.Content)?.accounts ?: emptyList()

    val folders: List<Folder>
        get() = (state.value as? InboxState.Content)?.folders ?: emptyList()

    val selectedAccountId: String?
        get() = (state.value as? InboxState.Content)?.selectedAccountId

    val selectedFolderId: String?
        get() = (state.value as? InboxState.Content)?.selectedFolderId

    val sortBy: ThreadSort
        get() = (state.value as? InboxState.Content)?.sortBy ?: ThreadSort.LAST_MESSAGE_AT_DESC

    val hasMore: Boolean
        get() = (state.value as? InboxState.Content)?.hasMore ?: false

    val unreadCount: Int
        get() = (state.value as? InboxState.Content)?.unreadCount ?: 0

    val error: String?
        get() = when (state.value) {
            is InboxState.Error -> state.value.message
            is InboxState.Content -> state.value.error
            else -> null
        }

    fun updateState(newState: InboxState) {
        state.value = newState
    }

    fun updateContent(block: (InboxState.Content) -> InboxState.Content) {
        val current = state.value as? InboxState.Content ?: return
        state.value = block(current)
    }
}