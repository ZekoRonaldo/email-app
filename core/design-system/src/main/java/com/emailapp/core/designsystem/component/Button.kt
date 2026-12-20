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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.unit.em

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: String,
    variant: ButtonVariant = ButtonVariant.FILLED,
    icon: ImageVector? = null,
    iconPosition: IconPosition = IconPosition.START,
    fullWidth: Boolean = false,
    loading: Boolean = false,
    colors: EmailButtonColors? = null
) {
    val defaultColors = colors ?: EmailButtonColors(variant)
    val textStyle = MaterialTheme.typography.labelLarge.copy(
        fontWeight = FontWeight(600),
        letterSpacing = 0.5.sp
    )

    val buttonModifier = modifier
        .fillMaxWidth(fullWidth)
        .minimumInteractiveComponentSize()
        .padding(horizontal = 16.dp, vertical = 10.dp)

    val content = @Composable {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = defaultColors.contentColor,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (icon != null && iconPosition == IconPosition.START) {
                    Icon(icon, contentDescription = null, tint = defaultColors.contentColor)
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                }
                Text(
                    text = label,
                    style = textStyle,
                    color = defaultColors.contentColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                )
                if (icon != null && iconPosition == IconPosition.END) {
                    androidx.compose.foundation.layout.Spacer(Modifier.width(8.dp))
                    Icon(icon, contentDescription = null, tint = defaultColors.contentColor)
                }
            }
        }
    }

    when (variant) {
        ButtonVariant.FILLED -> androidx.compose.material3.Button(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = ButtonDefaults.buttonColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                contentColor = defaultColors.contentColor,
                disabledContentColor = defaultColors.disabledContentColor
            ),
            shape = RoundedCornerShape(8.dp),
            content = content
        )
        ButtonVariant.OUTLINED -> androidx.compose.material3.OutlinedButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                contentColor = defaultColors.contentColor,
                disabledContentColor = defaultColors.disabledContentColor,
                borderColor = defaultColors.borderColor
            ),
            shape = RoundedCornerShape(8.dp),
            border = androidx.compose.foundation.border.BorderStroke(1.dp, defaultColors.borderColor),
            content = content
        )
        ButtonVariant.TEXT -> androidx.compose.material3.TextButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = ButtonDefaults.textButtonColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                contentColor = defaultColors.contentColor,
                disabledContentColor = defaultColors.disabledContentColor
            ),
            shape = RoundedCornerShape(8.dp),
            content = content
        )
        ButtonVariant.ELEVATED -> androidx.compose.material3.ElevatedButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = ButtonDefaults.elevatedButtonColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                contentColor = defaultColors.contentColor,
                disabledContentColor = defaultColors.disabledContentColor
            ),
            shape = RoundedCornerShape(8.dp),
            elevation = ButtonDefaults.elevatedButtonElevation(
                enabled = 1.dp,
                pressed = 2.dp,
                focused = 2.dp,
                hovered = 1.dp,
                disabled = 0.dp
            ),
            content = content
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector,
    contentDescription: String,
    variant: IconButtonVariant = IconButtonVariant.STANDARD,
    size: Int = 40,
    colors: EmailIconButtonColors? = null
) {
    val defaultColors = colors ?: EmailIconButtonColors(variant)
    val buttonModifier = modifier.size(size.dp).minimumInteractiveComponentSize()

    when (variant) {
        IconButtonVariant.STANDARD -> androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = ButtonDefaults.iconButtonColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                contentColor = defaultColors.contentColor,
                disabledContentColor = defaultColors.disabledContentColor
            ),
            shape = androidx.compose.material3.Shapes.small
        ) {
            Icon(icon, contentDescription = contentDescription, tint = defaultColors.contentColor)
        }
        IconButtonVariant.FILLED -> androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = ButtonDefaults.filledIconButtonColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                contentColor = defaultColors.contentColor,
                disabledContentColor = defaultColors.disabledContentColor
            ),
            shape = androidx.compose.material3.Shapes.small
        ) {
            Icon(icon, contentDescription = contentDescription, tint = defaultColors.contentColor)
        }
        IconButtonVariant.TONAL -> androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = ButtonDefaults.tonalIconButtonColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                contentColor = defaultColors.contentColor,
                disabledContentColor = defaultColors.disabledContentColor
            ),
            shape = androidx.compose.material3.Shapes.small
        ) {
            Icon(icon, contentDescription = contentDescription, tint = defaultColors.contentColor)
        }
        IconButtonVariant.OUTLINED -> androidx.compose.material3.IconButton(
            onClick = onClick,
            modifier = buttonModifier,
            enabled = enabled,
            colors = ButtonDefaults.outlinedIconButtonColors(
                containerColor = defaultColors.containerColor,
                disabledContainerColor = defaultColors.disabledContainerColor,
                contentColor = defaultColors.contentColor,
                disabledContentColor = defaultColors.disabledContentColor,
                borderColor = defaultColors.borderColor
            ),
            shape = androidx.compose.material3.Shapes.small
        ) {
            Icon(icon, contentDescription = contentDescription, tint = defaultColors.contentColor)
        }
    }
}

// ===== Variants =====

enum class ButtonVariant {
    FILLED, OUTLINED, TEXT, ELEVATED
}

enum class IconButtonVariant {
    STANDARD, FILLED, TONAL, OUTLINED
}

enum class IconPosition {
    START, END
}

// ===== Color Configurations =====

data class EmailButtonColors(
    val containerColor: Color,
    val disabledContainerColor: Color,
    val contentColor: Color,
    val disabledContentColor: Color,
    val borderColor: Color = Color.Transparent
) {
    constructor(variant: ButtonVariant) : this(
        containerColor = when (variant) {
            ButtonVariant.FILLED -> MaterialTheme.colorScheme.primary
            ButtonVariant.OUTLINED -> Color.Transparent
            ButtonVariant.TEXT -> Color.Transparent
            ButtonVariant.ELEVATED -> MaterialTheme.colorScheme.primary
        },
        disabledContainerColor = when (variant) {
            ButtonVariant.FILLED -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
            ButtonVariant.OUTLINED -> Color.Transparent
            ButtonVariant.TEXT -> Color.Transparent
            ButtonVariant.ELEVATED -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
        },
        contentColor = when (variant) {
            ButtonVariant.FILLED -> MaterialTheme.colorScheme.onPrimary
            ButtonVariant.OUTLINED -> MaterialTheme.colorScheme.primary
            ButtonVariant.TEXT -> MaterialTheme.colorScheme.primary
            ButtonVariant.ELEVATED -> MaterialTheme.colorScheme.onPrimary
        },
        disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        borderColor = when (variant) {
            ButtonVariant.OUTLINED -> MaterialTheme.colorScheme.outline
            else -> Color.Transparent
        }
    )
}

data class EmailIconButtonColors(
    val containerColor: Color,
    val disabledContainerColor: Color,
    val contentColor: Color,
    val disabledContentColor: Color,
    val borderColor: Color = Color.Transparent
) {
    constructor(variant: IconButtonVariant) : this(
        containerColor = when (variant) {
            IconButtonVariant.STANDARD -> Color.Transparent
            IconButtonVariant.FILLED -> MaterialTheme.colorScheme.secondaryContainer
            IconButtonVariant.TONAL -> MaterialTheme.colorScheme.secondaryContainer
            IconButtonVariant.OUTLINED -> Color.Transparent
        },
        disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
        contentColor = when (variant) {
            IconButtonVariant.STANDARD -> MaterialTheme.colorScheme.onSurfaceVariant
            IconButtonVariant.FILLED -> MaterialTheme.colorScheme.onSecondaryContainer
            IconButtonVariant.TONAL -> MaterialTheme.colorScheme.onSecondaryContainer
            IconButtonVariant.OUTLINED -> MaterialTheme.colorScheme.primary
        },
        disabledContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
        borderColor = when (variant) {
            IconButtonVariant.OUTLINED -> MaterialTheme.colorScheme.outline
            else -> Color.Transparent
        }
    )
}

// ===== Circular Progress Indicator =====

@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    strokeWidth: androidx.compose.ui.unit.Dp = 3.dp,
    size: androidx.compose.ui.unit.Dp = 24.dp
) {
    val progress = remember { androidx.compose.animation.animateFloatAsState(0f, 360f, androidx.compose.animation.infiniteRepeatable(animation = androidx.compose.animation.tween(1000))) }
    val sweep = remember { androidx.compose.animation.animateFloatAsState(0f, 270f, androidx.compose.animation.infiniteRepeatable(animation = androidx.compose.animation.tween(1000))) }

    androidx.compose.foundation.Canvas(
        modifier = modifier.size(size),
        onDraw = {
            val center = size.toPx() / 2f
            val radius = (size.toPx() - strokeWidth.toPx()) / 2f
            drawArc(
                color = color.copy(alpha = 0.2f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = androidx.compose.ui.draw.Stroke(width = strokeWidth.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
            drawArc(
                color = color,
                startAngle = progress.value,
                sweepAngle = sweep.value,
                useCenter = false,
                style = androidx.compose.ui.draw.Stroke(width = strokeWidth.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
        }
    )
}