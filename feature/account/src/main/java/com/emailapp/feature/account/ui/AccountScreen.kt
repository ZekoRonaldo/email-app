package com.emailapp.feature.account.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emailapp.core.designsystem.component.EmailButton
import com.emailapp.core.designsystem.component.EmailCard
import com.emailapp.core.designsystem.component.EmailAvatar
import com.emailapp.core.designsystem.component.SettingsCard
import com.emailapp.core.designsystem.component.SettingsDivider
import com.emailapp.core.designsystem.component.SettingsNavigationItem
import com.emailapp.core.designsystem.component.SettingsSectionHeader
import com.emailapp.core.designsystem.component.SettingsSwitchItem
import com.emailapp.core.designsystem.theme.Theme
import com.emailapp.feature.account.ui.state.AccountState
import com.emailapp.feature.account.ui.state.AccountUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountScreen(
    viewModel: AccountViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    accountId: String,
    onBackClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            AccountTopAppBar(
                uiState = uiState,
                onBackClick = onBackClick
            )
        },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                AccountContent(
                    uiState = uiState,
                    onSyncClick = { viewModel.onSync() },
                    onRemoveClick = { viewModel.onRemoveAccount() },
                    onFolderClick = { folder ->
                        // Navigate to folder settings
                    }
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountTopAppBar(
    uiState: AccountState,
    onBackClick: () -> Unit
) {
    val content = (uiState as? AccountState.Content)

    TopAppBar(
        modifier = Modifier.fillMaxWidth(),
        title = {
            Text(
                text = content?.account?.displayName ?: "Account",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            androidx.compose.material.IconButton(
                onClick = onBackClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                androidx.compose.material.Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountContent(
    uiState: AccountState,
    onSyncClick: () -> Unit,
    onRemoveClick: () -> Unit,
    onFolderClick: (com.emailapp.core.domain.model.Folder) -> Unit
) {
    val content = (uiState as? AccountState.Content) ?: return
    val account = content.account
    val folders = content.folders

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Account header
        EmailCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            variant = com.emailapp.core.designsystem.component.CardVariant.FILLED
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EmailAvatar(
                        name = account.displayName,
                        email = account.email,
                        size = 64
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = account.displayName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = account.email,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = account.provider.displayName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Status row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    StatusItem(
                        label = "Status",
                        value = if (account.syncEnabled) "Sync enabled" else "Sync disabled",
                        icon = Icons.Filled.Sync,
                        color = if (account.syncEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                    StatusItem(
                        label = "Last sync",
                        value = account.lastSyncedAt?.let { formatRelativeTime(it) } ?: "Never",
                        icon = Icons.Filled.Info
                    )
                }
            }
        }

        // Sync settings
        SettingsSectionHeader(title = "Sync Settings")
        SettingsSwitchItem(
            title = "Sync this account",
            subtitle = "Automatically fetch new emails",
            leadingIcon = Icons.Filled.Sync,
            checked = account.syncEnabled,
            onCheckedChange = { viewModel.onSyncEnabledChanged(it) }
        )
        SettingsNavigationItem(
            title = "Sync frequency",
            subtitle = content.syncFrequency.label,
            leadingIcon = Icons.Filled.Schedule,
            onClick = { /* Show picker */ }
        )
        SettingsNavigationItem(
            title = "Folders to sync",
            subtitle = "${folders.count { it.syncEnabled }} of ${folders.size} folders",
            leadingIcon = Icons.Filled.Folder,
            onClick = { /* Show folder selection */ }
        )
        SettingsDivider()

        // Folder list
        SettingsSectionHeader(title = "Folders & Labels")
        folders.forEach { folder ->
            SettingsNavigationItem(
                title = folder.displayName,
                subtitle = "${folder.messageCount} messages${if (folder.unreadCount > 0) ", ${folder.unreadCount} unread" else ""}",
                leadingIcon = getFolderIcon(folder.type),
                onClick = { onFolderClick(folder) }
            )
        }
        SettingsDivider()

        // Account actions
        SettingsSectionHeader(title = "Account Actions")
        SettingsNavigationItem(
            title = "Sync now",
            subtitle = "Manually check for new emails",
            leadingIcon = Icons.Filled.Refresh,
            onClick = onSyncClick
        )
        SettingsNavigationItem(
            title = "Export account data",
            subtitle = "Download all emails and settings",
            leadingIcon = Icons.Filled.Download,
            onClick = { /* Export */ }
        )
        SettingsDivider()

        // Danger zone
        SettingsSectionHeader(title = "Danger Zone")
        SettingsNavigationItem(
            title = "Remove account",
            subtitle = "This will delete all emails from this device",
            leadingIcon = Icons.Filled.Delete,
            onClick = onRemoveClick
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatusItem(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.material.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight(500)),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

fun getFolderIcon(type: com.emailapp.core.domain.model.Folder.FolderType): androidx.compose.ui.graphics.vector.ImageVector {
    return when (type) {
        com.emailapp.core.domain.model.Folder.FolderType.INBOX -> Icons.Filled.Inbox
        com.emailapp.core.domain.model.Folder.FolderType.SENT -> Icons.Filled.Send
        com.emailapp.core.domain.model.Folder.FolderType.DRAFTS -> Icons.Filled.Drafts
        com.emailapp.core.domain.model.Folder.FolderType.TRASH -> Icons.Filled.Delete
        com.emailapp.core.domain.model.Folder.FolderType.SPAM -> Icons.Filled.Report
        com.emailapp.core.domain.model.Folder.FolderType.ARCHIVE -> Icons.Filled.Archive
        com.emailapp.core.domain.model.Folder.FolderType.LABEL -> Icons.Filled.Label
        com.emailapp.core.domain.model.Folder.FolderType.CATEGORY -> Icons.Filled.Category
        else -> Icons.Filled.Folder
    }
}

fun formatRelativeTime(instant: kotlinx.datetime.Instant): String {
    val now = kotlinx.datetime.Instant.now()
    val diff = now.epochMilliseconds - instant.epochMilliseconds
    val minutes = diff / (1000 * 60)
    val hours = minutes / 60
    val days = hours / 24

    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> {
            val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d, yyyy")
            try {
                java.time.LocalDate.parse(instant.toString().substring(0, 10)).format(formatter)
            } catch (e: Exception) {
                instant.toString().substring(0, 10)
            }
        }
    }
}