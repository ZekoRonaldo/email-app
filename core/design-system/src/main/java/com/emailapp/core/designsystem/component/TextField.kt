package com.emailapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardType
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.em

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    trailingIconClick: (() -> Unit)? = null,
    error: String? = null,
    helperText: String? = null,
    isEnabled: Boolean = true,
    isReadOnly: Boolean = false,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: androidx.compose.ui.text.input.KeyboardActions = androidx.compose.ui.text.input.KeyboardActions(),
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    colors: EmailTextFieldColors? = null
) {
    val defaultColors = colors ?: EmailTextFieldColors()
    val focusRequester = remember { FocusRequester() }
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }

    val state = androidx.compose.material3.TextFieldState(
        value = value,
        onValueChange = onValueChange
    )

    val containerColors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
        containerColor = defaultColors.containerColor,
        disabledContainerColor = defaultColors.disabledContainerColor,
        focusedContainerColor = defaultColors.focusedContainerColor,
        errorContainerColor = defaultColors.errorContainerColor,
        labelColor = defaultColors.labelColor,
        disabledLabelColor = defaultColors.disabledLabelColor,
        focusedLabelColor = defaultColors.focusedLabelColor,
        placeholderColor = defaultColors.placeholderColor,
        disabledPlaceholderColor = defaultColors.disabledPlaceholderColor,
        inputColor = defaultColors.inputColor,
        disabledInputColor = defaultColors.disabledInputColor,
        leadingIconColor = defaultColors.leadingIconColor,
        disabledLeadingIconColor = defaultColors.disabledLeadingIconColor,
        trailingIconColor = defaultColors.trailingIconColor,
        disabledTrailingIconColor = defaultColors.disabledTrailingIconColor,
        cursorColor = defaultColors.cursorColor,
        errorColor = defaultColors.errorColor,
        supportingTextColor = defaultColors.supportingTextColor,
        disabledSupportingTextColor = defaultColors.disabledSupportingTextColor,
        borderColor = defaultColors.borderColor,
        focusedBorderColor = defaultColors.focusedBorderColor,
        errorBorderColor = defaultColors.errorBorderColor,
        disabledBorderColor = defaultColors.disabledBorderColor
    )

    androidx.compose.material3.TextField(
        state = state,
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize(),
        label = label?.let { { Text(it, style = MaterialTheme.typography.labelMedium, color = containerColors.labelColor()) } },
        placeholder = placeholder?.let { { Text(it, style = textStyle.copy(color = containerColors.placeholderColor()), maxLines = 1) } },
        leadingIcon = leadingIcon?.let { { androidx.compose.material.Icon(it, contentDescription = null, tint = containerColors.leadingIconColor()) } },
        trailingIcon = trailingIcon?.let {
            {
                if (trailingIconClick != null) {
                    androidx.compose.material.IconButton(
                        onClick = trailingIconClick,
                        modifier = Modifier.size(24.dp).minimumInteractiveComponentSize(),
                        colors = androidx.compose.material3.ButtonDefaults.iconButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = containerColors.trailingIconColor()
                        )
                    ) {
                        androidx.compose.material.Icon(it, contentDescription = null, tint = containerColors.trailingIconColor())
                    }
                } else {
                    androidx.compose.material.Icon(it, contentDescription = null, tint = containerColors.trailingIconColor())
                }
            }
        },
        isError = error != null,
        supportingText = error?.let { { Text(it, style = MaterialTheme.typography.bodySmall, color = containerColors.errorColor()) } }
            ?: helperText?.let { { Text(it, style = MaterialTheme.typography.bodySmall, color = containerColors.supportingTextColor()) } },
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        textStyle = textStyle,
        colors = containerColors,
        interactionSource = interactionSource
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailOutlinedTextField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String? = null,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    trailingIconClick: (() -> Unit)? = null,
    error: String? = null,
    helperText: String? = null,
    isEnabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: androidx.compose.ui.text.input.KeyboardActions = androidx.compose.ui.text.input.KeyboardActions(),
    visualTransformation: VisualTransformation = VisualTransformation.None,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge
) {
    val containerColors = androidx.compose.material3.TextFieldDefaults.outlinedTextFieldColors(
        containerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surface,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        errorContainerColor = MaterialTheme.colorScheme.errorContainer,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        inputColor = MaterialTheme.colorScheme.onSurface,
        disabledInputColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        cursorColor = MaterialTheme.colorScheme.primary,
        errorColor = MaterialTheme.colorScheme.error,
        supportingTextColor = MaterialTheme.colorScheme.error,
        disabledSupportingTextColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
        borderColor = MaterialTheme.colorScheme.outline,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        errorBorderColor = MaterialTheme.colorScheme.error,
        disabledBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.38f)
    )

    androidx.compose.material3.OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize(),
        label = label?.let { { Text(it, style = MaterialTheme.typography.labelMedium, color = containerColors.labelColor()) } },
        placeholder = placeholder?.let { { Text(it, style = textStyle.copy(color = containerColors.placeholderColor()), maxLines = 1) } },
        leadingIcon = leadingIcon?.let { { androidx.compose.material.Icon(it, contentDescription = null, tint = containerColors.leadingIconColor()) } },
        trailingIcon = trailingIcon?.let {
            {
                if (trailingIconClick != null) {
                    androidx.compose.material.IconButton(
                        onClick = trailingIconClick,
                        modifier = Modifier.size(24.dp).minimumInteractiveComponentSize(),
                        colors = androidx.compose.material3.ButtonDefaults.iconButtonColors(
                            containerColor = Color.Transparent,
                            contentColor = containerColors.trailingIconColor()
                        )
                    ) {
                        androidx.compose.material.Icon(it, contentDescription = null, tint = containerColors.trailingIconColor())
                    }
                } else {
                    androidx.compose.material.Icon(it, contentDescription = null, tint = containerColors.trailingIconColor())
                }
            }
        },
        isError = error != null,
        supportingText = error?.let { { Text(it, style = MaterialTheme.typography.bodySmall, color = containerColors.errorColor()) } }
            ?: helperText?.let { { Text(it, style = MaterialTheme.typography.bodySmall, color = containerColors.supportingTextColor()) } },
        singleLine = singleLine,
        maxLines = maxLines,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        textStyle = textStyle,
        colors = containerColors,
        enabled = isEnabled
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailSearchField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Search emails...",
    onSearchClick: (() -> Unit)? = null,
    onFilterClick: (() -> Unit)? = null,
    isExpanded: Boolean = false
) {
    val context = LocalContext.current
    val focusRequester = remember { FocusRequester() }

    val textStyle = MaterialTheme.typography.bodyLarge
    val hintStyle = textStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))

    val containerColors = androidx.compose.material3.TextFieldDefaults.textFieldColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
        inputColor = MaterialTheme.colorScheme.onSurface,
        leadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        trailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = MaterialTheme.colorScheme.primary,
        borderColor = Color.Transparent,
        focusedBorderColor = Color.Transparent
    )

    androidx.compose.material3.TextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .minimumInteractiveComponentSize(),
        leadingIcon = {
            androidx.compose.material.Icon(
                imageVector = androidx.compose.material.icons.Icons.Filled.Search,
                contentDescription = "Search",
                tint = containerColors.leadingIconColor()
            )
        },
        trailingIcon = {
            if (onFilterClick != null) {
                androidx.compose.material.IconButton(
                    onClick = onFilterClick,
                    modifier = Modifier.size(24.dp).minimumInteractiveComponentSize(),
                    colors = androidx.compose.material3.ButtonDefaults.iconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = containerColors.trailingIconColor()
                    )
                ) {
                    androidx.compose.material.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Tune,
                        contentDescription = "Filters",
                        tint = containerColors.trailingIconColor()
                    )
                }
            } else if (onSearchClick != null && value.isNotBlank()) {
                androidx.compose.material.IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.size(24.dp).minimumInteractiveComponentSize(),
                    colors = androidx.compose.material3.ButtonDefaults.iconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = containerColors.trailingIconColor()
                    )
                ) {
                    androidx.compose.material.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Close,
                        contentDescription = "Clear",
                        tint = containerColors.trailingIconColor()
                    )
                }
            }
        },
        singleLine = true,
        textStyle = textStyle,
        colors = containerColors,
        keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Search),
        keyboardActions = androidx.compose.ui.text.input.KeyboardActions(
            onSearch = { onSearchClick?.invoke() }
        )
    )
}

// ===== Color Configuration =====

data class EmailTextFieldColors(
    val containerColor: Color = MaterialTheme.colorScheme.surfaceContainer,
    val disabledContainerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    val focusedContainerColor: Color = MaterialTheme.colorScheme.surface,
    val errorContainerColor: Color = MaterialTheme.colorScheme.errorContainer,
    val labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    val disabledLabelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
    val focusedLabelColor: Color = MaterialTheme.colorScheme.primary,
    val placeholderColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
    val disabledPlaceholderColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
    val inputColor: Color = MaterialTheme.colorScheme.onSurface,
    val disabledInputColor: Color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
    val leadingIconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    val disabledLeadingIconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
    val trailingIconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    val disabledTrailingIconColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
    val cursorColor: Color = MaterialTheme.colorScheme.primary,
    val errorColor: Color = MaterialTheme.colorScheme.error,
    val supportingTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    val disabledSupportingTextColor: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
    val borderColor: Color = MaterialTheme.colorScheme.outlineVariant,
    val focusedBorderColor: Color = MaterialTheme.colorScheme.primary,
    val errorBorderColor: Color = MaterialTheme.colorScheme.error,
    val disabledBorderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.38f)
)

// ===== Specialized Fields =====

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailComposeField(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    leadingIcon: ImageVector? = null,
    chips: List<EmailAddressChip> = emptyList(),
    onChipClick: ((EmailAddressChip) -> Unit)? = null,
    onChipRemove: ((EmailAddressChip) -> Unit)? = null,
    error: String? = null,
    isEnabled: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Label
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight(500)),
            color = MaterialTheme.colorScheme.onSurface
        )

        // Field with chips
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surfaceContainer)
                .clip(RoundedCornerShape(8.dp))
                .border(1.dp, if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column {
                if (chips.isNotEmpty()) {
                    androidx.compose.foundation.layout.FlowRow(
                        modifier = Modifier.padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        chips.forEach { chip ->
                            EmailAddressChipView(
                                chip = chip,
                                onClick = { onChipClick?.invoke(chip) },
                                onRemove = { onChipRemove?.invoke(chip) }
                            )
                        }
                    }
                    androidx.compose.foundation.layout.Divider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }

                EmailTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    value = value,
                    onValueChange = onValueChange,
                    leadingIcon = leadingIcon,
                    error = error,
                    singleLine = true,
                    isEnabled = isEnabled,
                    colors = EmailTextFieldColors(
                        containerColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        borderColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        errorBorderColor = Color.Transparent
                    )
                )
            }
        }
    }
}

@Composable
fun EmailAddressChipView(
    chip: EmailAddressChip,
    onClick: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null
) {
    val color = ChipColor(chip.email)

    Box(
        modifier = Modifier
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .background(color.copy(alpha = 0.15f))
            .clip(RoundedCornerShape(16.dp))
            .fillMaxWidth(false),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .minimumInteractiveComponentSize(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = chip.name ?: chip.email,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight(500)),
                color = color,
                maxLines = 1,
                overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
            )
            if (onRemove != null) {
                androidx.compose.material.IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(20.dp).minimumInteractiveComponentSize(),
                    colors = androidx.compose.material3.ButtonDefaults.iconButtonColors(
                        containerColor = Color.Transparent,
                        contentColor = color
                    )
                ) {
                    androidx.compose.material.Icon(
                        imageVector = androidx.compose.material.icons.Icons.Filled.Close,
                        contentDescription = "Remove",
                        tint = color,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    )
}

data class EmailAddressChip(
    val email: String,
    val name: String?
)

fun ChipColor(email: String): Color {
    return EmailColors.AvatarColors[Math.abs(email.hashCode()) % EmailColors.AvatarColors.size]
}