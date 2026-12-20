package com.emailapp.feature.settings.ui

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
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storage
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
import com.emailapp.core.designsystem.component.EmailCard
import com.emailapp.core.designsystem.component.SettingsCard
import com.emailapp.core.designsystem.component.SettingsDivider
import com.emailapp.core.designsystem.component.SettingsNavigationItem
import com.emailapp.core.designsystem.component.SettingsSectionHeader
import com.emailapp.core.designsystem.component.SettingsSwitchItem
import com.emailapp.core.designsystem.theme.Theme
import com.emailapp.feature.settings.ui.state.SettingsState
import com.emailapp.feature.settings.ui.state.SettingsUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onBackClick: () -> Unit,
    onAccountClick: (com.emailapp.core.domain.model.Account) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            SettingsTopAppBar(onBackClick = onBackClick)
        },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                SettingsContent(
                    uiState = uiState,
                    onAccountClick = onAccountClick
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsTopAppBar(onBackClick: () -> Unit) {
    androidx.compose.material3.TopAppBar(
        modifier = Modifier.fillMaxWidth(),
        title = {
            Text(
                text = "Settings",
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
fun SettingsContent(
    uiState: SettingsState,
    onAccountClick: (com.emailapp.core.domain.model.Account) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Accounts section
        SettingsSectionHeader(title = "Accounts")
        uiState.accounts.forEach { account ->
            SettingsNavigationItem(
                title = account.displayName,
                subtitle = account.email,
                leadingIcon = Icons.Filled.AccountCircle,
                onClick = { onAccountClick(account) }
            )
        }
        SettingsDivider()

        // Add account
        SettingsNavigationItem(
            title = "Add account",
            subtitle = "Connect Gmail, Outlook, or other providers",
            leadingIcon = Icons.Filled.PersonAdd,
            onClick = { /* Navigate to account setup */ }
        )
        SettingsDivider()

        // General section
        SettingsSectionHeader(title = "General")
        SettingsNavigationItem(
            title = "Theme",
            subtitle = uiState.theme.label,
            leadingIcon = Icons.Filled.Palette,
            onClick = { /* Show theme picker */ }
        )
        SettingsNavigationItem(
            title = "Density",
            subtitle = uiState.density.label,
            leadingIcon = Icons.Filled.ViewCompact,
            onClick = { /* Show density picker */ }
        )
        SettingsNavigationItem(
            title = "Language",
            subtitle = "System default",
            leadingIcon = Icons.Filled.Language,
            onClick = { /* Show language picker */ }
        )
        SettingsDivider()

        // Notifications section
        SettingsSectionHeader(title = "Notifications")
        SettingsSwitchItem(
            title = "Enable notifications",
            subtitle = "Receive push notifications for new mail",
            leadingIcon = Icons.Filled.Notifications,
            checked = uiState.notificationsEnabled,
            onCheckedChange = { viewModel.onNotificationsEnabledChanged(it) }
        )
        SettingsNavigationItem(
            title = "Notification sound",
            subtitle = uiState.notificationSound,
            leadingIcon = Icons.Filled.VolumeUp,
            onClick = { /* Show sound picker */ }
        )
        SettingsNavigationItem(
            title = "Vibration",
            subtitle = uiState.vibrationPattern.label,
            leadingIcon = Icons.Filled.Vibration,
            onClick = { /* Show vibration picker */ }
        )
        SettingsNavigationItem(
            title = "Quiet hours",
            subtitle = if (uiState.quietHoursEnabled) "${uiState.quietHoursStart}:00 - ${uiState.quietHoursEnd}:00" else "Disabled",
            leadingIcon = Icons.Filled.Bedtime,
            onClick = { /* Show quiet hours settings */ }
        )
        SettingsDivider()

        // Sync section
        SettingsSectionHeader(title = "Sync")
        SettingsSwitchItem(
            title = "Auto-sync",
            subtitle = "Automatically fetch new emails",
            leadingIcon = Icons.Filled.Sync,
            checked = uiState.autoSyncEnabled,
            onCheckedChange = { viewModel.onAutoSyncChanged(it) }
        )
        SettingsNavigationItem(
            title = "Sync frequency",
            subtitle = uiState.syncFrequency.label,
            leadingIcon = Icons.Filled.Schedule,
            onClick = { /* Show frequency picker */ }
        )
        SettingsNavigationItem(
            title = "Sync over Wi-Fi only",
            subtitle = "Save mobile data",
            leadingIcon = Icons.Filled.Wifi,
            onClick = { /* Toggle */ }
        )
        SettingsDivider()

        // Cleaning section
        SettingsSectionHeader(title = "Cleaning Mode")
        SettingsSwitchItem(
            title = "Auto-scan",
            subtitle = "Automatically scan for cleanable emails",
            leadingIcon = Icons.Filled.AutoAwesome,
            checked = uiState.autoScanEnabled,
            onCheckedChange = { viewModel.onAutoScanChanged(it) }
        )
        SettingsNavigationItem(
            title = "Scan frequency",
            subtitle = uiState.scanFrequency.label,
            leadingIcon = Icons.Filled.Schedule,
            onClick = { /* Show frequency picker */ }
        )
        SettingsNavigationItem(
            title = "Default actions",
            subtitle = "Configure what happens to newsletters, old mail, etc.",
            leadingIcon = Icons.Filled.Tune,
            onClick = { /* Show default actions */ }
        )
        SettingsDivider()

        // Privacy & Security
        SettingsSectionHeader(title = "Privacy & Security")
        SettingsNavigationItem(
            title = "Block tracking pixels",
            subtitle = "Prevent senders from knowing when you open emails",
            leadingIcon = Icons.Filled.Security,
            onClick = { /* Toggle */ }
        )
        SettingsNavigationItem(
            title = "Data & storage",
            subtitle = "${formatBytes(uiState.storageUsed)} used",
            leadingIcon = Icons.Filled.Storage,
            onClick = { /* Show storage details */ }
        )
        SettingsNavigationItem(
            title = "Export data",
            subtitle = "Download your account data",
            leadingIcon = Icons.Filled.Download,
            onClick = { /* Export data */ }
        )
        SettingsNavigationItem(
            title = "Delete account",
            subtitle = "Permanently remove account and data",
            leadingIcon = Icons.Filled.DeleteForever,
            onClick = { /* Show confirmation */ }
        )
        SettingsDivider()

        // About
        SettingsSectionHeader(title = "About")
        SettingsNavigationItem(
            title = "Version",
            subtitle = "1.0.0 (build 1)",
            leadingIcon = Icons.Filled.Info,
            onClick = { /* Show version info */ }
        )
        SettingsNavigationItem(
            title = "Privacy Policy",
            subtitle = "Read our privacy policy",
            leadingIcon = Icons.Filled.Article,
            onClick = { /* Open privacy policy */ }
        )
        SettingsNavigationItem(
            title = "Terms of Service",
            subtitle = "Read our terms of service",
            leadingIcon = Icons.Filled.Description,
            onClick = { /* Open terms */ }
        )
        SettingsNavigationItem(
            title = "Open source licenses",
            subtitle = "View licenses for third-party libraries",
            leadingIcon = Icons.Filled.Code,
            onClick = { /* Show licenses */ }
        )
        SettingsNavigationItem(
            title = "Send feedback",
            subtitle = "Report a bug or suggest a feature",
            leadingIcon = Icons.Filled.Feedback,
            onClick = { /* Open feedback */ }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountDetailScreen(
    viewModel: AccountDetailViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    accountId: String,
    onBackClick: () -> Unit
) {
    // Implementation for account detail screen
}

fun formatBytes(bytes: Long): String {
    return when {
        bytes < 1024 -> "${bytes} B"
        bytes < 1024 * 1024 -> "${(bytes / 1024.0).roundToInt()} KB"
        bytes < 1024 * 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024))
        else -> String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024))
    }
}