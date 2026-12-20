package com.emailapp.core.designsystem.theme

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

// ===== App Theme =====

@Composable
fun EmailAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    density: DensitySetting = DensitySetting.COMPACT,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val typography = AppTypography
    val shapes = AppShapes

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = shapes,
        content = content
    )
}

// ===== Density Setting =====
// Stored in DataStore, observed via CompositionLocal

enum class DensitySetting {
    COMPACT,
    COMFORTABLE,
    SPACIOUS
}

val DensitySetting.multiplier: Float
    get() = when (this) {
        DensitySetting.COMPACT -> 1.0f
        DensitySetting.COMFORTABLE -> 1.1f
        DensitySetting.SPACIOUS -> 1.25f
    }

// CompositionLocal for density
object LocalDensitySetting {
    val current: DensitySetting
        @Composable
        @Suppress("UNUSED_PARAMETER")
        get() = DensitySetting.COMPACT
}

// ===== Theme Extensions =====

@Composable
fun rememberDensitySetting(): MutableStateFlow<DensitySetting> {
    return remember { MutableStateFlow(DensitySetting.COMPACT) }
}

// Helper to get semantic colors
@Composable
fun PrimaryColor(): Color = MaterialTheme.colorScheme.primary
@Composable
fun OnPrimaryColor(): Color = MaterialTheme.colorScheme.onPrimary
@Composable
fun PrimaryContainerColor(): Color = MaterialTheme.colorScheme.primaryContainer
@Composable
fun OnPrimaryContainerColor(): Color = MaterialTheme.colorScheme.onPrimaryContainer

@Composable
fun SecondaryColor(): Color = MaterialTheme.colorScheme.secondary
@Composable
fun OnSecondaryColor(): Color = MaterialTheme.colorScheme.onSecondary
@Composable
fun SecondaryContainerColor(): Color = MaterialTheme.colorScheme.secondaryContainer
@Composable
fun OnSecondaryContainerColor(): Color = MaterialTheme.colorScheme.onSecondaryContainer

@Composable
fun SurfaceColor(): Color = MaterialTheme.colorScheme.surface
@Composable
fun OnSurfaceColor(): Color = MaterialTheme.colorScheme.onSurface
@Composable
fun SurfaceVariantColor(): Color = MaterialTheme.colorScheme.surfaceVariant
@Composable
fun OnSurfaceVariantColor(): Color = MaterialTheme.colorScheme.onSurfaceVariant

@Composable
fun BackgroundColor(): Color = MaterialTheme.colorScheme.background
@Composable
fun OnBackgroundColor(): Color = MaterialTheme.colorScheme.onBackground

@Composable
fun OutlineColor(): Color = MaterialTheme.colorScheme.outline
@Composable
fun OutlineVariantColor(): Color = MaterialTheme.colorScheme.outlineVariant

@Composable
fun ErrorColor(): Color = MaterialTheme.colorScheme.error
@Composable
fun OnErrorColor(): Color = MaterialTheme.colorScheme.onError

// ===== Email-Specific Theme Helpers =====

@Composable
fun AccountAvatarColor(email: String): Color {
    val colors = EmailColors.AvatarColors
    val index = Math.abs(email.hashCode()) % colors.size
    return colors[index]
}

@Composable
fun FolderColor(folderType: String): Color {
    return EmailColors.FolderColors[folderType.lowercase()] ?: MaterialTheme.colorScheme.primary
}

@Composable
fun BundleColor(bundleId: String): Color {
    return EmailColors.BundleColors[bundleId.lowercase()] ?: MaterialTheme.colorScheme.primary
}

// ===== Spacing System =====
// Base 8dp grid with density multiplier

@Composable
fun Spacing(xs: Boolean = false, sm: Boolean = false, md: Boolean = false, lg: Boolean = false, xl: Boolean = false, xxl: Boolean = false): androidx.compose.ui.unit.Dp {
    val density = LocalDensitySetting.current.multiplier
    return when {
        xs -> 4.dp * density
        sm -> 8.dp * density
        md -> 16.dp * density
        lg -> 24.dp * density
        xl -> 32.dp * density
        xxl -> 48.dp * density
        else -> 16.dp * density
    }
}

// Convenience functions
@Composable
fun SpacingXs(): androidx.compose.ui.unit.Dp = Spacing(xs = true)
@Composable
fun SpacingSm(): androidx.compose.ui.unit.Dp = Spacing(sm = true)
@Composable
fun SpacingMd(): androidx.compose.ui.unit.Dp = Spacing(md = true)
@Composable
fun SpacingLg(): androidx.compose.ui.unit.Dp = Spacing(lg = true)
@Composable
fun SpacingXl(): androidx.compose.ui.unit.Dp = Spacing(xl = true)
@Composable
fun SpacingXxl(): androidx.compose.ui.unit.Dp = Spacing(xxl = true)

// ===== Elevation/Shadow =====

object Elevation {
    @Composable
    fun Level0(): androidx.compose.ui.unit.Dp = 0.dp
    @Composable
    fun Level1(): androidx.compose.ui.unit.Dp = 1.dp * LocalDensitySetting.current.multiplier
    @Composable
    fun Level2(): androidx.compose.ui.unit.Dp = 3.dp * LocalDensitySetting.current.multiplier
    @Composable
    fun Level3(): androidx.compose.ui.unit.Dp = 6.dp * LocalDensitySetting.current.multiplier
    @Composable
    fun Level4(): androidx.compose.ui.unit.Dp = 8.dp * LocalDensitySetting.current.multiplier
    @Composable
    fun Level5(): androidx.compose.ui.unit.Dp = 12.dp * LocalDensitySetting.current.multiplier
}

// ===== Motion/Animation =====
// Respect reduced motion

@Composable
fun AnimationDuration(): Int {
    val context = LocalContext.current
    val isReducedMotion = (context.getSystemService(Context.ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager)
        .isReduceMotionEnabled()
    return if (isReducedMotion) 0 else 300
}

@Composable
fun AnimationDurationShort(): Int {
    val context = LocalContext.current
    val isReducedMotion = (context.getSystemService(Context.ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager)
        .isReduceMotionEnabled()
    return if (isReducedMotion) 0 else 150
}

@Composable
fun AnimationDurationLong(): Int {
    val context = LocalContext.current
    val isReducedMotion = (context.getSystemService(Context.ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager)
        .isReduceMotionEnabled()
    return if (isReducedMotion) 0 else 500
}

// ===== Standard Transitions =====

@Composable
fun StandardEasing() = androidx.compose.animation.core.Easing.InOutQuadratic

@Composable
fun FastEasing() = androidx.compose.animation.core.Easing.FastOutSlowIn

@Composable
fun LinearEasing() = androidx.compose.animation.core.Easing.Linear

// ===== Breakpoints for Adaptive Layout =====

object Breakpoints {
    const val SMALL = 600 // dp - phones
    const val MEDIUM = 840 // dp - large phones / small tablets
    const val LARGE = 1200 // dp - tablets
    const val EXTRA_LARGE = 1600 // dp - large tablets / desktop
}

@Composable
fun WindowWidth(): Int {
    val context = LocalContext.current
    val metrics = context.resources.displayMetrics
    return (metrics.widthPixels / metrics.density).toInt()
}

@Composable
fun IsTablet(): Boolean = WindowWidth() >= Breakpoints.MEDIUM
@Composable
fun IsDesktop(): Boolean = WindowWidth() >= Breakpoints.LARGE

// ===== Accessibility Helpers =====

@Composable
fun MinTouchTarget(): androidx.compose.ui.unit.Dp = 48.dp

@Composable
fun MinTouchTargetModifier(): Modifier = Modifier.minimumInteractiveComponentSize()

// ===== Content Width Constraints =====

@Composable
fun MaxContentWidth(): androidx.compose.ui.unit.Dp = 720.dp

@Composable
fun ContentPadding(): androidx.compose.ui.unit.Dp {
    val width = WindowWidth()
    return when {
        width >= Breakpoints.EXTRA_LARGE -> (width - Breakpoints.EXTRA_LARGE) / 2
        width >= Breakpoints.LARGE -> (width - Breakpoints.LARGE) / 2
        width >= Breakpoints.MEDIUM -> 24.dp
        else -> 16.dp
    }
}