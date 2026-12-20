package com.emailapp.feature.cleaning.ui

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Unsubscribe
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.emailapp.core.designsystem.component.EmailChip
import com.emailapp.core.designsystem.component.EmailEmptyState
import com.emailapp.core.designsystem.component.EmailLoadingState
import com.emailapp.core.designsystem.theme.Theme
import com.emailapp.feature.cleaning.ui.state.CleaningState
import com.emailapp.feature.cleaning.ui.state.CleaningUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleaningScreen(
    viewModel: CleaningViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onBackClick: () -> Unit,
    onGroupClick: (String) -> Unit, // groupId
    onActionClick: (String, CleaningAction) -> Unit // groupId, action
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CleaningTopAppBar(
                uiState = uiState,
                onBackClick = onBackClick,
                onScanClick = { viewModel.onScan() }
            )
        },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (uiState) {
                    is CleaningState.Loading -> {
                        EmailLoadingState(message = uiState.message)
                    }
                    is CleaningState.Error -> {
                        com.emailapp.core.designsystem.component.EmailErrorState(
                            title = "Scan failed",
                            message = uiState.message,
                            retryAction = { viewModel.onScan() }
                        )
                    }
                    is CleaningState.Content -> {
                        CleaningContent(
                            uiState = uiState,
                            onGroupClick = onGroupClick,
                            onActionClick = onActionClick
                        )
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleaningTopAppBar(
    uiState: CleaningState,
    onBackClick: () -> Unit,
    onScanClick: () -> Unit
) {
    val content = (uiState as? CleaningState.Content)

    TopAppBar(
        modifier = Modifier.fillMaxWidth(),
        title = {
            Text(
                text = "Cleaning Mode",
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
        actions = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Scan button
                EmailButton(
                    onClick = onScanClick,
                    label = "Scan",
                    icon = Icons.Filled.Refresh,
                    variant = com.emailapp.core.designsystem.component.ButtonVariant.OUTLINED,
                    loading = content?.isScanning == true
                )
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
fun CleaningContent(
    uiState: CleaningState.Content,
    onGroupClick: (String) -> Unit,
    onActionClick: (String, CleaningAction) -> Unit
) {
    val groups = uiState.groups
    val isScanning = uiState.isScanning

    if (groups.isEmpty() && !isScanning) {
        EmailEmptyState(
            icon = Icons.Filled.Email,
            title = "Nothing to clean",
            message = "Your inbox looks tidy! Tap Scan to check again."
        )
        return
    }

    // Summary header
    CleaningSummaryHeader(
        totalMessages = uiState.totalMessagesScanned,
        estimatedSavings = uiState.estimatedSpaceSavings,
        lastScan = uiState.lastScan
    )

    // Groups list
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(groups) { group ->
            CleaningGroupCard(
                group = group,
                onClick = { onGroupClick(group.id) },
                onActionClick = { action -> onActionClick(group.id, action) }
            )
        }

        if (isScanning) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    contentAlignment = Alignment.CenterHorizontally
                ) {
                    com.emailapp.core.designsystem.component.CircularProgressIndicator(size = 24.dp)
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Scanning...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleaningSummaryHeader(
    totalMessages: Int,
    estimatedSavings: Long,
    lastScan: kotlinx.datetime.Instant
) {
    val formattedSavings = formatBytes(estimatedSavings)

    EmailCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        variant = com.emailapp.core.designsystem.component.CardVariant.FILLED
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Scan Results",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Last scanned ${formatRelativeTime(lastScan)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                SummaryStat(
                    label = "Messages scanned",
                    value = totalMessages.toString(),
                    icon = Icons.Filled.Email
                )
                SummaryStat(
                    label = "Space to reclaim",
                    value = formattedSavings,
                    icon = Icons.Filled.Download
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryStat(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Column(
        modifier = Modifier.weight(1f),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        androidx.compose.material.Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight(600)),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CleaningGroupCard(
    group: CleaningGroupUi,
    onClick: () -> Unit,
    onActionClick: (CleaningAction) -> Unit
) {
    val icon = when (group.type) {
        CleaningGroupType.NEWSLETTERS -> Icons.Filled.Unsubscribe
        CleaningGroupType.FREQUENT_SENDERS -> Icons.Filled.Email
        CleaningGroupType.LARGE_ATTACHMENTS -> Icons.Filled.Download
        CleaningGroupType.OLD_MAIL -> Icons.Filled.Archive
    }

    val actionIcon = when (group.defaultAction) {
        CleaningAction.UNSUBSCRIBE_AND_ARCHIVE -> Icons.Filled.Unsubscribe
        CleaningAction.ARCHIVE -> Icons.Filled.Archive
        CleaningAction.DELETE -> Icons.Filled.Delete
        CleaningAction.MOVE_TO_FOLDER -> Icons.Filled.Folder
        CleaningAction.KEEP -> Icons.Filled.CheckCircle
    }

    val actionLabel = when (group.defaultAction) {
        CleaningAction.UNSUBSCRIBE_AND_ARCHIVE -> "Unsubscribe & Archive"
        CleaningAction.ARCHIVE -> "Archive"
        CleaningAction.DELETE -> "Delete"
        CleaningAction.MOVE_TO_FOLDER -> "Move to folder"
        CleaningAction.KEEP -> "Keep"
    }

    EmailCard(
        variant = com.emailapp.core.designsystem.component.CardVariant.ELEVATED,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                androidx.compose.material.Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = group.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = group.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Default action chip
                EmailChip(
                    label = actionLabel,
                    variant = com.emailapp.core.designsystem.component.ChipVariant.ASSIST,
                    leadingIcon = actionIcon,
                    colors = com.emailapp.core.designsystem.component.EmailChipColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = MaterialTheme.colorScheme.primary
                    )
                )
            }

            // Details
            if (group.type == CleaningGroupType.NEWSLETTERS) {
                NewsletterGroupDetails(group = group)
            } else if (group.type == CleaningGroupType.FREQUENT_SENDERS) {
                FrequentSenderGroupDetails(group = group)
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Primary action
                EmailButton(
                    onClick = { onActionClick(group.defaultAction) },
                    label = actionLabel,
                    variant = when (group.defaultAction) {
                        CleaningAction.DELETE -> com.emailapp.core.designsystem.component.ButtonVariant.FILLED
                        else -> com.emailapp.core.designsystem.component.ButtonVariant.OUTLINED
                    },
                    colors = if (group.defaultAction == CleaningAction.DELETE)
                        com.emailapp.core.designsystem.component.EmailButtonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            disabledContainerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.38f),
                            contentColor = MaterialTheme.colorScheme.onError,
                            disabledContentColor = MaterialTheme.colorScheme.onError.copy(alpha = 0.38f)
                        ) else null
                )

                // Secondary actions
                if (group.defaultAction != CleaningAction.ARCHIVE) {
                    EmailButton(
                        onClick = { onActionClick(CleaningAction.ARCHIVE) },
                        label = "Archive",
                        variant = com.emailapp.core.designsystem.component.ButtonVariant.OUTLINED
                    )
                }

                if (group.defaultAction != CleaningAction.DELETE) {
                    EmailButton(
                        onClick = { onActionClick(CleaningAction.DELETE) },
                        label = "Delete",
                        variant = com.emailapp.core.designsystem.component.ButtonVariant.OUTLINED,
                        colors = com.emailapp.core.designsystem.component.EmailButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            disabledContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.38f),
                            contentColor = MaterialTheme.colorScheme.error,
                            disabledContentColor = MaterialTheme.colorScheme.error.copy(alpha = 0.38f),
                            borderColor = MaterialTheme.colorScheme.error
                        )
                    )
                }

                EmailButton(
                    onClick = { onActionClick(CleaningAction.KEEP) },
                    label = "Keep",
                    variant = com.emailapp.core.designsystem.component.ButtonVariant.TEXT
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewsletterGroupDetails(group: CleaningGroupUi) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (group.hasUnsubscribeLink) {
                EmailChip(
                    label = "Unsubscribe available",
                    variant = com.emailapp.core.designsystem.component.ChipVariant.ASSIST,
                    leadingIcon = Icons.Filled.CheckCircle,
                    colors = com.emailapp.core.designsystem.component.EmailChipColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        unselectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = MaterialTheme.colorScheme.tertiary
                    )
                )
            }

            group.unsubscribeMethod?.let { method ->
                EmailChip(
                    label = "Via ${method.name.replace("_", " ").lowercase()}",
                    variant = com.emailapp.core.designsystem.component.ChipVariant.ASSIST,
                    colors = com.emailapp.core.designsystem.component.EmailChipColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        unselectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        borderColor = MaterialTheme.colorScheme.secondary
                    )
                )
            }
        }

        if (group.sampleSubjects.isNotEmpty()) {
            Text(
                text = "Recent: ${group.sampleSubjects.take(3).joinToString(" • ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FrequentSenderGroupDetails(group: CleaningGroupUi) {
    // Could show sender info, date range, etc.
}

sealed interface CleaningGroupUi {
    val id: String
    val title: String
    val description: String
    val messageCount: Int
    val totalSize: Long
    val defaultAction: CleaningAction
    val type: CleaningGroupType
}

enum class CleaningGroupType {
    NEWSLETTERS, FREQUENT_SENDERS, LARGE_ATTACHMENTS, OLD_MAIL
}

data class NewsletterGroup(
    override val id: String,
    override val title: String,
    override val description: String,
    override val messageCount: Int,
    override val totalSize: Long,
    override val defaultAction: CleaningAction,
    override val type: CleaningGroupType = CleaningGroupType.NEWSLETTERS,
    val senderEmail: String,
    val senderName: String?,
    val hasUnsubscribeLink: Boolean,
    val unsubscribeMethod: UnsubscribeMethod?,
    val sampleSubjects: List<String>,
    val dateRange: DateRange
) : CleaningGroupUi

data class FrequentSenderGroup(
    override val id: String,
    override val title: String,
    override val description: String,
    override val messageCount: Int,
    override val totalSize: Long,
    override val defaultAction: CleaningAction,
    override val type: CleaningGroupType = CleaningGroupType.FREQUENT_SENDERS,
    val senderEmail: String,
    val senderName: String?,
    val dateRange: DateRange
) : CleaningGroupUi

data class AttachmentGroup(
    override val id: String,
    override val title: String,
    override val description: String,
    override val messageCount: Int,
    override val totalSize: Long,
    override val defaultAction: CleaningAction,
    override val type: CleaningGroupType = CleaningGroupType.LARGE_ATTACHMENTS,
    val minSize: Long,
    val maxSize: Long,
    val mimeCategories: List<com.emailapp.core.domain.model.Attachment.MimeCategory>
) : CleaningGroupUi

data class DateGroup(
    override val id: String,
    override val title: String,
    override val description: String,
    override val messageCount: Int,
    override val totalSize: Long,
    override val defaultAction: CleaningAction,
    override val type: CleaningGroupType = CleaningGroupType.OLD_MAIL,
    val olderThan: kotlinx.datetime.Instant,
    val folderId: String?
) : CleaningGroupUi

enum class UnsubscribeMethod {
    LIST_UNSUBSCRIBE_HEADER,
    MAILTO_LINK,
    WEB_FORM,
    UNKNOWN
}

data class DateRange(
    val earliest: kotlinx.datetime.Instant,
    val latest: kotlinx.datetime.Instant
)

enum class CleaningAction {
    UNSUBSCRIBE_AND_ARCHIVE,
    ARCHIVE,
    DELETE,
    MOVE_TO_FOLDER,
    KEEP
}

// ===== Helpers =====

fun formatBytes(bytes: Long): String {
    return when {
        bytes < 1024 -> "${bytes} B"
        bytes < 1024 * 1024 -> "${(bytes / 1024.0).roundToInt()} KB"
        bytes < 1024 * 1024 * 1024 -> String.format("%.1f MB", bytes / (1024.0 * 1024))
        else -> String.format("%.1f GB", bytes / (1024.0 * 1024 * 1024))
    }
}

fun formatRelativeTime(instant: kotlinx.datetime.Instant): String {
    val now = kotlinx.datetime.Instant.now()
    val diff = now.epochMilliseconds - instant.epochMilliseconds
    val minutes = diff / (1000 * 60)
    val hours = minutes / 60
    val days = hours / 24

    return when {
        minutes < 1 -> "just now"
        minutes < 60 -> "${minutes}m ago"
        hours < 24 -> "${hours}h ago"
        days < 7 -> "${days}d ago"
        else -> {
            val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d")
            try {
                java.time.LocalDate.parse(instant.toString().substring(0, 10)).format(formatter)
            } catch (e: Exception) {
                instant.toString().substring(0, 10)
            }
        }
    }
}