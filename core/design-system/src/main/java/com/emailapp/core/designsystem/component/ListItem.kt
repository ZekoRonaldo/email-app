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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null,
    title: String,
    subtitle: String? = null,
    metadata: String? = null,
    trailing: @Composable (() -> Unit)? = null,
    isSelected: Boolean = false,
    isActivated: Boolean = false,
    divider: Boolean = true,
    padding: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable (() -> Unit)? = null
) {
    val backgroundColor = when {
        isSelected -> MaterialTheme.colorScheme.primaryContainer
        isActivated -> MaterialTheme.colorScheme.surfaceContainerHigh
        else -> MaterialTheme.colorScheme.surface
    }

    val contentColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }

    val modifier_ = modifier
        .fillMaxWidth()
        .padding(horizontal = padding)
        .background(backgroundColor)
        .then(
            if (onClick != null || onLongClick != null) {
                Modifier
                    .fillMaxWidth()
                    .combinedClickable(
                        onClick = onClick,
                        onLongClick = onLongClick
                    )
            } else {
                Modifier
            }
        )

    Box(modifier = modifier_) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            leading?.invoke()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = contentColor,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                )
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                    )
                }
                metadata?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                    )
                }
                content?.invoke()
            }

            trailing?.invoke()
        }

        if (divider) {
            androidx.compose.foundation.layout.Divider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 72.dp) // Align with content after leading
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailTwoLineListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null,
    title: String,
    subtitle: String,
    trailing: @Composable (() -> Unit)? = null,
    isSelected: Boolean = false,
    divider: Boolean = true
) {
    EmailListItem(
        modifier = modifier,
        onClick = onClick,
        leading = leading,
        title = title,
        subtitle = subtitle,
        trailing = trailing,
        isSelected = isSelected,
        divider = divider
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailThreeLineListItem(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    leading: @Composable (() -> Unit)? = null,
    title: String,
    subtitle: String,
    metadata: String,
    trailing: @Composable (() -> Unit)? = null,
    isSelected: Boolean = false,
    divider: Boolean = true
) {
    EmailListItem(
        modifier = modifier,
        onClick = onClick,
        leading = leading,
        title = title,
        subtitle = subtitle,
        metadata = metadata,
        trailing = trailing,
        isSelected = isSelected,
        divider = divider
    )
}

// ===== Settings List Items =====

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsListItem(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    trailingContent: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    isEnabled: Boolean = true
) {
    EmailListItem(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        onClick = onClick,
        leading = leadingIcon?.let {
            {
                androidx.compose.material.Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = title,
        subtitle = subtitle,
        trailing = trailingContent,
        isEnabled = isEnabled,
        divider = true
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSwitchItem(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isEnabled: Boolean = true
) {
    SettingsListItem(
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        leadingIcon = leadingIcon,
        trailingContent = {
            androidx.compose.material3.Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = isEnabled,
                colors = androidx.compose.material3.SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                    uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsNavigationItem(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String? = null,
    leadingIcon: ImageVector? = null,
    onClick: () -> Unit,
    isEnabled: Boolean = true
) {
    SettingsListItem(
        modifier = modifier,
        title = title,
        subtitle = subtitle,
        leadingIcon = leadingIcon,
        trailingContent = {
            androidx.compose.material.Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(24.dp)
            )
        },
        onClick = onClick,
        isEnabled = isEnabled
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDivider(modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Divider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSectionHeader(
    modifier: Modifier = Modifier,
    title: String
) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight(500),
            letterSpacing = 0.5.sp
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    )
}