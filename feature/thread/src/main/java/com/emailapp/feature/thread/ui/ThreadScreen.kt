package com.emailapp.feature.thread.ui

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Attachment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material.icons.filled.StarBorder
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
import com.emailapp.core.designsystem.component.EmailChip
import com.emailapp.core.designsystem.component.EmailEmptyState
import com.emailapp.core.designsystem.theme.Theme
import com.emailapp.core.domain.model.EmailAddress
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.model.Attachment
import com.emailapp.feature.thread.ui.state.ThreadState
import com.emailapp.feature.thread.ui.state.ThreadUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadScreen(
    viewModel: ThreadViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    threadId: String,
    onBackClick: () -> Unit,
    onReplyClick: (Message) -> Unit,
    onReplyAllClick: (Message) -> Unit,
    onForwardClick: (Message) -> Unit,
    onAttachmentClick: (Attachment) -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            ThreadTopAppBar(
                uiState = uiState,
                onBackClick = onBackClick,
                onReplyClick = { viewModel.onReply() },
                onReplyAllClick = { viewModel.onReplyAll() },
                onForwardClick = { viewModel.onForward() },
                onMoreClick = { viewModel.onMoreOptions() }
            )
        },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (uiState) {
                    is ThreadState.Loading -> {
                        com.emailapp.core.designsystem.component.EmailLoadingState(message = uiState.message)
                    }
                    is ThreadState.Error -> {
                        com.emailapp.core.designsystem.component.EmailErrorState(
                            title = "Unable to load thread",
                            message = uiState.message,
                            retryAction = { viewModel.loadThread() }
                        )
                    }
                    is ThreadState.Content -> {
                        ThreadContent(
                            uiState = uiState,
                            onReplyClick = onReplyClick,
                            onReplyAllClick = onReplyAllClick,
                            onForwardClick = onForwardClick,
                            onAttachmentClick = onAttachmentClick
                        )
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ThreadTopAppBar(
    uiState: ThreadState,
    onBackClick: () -> Unit,
    onReplyClick: () -> Unit,
    onReplyAllClick: () -> Unit,
    onForwardClick: () -> Unit,
    onMoreClick: () -> Unit
) {
    val content = (uiState as? ThreadState.Content)
    val thread = content?.thread

    TopAppBar(
        modifier = Modifier.fillMaxWidth(),
        title = {
            if (thread != null) {
                Text(
                    text = thread.subject,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                )
            }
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
                // Flag
                androidx.compose.material.IconButton(
                    onClick = { /* Toggle flag */ },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.Flag,
                        contentDescription = "Flag",
                        tint = if (thread?.isFlagged == true) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Star
                androidx.compose.material.IconButton(
                    onClick = { /* Toggle star */ },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.StarBorder,
                        contentDescription = "Star",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Reply
                androidx.compose.material.IconButton(
                    onClick = onReplyClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.Reply,
                        contentDescription = "Reply",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // More
                androidx.compose.material.IconButton(
                    onClick = onMoreClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "More options",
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
fun ThreadContent(
    uiState: ThreadState.Content,
    onReplyClick: (Message) -> Unit,
    onReplyAllClick: (Message) -> Unit,
    onForwardClick: (Message) -> Unit,
    onAttachmentClick: (Attachment) -> Unit
) {
    val thread = uiState.thread
    val messages = uiState.messages

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        items(messages) { message ->
            MessageCard(
                message = message,
                isFirst = message == messages.first(),
                isLast = message == messages.last(),
                onReplyClick = { onReplyClick(message) },
                onReplyAllClick = { onReplyAllClick(message) },
                onForwardClick = { onForwardClick(message) },
                onAttachmentClick = onAttachmentClick
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageCard(
    message: Message,
    isFirst: Boolean,
    isLast: Boolean,
    onReplyClick: () -> Unit,
    onReplyAllClick: () -> Unit,
    onForwardClick: () -> Unit,
    onAttachmentClick: (Attachment) -> Unit
) {
    val isFromMe = message.isFromMe("") // Would pass current account email

    EmailCard(
        variant = com.emailapp.core.designsystem.component.CardVariant.ELEVATED,
        padding = 0.dp
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Message header
            MessageHeader(message = message, isFromMe = isFromMe)

            // Message body
            if (message.bodyText != null && message.bodyText!.isNotBlank()) {
                Text(
                    text = message.bodyText!!,
                    style = com.emailapp.core.designsystem.theme.EmailTextStyles.MessageBody,
                    color = MaterialTheme.colorScheme.onSurface
                )
            } else if (message.bodyHtml != null && message.bodyHtml!.isNotBlank()) {
                // In production, use HTML rendering (e.g., Markwon or WebView)
                Text(
                    text = message.bodyHtml!!,
                    style = com.emailapp.core.designsystem.theme.EmailTextStyles.MessageBody,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Attachments
            if (message.hasAttachments) {
                AttachmentsSection(
                    attachments = message.attachments ?: emptyList(),
                    onAttachmentClick = onAttachmentClick
                )
            }

            // Action bar (for last message or all messages)
            if (isLast || isFromMe) {
                MessageActionBar(
                    onReplyClick = onReplyClick,
                    onReplyAllClick = onReplyAllClick,
                    onForwardClick = onForwardClick
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageHeader(
    message: Message,
    isFromMe: Boolean
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Sender row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            EmailAvatar(
                name = message.sender.name,
                email = message.sender.email,
                size = 40
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isFromMe) "You" else (message.sender.name ?: message.sender.email),
                        style = com.emailapp.core.designsystem.theme.EmailTextStyles.MessageHeaderSender,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = formatDateTime(message.receivedAt),
                        style = com.emailapp.core.designsystem.theme.EmailTextStyles.MessageHeaderDate,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (message.to.isNotEmpty() || message.cc.isNotEmpty()) {
                    Text(
                        text = formatRecipients(message.to, message.cc),
                        style = com.emailapp.core.designsystem.theme.EmailTextStyles.MessageHeaderRecipient,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Subject (only for first message or if different)
        if (isFirst) {
            Text(
                text = message.subject,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentsSection(
    attachments: List<Attachment>,
    onAttachmentClick: (Attachment) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        androidx.compose.foundation.layout.Divider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = 1.dp
        )

        Text(
            text = "Attachments (${attachments.size})",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        attachments.forEach { attachment ->
            AttachmentRow(
                attachment = attachment,
                onClick = { onAttachmentClick(attachment) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentRow(
    attachment: Attachment,
    onClick: () -> Unit
) {
    val icon = when (attachment.mimeCategory) {
        Attachment.MimeCategory.IMAGE -> Icons.Filled.Image
        Attachment.MimeCategory.PDF -> Icons.Filled.PictureAsPdf
        Attachment.MimeCategory.DOCUMENT -> Icons.Filled.Description
        Attachment.MimeCategory.TEXT -> Icons.Filled.TextSnippet
        Attachment.MimeCategory.VIDEO -> Icons.Filled.Videocam
        Attachment.MimeCategory.AUDIO -> Icons.Filled.Audiotrack
        else -> Icons.Filled.InsertDriveFile
    }

    val color = when (attachment.mimeCategory) {
        Attachment.MimeCategory.IMAGE -> MaterialTheme.colorScheme.tertiary
        Attachment.MimeCategory.PDF -> MaterialTheme.colorScheme.error
        else -> MaterialTheme.colorScheme.primary
    }

    androidx.compose.material3.Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        onClick = onClick,
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            androidx.compose.material.Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp)
            )

            Column(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = attachment.filename,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                )
                Text(
                    text = "${attachment.formattedSize} • ${attachment.mimeType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (attachment.downloadStatus == Attachment.DownloadStatus.DOWNLOADED) {
                androidx.compose.material.Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Downloaded",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            } else if (attachment.downloadStatus == Attachment.DownloadStatus.DOWNLOADING) {
                com.emailapp.core.designsystem.component.CircularProgressIndicator(size = 20.dp)
            } else {
                androidx.compose.material.Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = "Download",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageActionBar(
    onReplyClick: () -> Unit,
    onReplyAllClick: () -> Unit,
    onForwardClick: () -> Unit
) {
    androidx.compose.foundation.layout.Divider(
        color = MaterialTheme.colorScheme.outlineVariant,
        thickness = 1.dp
    )

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        EmailButton(
            onClick = onReplyClick,
            label = "Reply",
            variant = com.emailapp.core.designsystem.component.ButtonVariant.OUTLINED,
            icon = Icons.Filled.Reply
        )
        EmailButton(
            onClick = onReplyAllClick,
            label = "Reply all",
            variant = com.emailapp.core.designsystem.component.ButtonVariant.OUTLINED,
            icon = Icons.Filled.ArrowForward
        )
        EmailButton(
            onClick = onForwardClick,
            label = "Forward",
            variant = com.emailapp.core.designsystem.component.ButtonVariant.OUTLINED,
            icon = Icons.Filled.ArrowForward
        )
    }
}

// ===== Helpers =====

fun formatDateTime(instant: kotlinx.datetime.Instant): String {
    val formatter = java.time.format.DateTimeFormatter.ofPattern("EEE, MMM d, yyyy 'at' h:mm a")
    return try {
        java.time.ZonedDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(instant.epochMilliseconds),
            java.time.ZoneId.systemDefault()
        ).format(formatter)
    } catch (e: Exception) {
        instant.toString()
    }
}

fun formatRecipients(to: List<EmailAddress>, cc: List<EmailAddress>): String {
    val parts = mutableListOf<String>()
    if (to.isNotEmpty()) {
        parts.add("To: ${to.joinToString(", ") { it.name ?: it.email }}")
    }
    if (cc.isNotEmpty()) {
        parts.add("Cc: ${cc.joinToString(", ") { it.name ?: it.email }}")
    }
    return parts.joinToString("\n")
}