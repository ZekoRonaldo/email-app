package com.emailapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailChip(
    modifier: Modifier = Modifier,
    label: String,
    variant: ChipVariant = ChipVariant.FILTER,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onCloseClick: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    colors: EmailChipColors? = null,
    enabled: Boolean = true
) {
    val defaultColors = colors ?: EmailChipColors(variant, selected)
    val textStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight(500))

    val chipModifier = modifier
        .minimumInteractiveComponentSize()
        .padding(horizontal = 12.dp, vertical = 6.dp)

    val content = @Composable {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            leadingIcon?.let {
                androidx.compose.material.Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = defaultColors.contentColor,
                    modifier = Modifier.size(16.dp)
                )
                androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
            }
            Text(
                text = label,
                style = textStyle,
                color = defaultColors.contentColor,
                maxLines = 1,
                overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
            )
            trailingIcon?.let {
                androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
                androidx.compose.material.Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = defaultColors.contentColor,
                    modifier = Modifier.size(16.dp)
                )
            }
            onCloseClick?.let {
                androidx.compose.foundation.layout.Spacer(Modifier.width(4.dp))
                androidx.compose.material.IconButton(
                    onClick = it,
                    modifier = Modifier.size(24.dp).minimumInteractiveComponentSize(),
                    colors = androidx.compose.material3.ButtonDefaults.iconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = defaultColors.contentColor
                    )
                ) {
                    androidx.compose.material.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Close,
                        contentDescription = "Remove",
                        tint = defaultColors.contentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }

    when (variant) {
        ChipVariant.FILTER -> androidx.compose.material3.FilterChip(
            selected = selected,
            onClick = onClick ?: {},
            modifier = chipModifier,
            enabled = enabled,
            colors = ChipDefaults.filterChipColors(
                selectedContainerColor = defaultColors.containerColor,
                unselectedContainerColor = defaultColors.unselectedContainerColor,
                selectedLabelColor = defaultColors.contentColor,
                unselectedLabelColor = defaultColors.contentColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                disabledLabelColor = defaultColors.disabledContentColor,
                borderColor = defaultColors.borderColor
            ),
            shape = RoundedCornerShape(16.dp),
            showDivider = false
        ) {
            content()
        }
        ChipVariant.INPUT -> androidx.compose.material3.InputChip(
            onClick = onClick ?: {},
            modifier = chipModifier,
            enabled = enabled,
            colors = ChipDefaults.inputChipColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                labelColor = defaultColors.contentColor,
                disabledLabelColor = defaultColors.disabledContentColor,
                borderColor = defaultColors.borderColor
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            content()
        }
        ChipVariant.CHOICE -> androidx.compose.material3.ChoiceChip(
            selected = selected,
            onClick = onClick ?: {},
            modifier = chipModifier,
            enabled = enabled,
            colors = ChipDefaults.choiceChipColors(
                selectedContainerColor = defaultColors.containerColor,
                unselectedContainerColor = defaultColors.unselectedContainerColor,
                selectedLabelColor = defaultColors.contentColor,
                unselectedLabelColor = defaultColors.contentColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                disabledLabelColor = defaultColors.disabledContentColor,
                borderColor = defaultColors.borderColor
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            content()
        }
        ChipVariant.ASSIST -> androidx.compose.material3.AssistChip(
            onClick = onClick ?: {},
            modifier = chipModifier,
            enabled = enabled,
            colors = ChipDefaults.assistChipColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                labelColor = defaultColors.contentColor,
                disabledLabelColor = defaultColors.disabledContentColor,
                borderColor = defaultColors.borderColor
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            content()
        }
        ChipVariant.SUGGESTION -> androidx.compose.material3.SuggestionChip(
            onClick = onClick ?: {},
            modifier = chipModifier,
            enabled = enabled,
            colors = ChipDefaults.suggestionChipColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                labelColor = defaultColors.contentColor,
                disabledLabelColor = defaultColors.disabledContentColor,
                borderColor = defaultColors.borderColor
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            content()
        }
    }
}

// ===== Specialized Chips =====

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountChip(
    modifier: Modifier = Modifier,
    account: com.emailapp.core.domain.model.Account,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    showUnreadCount: Boolean = false,
    unreadCount: Int = 0
) {
    val avatarColor = EmailColors.AvatarColors[Math.abs(account.email.hashCode()) % EmailColors.AvatarColors.size]

    EmailChip(
        modifier = modifier,
        label = account.displayName,
        variant = ChipVariant.FILTER,
        selected = selected,
        onClick = onClick,
        leadingIcon = null,
        colors = EmailChipColors(
            containerColor = if (selected) avatarColor.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceContainer,
            unselectedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = if (selected) avatarColor else MaterialTheme.colorScheme.onSurface,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            borderColor = if (selected) avatarColor else MaterialTheme.colorScheme.outlineVariant
        ),
        trailingIcon = if (showUnreadCount && unreadCount > 0) {
            // Custom badge as trailing icon
            null // We'll handle badge separately
        } else null
    ) {
        // Custom content with badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(avatarColor)
            ) {
                Text(
                    text = account.displayName.firstOrNull()?.uppercase() ?? "?",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight(600)),
                    color = Color.White,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.fillMaxSize().wrapContentSize(Alignment.Center)
                )
            }
            androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
            Text(
                text = account.displayName,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight(500)),
                color = if (selected) avatarColor else MaterialTheme.colorScheme.onSurface
            )
            if (showUnreadCount && unreadCount > 0) {
                androidx.compose.foundation.layout.Spacer(Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .background(if (selected) avatarColor else MaterialTheme.colorScheme.primary)
                        .clip(RoundedCornerShape(10.dp))
                ) {
                    Text(
                        text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight(600)),
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabelChip(
    modifier: Modifier = Modifier,
    label: String,
    color: Int,
    onClick: (() -> Unit)? = null,
    onCloseClick: (() -> Unit)? = null,
    showCheck: Boolean = false
) {
    val chipColor = Color(color)

    EmailChip(
        modifier = modifier,
        label = label,
        variant = ChipVariant.INPUT,
        selected = false,
        onClick = onClick,
        onCloseClick = onCloseClick,
        leadingIcon = if (showCheck) androidx.compose.material.icons.Icons.Filled.Check else null,
        colors = EmailChipColors(
            containerColor = chipColor.copy(alpha = 0.15f),
            unselectedContainerColor = chipColor.copy(alpha = 0.15f),
            contentColor = chipColor,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContentColor = chipColor.copy(alpha = 0.5f),
            borderColor = chipColor.copy(alpha = 0.3f)
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnreadCountChip(
    modifier: Modifier = Modifier,
    count: Int,
    maxCount: Int = 99
) {
    if (count <= 0) return

    Box(
        modifier = modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .background(MaterialTheme.colorScheme.primary)
            .clip(RoundedCornerShape(10.dp))
    ) {
        Text(
            text = if (count > maxCount) "$maxCount+" else count.toString(),
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight(600)),
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}

// ===== Variants =====

enum class ChipVariant {
    FILTER, INPUT, CHOICE, ASSIST, SUGGESTION
}

// ===== Color Configuration =====

data class EmailChipColors(
    val containerColor: Color,
    val unselectedContainerColor: Color,
    val contentColor: Color,
    val disabledContainerColor: Color,
    val disabledContentColor: Color,
    val borderColor: Color
) {
    constructor(variant: ChipVariant, selected: Boolean) : this(
        containerColor = when {
            selected && variant == ChipVariant.FILTER -> MaterialTheme.colorScheme.primaryContainer
            selected && variant == ChipVariant.CHOICE -> MaterialTheme.colorScheme.secondaryContainer
            selected -> MaterialTheme.colorScheme.primaryContainer
            variant == ChipVariant.FILTER -> MaterialTheme.colorScheme.surfaceContainer
            variant == ChipVariant.INPUT -> MaterialTheme.colorScheme.surfaceContainer
            variant == ChipVariant.ASSIST -> MaterialTheme.colorScheme.tertiaryContainer
            variant == ChipVariant.SUGGESTION -> MaterialTheme.colorScheme.surfaceContainer
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        unselectedContainerColor = when (variant) {
            ChipVariant.FILTER -> MaterialTheme.colorScheme.surfaceContainer
            ChipVariant.INPUT -> MaterialTheme.colorScheme.surfaceContainer
            ChipVariant.ASSIST -> MaterialTheme.colorScheme.tertiaryContainer
            ChipVariant.SUGGESTION -> MaterialTheme.colorScheme.surfaceContainer
            else -> MaterialTheme.colorScheme.surfaceContainer
        },
        contentColor = when {
            selected && variant == ChipVariant.FILTER -> MaterialTheme.colorScheme.onPrimaryContainer
            selected && variant == ChipVariant.CHOICE -> MaterialTheme.colorScheme.onSecondaryContainer
            selected -> MaterialTheme.colorScheme.onPrimaryContainer
            variant == ChipVariant.ASSIST -> MaterialTheme.colorScheme.onTertiaryContainer
            else -> MaterialTheme.colorScheme.onSurfaceVariant
        },
        disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        borderColor = when {
            selected -> MaterialTheme.colorScheme.primary
            variant == ChipVariant.FILTER -> MaterialTheme.colorScheme.outlineVariant
            else -> MaterialTheme.colorScheme.outlineVariant
        }
    )
}