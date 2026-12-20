package com.emailapp.feature.inbox.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.sharp.Sort
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollView
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emailapp.core.designsystem.component.EmailButton
import com.emailapp.core.designsystem.component.EmailCard
import com.emailapp.core.designsystem.component.EmailChip
import com.emailapp.core.designsystem.component.ThreadListItemCard
import com.emailapp.core.designsystem.component.EmailEmptyState
import com.emailapp.core.designsystem.component.EmailLoadingState
import com.emailapp.core.designsystem.component.EmailErrorState
import com.emailapp.core.designsystem.component.EmailPullRefresh
import com.emailapp.core.designsystem.component.rememberEmailPullRefreshState
import com.emailapp.core.designsystem.component.EmailSnackbarHost
import com.emailapp.core.designsystem.theme.Theme
import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Thread
import com.emailapp.feature.inbox.ui.state.InboxState
import com.emailapp.feature.inbox.ui.state.ThreadSort
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxScreen(
    viewModel: InboxViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onThreadClick: (Thread) -> Unit,
    onComposeClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAccountClick: (Account) -> Unit,
    onFolderClick: (Folder) -> Unit,
    onSortClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pullRefreshState = rememberEmailPullRefreshState { viewModel.onRefresh() }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            InboxTopAppBar(
                uiState = uiState,
                onMenuClick = { /* Open drawer */ },
                onSearchClick = onSearchClick,
                onSortClick = onSortClick,
                onSettingsClick = onSettingsClick
            )
        },
        floatingActionButton = {
            EmailButton(
                onClick = onComposeClick,
                label = "Compose",
                icon = androidx.compose.material.icons.Icons.Filled.Edit,
                variant = com.emailapp.core.designsystem.component.ButtonVariant.FILLED
            )
        },
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.End,
        content = { innerPadding ->
            EmailPullRefresh(
                state = pullRefreshState,
                refreshing = androidx.compose.material3.PullRefreshIndicator(
                    state = pullRefreshState,
                    refreshing = androidx.compose.material3.PullRefreshIndicatorDefaults.Indicator()
                )
            ) {
                Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    when (uiState) {
                        is InboxState.Loading -> {
                            EmailLoadingState(message = uiState.message)
                        }
                        is InboxState.Error -> {
                            EmailErrorState(
                                title = "Unable to load inbox",
                                message = uiState.message,
                                retryAction = { viewModel.onRefresh() }
                            )
                        }
                        is InboxState.Empty -> {
                            EmailEmptyState(
                                icon = Icons.Filled.Inbox,
                                title = "Inbox empty",
                                message = uiState.message,
                                action = uiState.action?.let { { EmailButton(onClick = it, label = uiState.actionLabel!!, variant = com.emailapp.core.designsystem.component.ButtonVariant.OUTLINED) } }
                            )
                        }
                        is InboxState.Content -> {
                            InboxContent(
                                uiState = uiState,
                                onThreadClick = onThreadClick,
                                onAccountClick = onAccountClick,
                                onFolderClick = onFolderClick
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        EmailSnackbarHost()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxTopAppBar(
    uiState: InboxState,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onSortClick: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val content = (uiState as? InboxState.Content)
    val accounts = content?.accounts ?: emptyList()
    val selectedAccountId = content?.selectedAccountId
    val unreadCount = content?.unreadCount ?: 0

    TopAppBar(
        modifier = Modifier.fillMaxWidth(),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Account filter chip
                if (accounts.size > 1) {
                    AccountFilterChip(
                        accounts = accounts,
                        selectedAccountId = selectedAccountId,
                        unreadCount = unreadCount,
                        onAccountClick = { /* Handled by parent */ }
                    )
                } else if (accounts.isNotEmpty()) {
                    // Single account - show avatar
                    com.emailapp.core.designsystem.component.EmailAvatar(
                        name = accounts[0].displayName,
                        email = accounts[0].email,
                        size = 32
                    )
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Text(
                        text = accounts[0].displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            androidx.compose.material.IconButton(
                onClick = onMenuClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                androidx.compose.material.Icon(
                    imageVector = Icons.Filled.Menu,
                    contentDescription = "Open menu",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        actions = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Search
                androidx.compose.material.IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Sort
                androidx.compose.material.IconButton(
                    onClick = onSortClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Sharp.Sort,
                        contentDescription = "Sort",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Refresh
                androidx.compose.material.IconButton(
                    onClick = { /* Triggered by pull-to-refresh */ },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                    enabled = content?.isRefreshing != true
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Settings
                androidx.compose.material.IconButton(
                    onClick = onSettingsClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
            actionIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountFilterChip(
    accounts: List<Account>,
    selectedAccountId: String?,
    unreadCount: Int,
    onAccountClick: (Account) -> Unit
) {
    val selectedAccount = accounts.find { it.id == selectedAccountId } ?: accounts.firstOrNull()

    EmailChip(
        label = selectedAccount?.displayName ?: "All Accounts",
        variant = com.emailapp.core.designsystem.component.ChipVariant.FILTER,
        selected = true,
        onClick = { /* Show account selector bottom sheet */ },
        leadingIcon = selectedAccount?.let {
            {
                com.emailapp.core.designsystem.component.EmailAvatar(
                    name = it.displayName,
                    email = it.email,
                    size = 24
                )
            }
        },
        trailingIcon = Icons.Filled.ArrowDropDown,
        colors = com.emailapp.core.designsystem.component.EmailChipColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            borderColor = MaterialTheme.colorScheme.primary
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InboxContent(
    uiState: InboxState.Content,
    onThreadClick: (Thread) -> Unit,
    onAccountClick: (Account) -> Unit,
    onFolderClick: (Folder) -> Unit
) {
    val threads = uiState.threads
    val isRefreshing = uiState.isRefreshing
    val isLoadingMore = uiState.isLoadingMore

    if (threads.isEmpty() && !isRefreshing) {
        EmailEmptyState(
            icon = Icons.Filled.Inbox,
            title = "No messages",
            message = "Pull to refresh or check your folder selection"
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        // Account chips (if multiple accounts)
        if (uiState.accounts.size > 1) {
            item {
                AccountChipsRow(
                    accounts = uiState.accounts,
                    selectedAccountId = uiState.selectedAccountId,
                    onAccountClick = onAccountClick
                )
            }
        }

        // Thread list
        itemsIndexed(threads) { index, thread ->
            ThreadListItemCard(
                onClick = { onThreadClick(thread) },
                onLongClick = { /* Show context menu */ },
                sender = thread.displayName,
                subject = thread.subject,
                snippet = thread.lastMessageSnippet,
                time = formatTime(thread.lastMessageAt),
                isUnread = thread.hasUnread,
                isFlagged = thread.isFlagged,
                hasAttachments = thread.hasAttachments,
                labelColors = thread.labels.map { label ->
                    // Map label to color
                    com.emailapp.core.designsystem.theme.EmailColors.BundleColors[label.lowercase()]?.toArgb() ?: MaterialTheme.colorScheme.primary.toArgb()
                },
                accountColor = uiState.accounts.find { it.id == thread.accountId }?.let {
                    com.emailapp.core.designsystem.theme.EmailColors.AvatarColors[Math.abs(it.email.hashCode()) % com.emailapp.core.designsystem.theme.EmailColors.AvatarColors.size].toArgb()
                }
            )
        }

        // Loading more indicator
        if (isLoadingMore) {
            item {
                androidx.compose.foundation.layout.Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.CenterHorizontally
                ) {
                    com.emailapp.core.designsystem.component.CircularProgressIndicator(
                        size = 24.dp
                    )
                }
            }
        }

        // End of list
        if (!uiState.hasMore && threads.isNotEmpty()) {
            item {
                androidx.compose.foundation.layout.Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountChipsRow(
    accounts: List<Account>,
    selectedAccountId: String?,
    onAccountClick: (Account) -> Unit
) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // "All" chip
        EmailChip(
            label = "All",
            variant = com.emailapp.core.designsystem.component.ChipVariant.FILTER,
            selected = selectedAccountId == null,
            onClick = { onAccountClick(Account.create(
                provider = Account.Provider.OTHER,
                email = "",
                displayName = "All Accounts"
            )) },
            colors = com.emailapp.core.designsystem.component.EmailChipColors(
                containerColor = if (selectedAccountId == null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = if (selectedAccountId == null) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                borderColor = if (selectedAccountId == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
            )
        )

        // Account chips
        accounts.forEach { account ->
            com.emailapp.core.designsystem.component.AccountChip(
                account = account,
                selected = account.id == selectedAccountId,
                onClick = { onAccountClick(account) },
                showUnreadCount = true,
                unreadCount = 0 // Would come from account unread count
            )
        }
    }
}

// ===== Time Formatting =====

fun formatTime(instant: kotlinx.datetime.Instant): String {
    val now = kotlinx.datetime.Instant.now()
    val diff = now.epochMilliseconds - instant.epochMilliseconds
    val minutes = diff / (1000 * 60)
    val hours = minutes / 60
    val days = hours / 24

    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m"
        hours < 24 -> "${hours}h"
        days < 7 -> "${days}d"
        else -> {
            val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d")
            instant.toString().substring(0, 10).let { dateStr ->
                try {
                    java.time.LocalDate.parse(dateStr).format(formatter)
                } catch (e: Exception) {
                    dateStr
                }
            }
        }
    }
}