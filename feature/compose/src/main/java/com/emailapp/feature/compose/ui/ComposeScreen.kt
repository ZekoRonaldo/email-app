package com.emailapp.feature.compose.ui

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
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emailapp.core.designsystem.component.EmailButton
import com.emailapp.core.designsystem.component.EmailComposeField
import com.emailapp.core.designsystem.component.EmailTextField
import com.emailapp.core.designsystem.component.EmailAvatar
import com.emailapp.core.designsystem.theme.Theme
import com.emailapp.core.domain.model.EmailAddress
import com.emailapp.feature.compose.ui.state.ComposeState
import com.emailapp.feature.compose.ui.state.ComposeUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeScreen(
    viewModel: ComposeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onBackClick: () -> Unit,
    onSendClick: () -> Unit,
    onAttachClick: () -> Unit,
    onScheduleClick: () -> Unit,
    onSaveDraftClick: () -> Unit,
    onDiscardClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            ComposeTopAppBar(
                uiState = uiState,
                onBackClick = onBackClick,
                onSendClick = onSendClick,
                onScheduleClick = onScheduleClick,
                onSaveDraftClick = onSaveDraftClick,
                onDiscardClick = onDiscardClick
            )
        },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                ComposeContent(
                    uiState = uiState,
                    onToChange = { viewModel.onToChanged(it) },
                    onCcChange = { viewModel.onCcChanged(it) },
                    onBccChange = { viewModel.onBccChanged(it) },
                    onSubjectChange = { viewModel.onSubjectChanged(it) },
                    onBodyChange = { viewModel.onBodyChanged(it) },
                    onAttachClick = onAttachClick,
                    onFromAccountClick = { viewModel.onFromAccountClick() }
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeTopAppBar(
    uiState: ComposeState,
    onBackClick: () -> Unit,
    onSendClick: () -> Unit,
    onScheduleClick: () -> Unit,
    onSaveDraftClick: () -> Unit,
    onDiscardClick: () -> Unit
) {
    val content = (uiState as? ComposeState.Content)
    val fromAccount = content?.fromAccount

    TopAppBar(
        modifier = Modifier.fillMaxWidth(),
        title = {
            // From account selector
            if (fromAccount != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "From",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    EmailAvatar(
                        name = fromAccount.displayName,
                        email = fromAccount.email,
                        size = 28
                    )
                    Text(
                        text = fromAccount.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                    )
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        navigationIcon = {
            androidx.compose.material.IconButton(
                onClick = onBackClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                androidx.compose.material.Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Close",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        actions = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Attach
                androidx.compose.material.IconButton(
                    onClick = { /* Handled by parent */ },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.AttachFile,
                        contentDescription = "Attach file",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Schedule send
                androidx.compose.material.IconButton(
                    onClick = onScheduleClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = "Schedule send",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Save draft
                androidx.compose.material.IconButton(
                    onClick = onSaveDraftClick,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.Save,
                        contentDescription = "Save draft",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Send
                EmailButton(
                    onClick = onSendClick,
                    label = "Send",
                    variant = com.emailapp.core.designsystem.component.ButtonVariant.FILLED,
                    icon = Icons.Filled.Send,
                    iconPosition = com.emailapp.core.designsystem.component.IconPosition.END,
                    enabled = content?.canSend == true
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
fun ComposeContent(
    uiState: ComposeState,
    onToChange: (List<EmailAddress>) -> Unit,
    onCcChange: (List<EmailAddress>) -> Unit,
    onBccChange: (List<EmailAddress>) -> Unit,
    onSubjectChange: (String) -> Unit,
    onBodyChange: (String) -> Unit,
    onAttachClick: () -> Unit,
    onFromAccountClick: () -> Unit
) {
    val content = (uiState as? ComposeState.Content)
        ?: return

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        // Recipient fields
        EmailComposeField(
            label = "To",
            value = content.to.joinToString(", ") { it.email },
            onValueChange = { text ->
                val addresses = parseEmailAddresses(text)
                onToChange(addresses)
            },
            leadingIcon = Icons.Filled.Person,
            chips = content.to.map { EmailAddressChip(email = it.email, name = it.name) },
            onChipClick = { /* Show contact details */ },
            onChipRemove = { chip ->
                val filtered = content.to.filter { it.email != chip.email }
                onToChange(filtered)
            },
            error = content.toError
        )

        EmailComposeField(
            label = "Cc",
            value = content.cc.joinToString(", ") { it.email },
            onValueChange = { text ->
                val addresses = parseEmailAddresses(text)
                onCcChange(addresses)
            },
            leadingIcon = Icons.Filled.PersonAdd,
            chips = content.cc.map { EmailAddressChip(email = it.email, name = it.name) },
            onChipRemove = { chip ->
                val filtered = content.cc.filter { it.email != chip.email }
                onCcChange(filtered)
            }
        )

        EmailComposeField(
            label = "Bcc",
            value = content.bcc.joinToString(", ") { it.email },
            onValueChange = { text ->
                val addresses = parseEmailAddresses(text)
                onBccChange(addresses)
            },
            leadingIcon = Icons.Filled.VisibilityOff,
            chips = content.bcc.map { EmailAddressChip(email = it.email, name = it.name) },
            onChipRemove = { chip ->
                val filtered = content.bcc.filter { it.email != chip.email }
                onBccChange(filtered)
            }
        )

        // Subject
        EmailTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            value = content.subject,
            onValueChange = onSubjectChange,
            placeholder = "Subject",
            leadingIcon = Icons.Filled.Subject,
            error = content.subjectError,
            singleLine = true
        )

        androidx.compose.foundation.layout.Divider(
            color = MaterialTheme.colorScheme.outlineVariant,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        // Body editor
        EmailBodyEditor(
            value = content.bodyText ?: "",
            onValueChange = onBodyChange,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        )

        // Attachments preview
        if (content.attachments.isNotEmpty()) {
            AttachmentsPreview(
                attachments = content.attachments,
                onRemove = { attachment ->
                    // viewModel.onAttachmentRemoved(attachment)
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailBodyEditor(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }

    androidx.compose.material3.TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .background(MaterialTheme.colorScheme.surface)
            .clip(RoundedCornerShape(8.dp)),
        singleLine = false,
        maxLines = Int.MAX_VALUE,
        textStyle = com.emailapp.core.designsystem.theme.EmailTextStyles.MessageBody,
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            imeAction = ImeAction.None,
            keyboardType = KeyboardType.Text
        ),
        colors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
            containerColor = MaterialTheme.colorScheme.surface,
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            inputColor = MaterialTheme.colorScheme.onSurface,
            disabledInputColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            cursorColor = MaterialTheme.colorScheme.primary,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            disabledBorderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f)
        ),
        placeholder = { Text("Start typing...", style = com.emailapp.core.designsystem.theme.EmailTextStyles.MessageBody) }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttachmentsPreview(
    attachments: List<EmailAttachmentPreview>,
    onRemove: (EmailAttachmentPreview) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Attachments (${attachments.size})",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            attachments.forEach { attachment ->
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(80.dp)
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        androidx.compose.material.Icon(
                            imageVector = Icons.Filled.InsertDriveFile,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = attachment.filename,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

data class EmailAttachmentPreview(
    val id: String,
    val filename: String,
    val mimeType: String,
    val size: Long
)

// ===== Helpers =====

fun parseEmailAddresses(input: String): List<EmailAddress> {
    return input.split(",")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .map { EmailAddress.parse(it) }
}

data class EmailAddressChip(
    val email: String,
    val name: String?
)