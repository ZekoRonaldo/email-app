package com.emailapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DialogProperties
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable (() -> Unit),
    dismissButton: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    properties: DialogProperties = DialogProperties(
        usePlatformDefaultWidth = false
    ),
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(16.dp)
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = confirmButton,
        dismissButton = dismissButton,
        title = title,
        text = text,
        icon = icon,
        properties = properties,
        shape = shape,
        containerColor = MaterialTheme.colorScheme.surface,
        titleTextStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight(600)),
        textTextStyle = MaterialTheme.typography.bodyMedium,
        confirmButtonColor = MaterialTheme.colorScheme.primary,
        confirmButtonContentColor = MaterialTheme.colorScheme.onPrimary,
        dismissButtonColor = MaterialTheme.colorScheme.surfaceContainer,
        dismissButtonContentColor = MaterialTheme.colorScheme.onSurface
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailConfirmationDialog(
    onDismissRequest: () -> Unit,
    onConfirm: () -> Unit,
    title: String,
    message: String,
    confirmText: String = "Confirm",
    dismissText: String = "Cancel",
    isDestructive: Boolean = false,
    icon: @Composable (() -> Unit)? = null
) {
    val confirmColor = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val confirmContentColor = if (isDestructive) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onPrimary

    EmailAlertDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            EmailButton(
                onClick = { onConfirm(); onDismissRequest() },
                label = confirmText,
                variant = if (isDestructive) ButtonVariant.FILLED else ButtonVariant.FILLED,
                colors = EmailButtonColors(
                    containerColor = confirmColor,
                    disabledContainerColor = confirmColor.copy(alpha = 0.38f),
                    contentColor = confirmContentColor,
                    disabledContentColor = confirmContentColor.copy(alpha = 0.38f)
                )
            )
        },
        dismissButton = {
            EmailButton(
                onClick = onDismissRequest,
                label = dismissText,
                variant = ButtonVariant.TEXT
            )
        },
        title = { Text(text = title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center) },
        text = { Text(text = message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center) },
        icon = icon
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailBottomSheet(
    sheetState: androidx.compose.material3.BottomSheetState,
    sheetContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.material3.BottomSheet(
        sheetState = sheetState,
        modifier = modifier,
        sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        content = sheetContent
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailModalBottomSheetLayout(
    sheetState: androidx.compose.material3.BottomSheetState,
    sheetContent: @Composable () -> Unit,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.ModalBottomSheetLayout(
        sheetState = sheetState,
        sheetContent = { EmailBottomSheet(sheetState, sheetContent) },
        sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        content = content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailActionSheet(
    sheetState: androidx.compose.material3.BottomSheetState,
    title: String,
    actions: List<ActionSheetItem>,
    onDismiss: () -> Unit
) {
    EmailBottomSheet(sheetState) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            androidx.compose.foundation.layout.Divider(
                color = MaterialTheme.colorScheme.outlineVariant
            )
            actions.forEach { action ->
                EmailButton(
                    onClick = {
                        action.onClick()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = action.label,
                    variant = action.variant,
                    leadingIcon = action.icon,
                    fullWidth = true
                )
            }
            EmailButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth(),
                label = "Cancel",
                variant = ButtonVariant.TEXT,
                fullWidth = true
            )
        }
    }
}

data class ActionSheetItem(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    val variant: ButtonVariant = ButtonVariant.FILLED,
    val onClick: () -> Unit
)

// ===== Toast/Snackbar =====

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailSnackbarHost() {
    androidx.compose.material3.SnackbarHost(
        hostState = remember { androidx.compose.material3.SnackbarHostState() }
    ) { data ->
        androidx.compose.material3.Snackbar(
            snackbarData = data,
            containerColor = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            actionColor = MaterialTheme.colorScheme.primaryContainer,
            dismissActionColor = MaterialTheme.colorScheme.inverseOnSurface,
            shape = RoundedCornerShape(8.dp)
        )
    }
}

// ===== Loading/Empty/Error States =====

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailEmptyState(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
    action: @Composable (() -> Unit)? = null
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            androidx.compose.material.Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(64.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            action?.invoke()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailLoadingState(
    modifier: Modifier = Modifier,
    message: String? = null
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(40.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp
            )
            message?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailErrorState(
    modifier: Modifier = Modifier,
    title: String,
    message: String,
    retryAction: (() -> Unit)? = null,
    retryLabel: String = "Retry"
) {
    EmailEmptyState(
        modifier = modifier,
        icon = androidx.compose.material.icons.Icons.Filled.ErrorOutline,
        title = title,
        message = message,
        action = retryAction?.let {
            {
                EmailButton(
                    onClick = it,
                    label = retryLabel,
                    variant = ButtonVariant.OUTLINED
                )
            }
        }
    )
}

// ===== Pull to Refresh =====

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailPullRefresh(
    state: androidx.compose.material3.PullRefreshState,
    refreshing: androidx.compose.material3.PullRefreshIndicator,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.PullRefreshContainer(
        state = state,
        refreshing = refreshing,
        modifier = Modifier.fillMaxSize()
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun rememberEmailPullRefreshState(
    onRefresh: () -> Unit
): androidx.compose.material3.PullRefreshState {
    return androidx.compose.material3.rememberPullRefreshState(
        refreshingOffset = 80.dp,
        onRefresh = onRefresh
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailPullRefreshIndicator(
    state: androidx.compose.material3.PullRefreshState,
    refreshing: androidx.compose.material3.PullRefreshIndicator
) {
    androidx.compose.material3.PullRefreshIndicator(
        state = state,
        refreshing = refreshing,
        modifier = Modifier.padding(top = 8.dp)
    )
}