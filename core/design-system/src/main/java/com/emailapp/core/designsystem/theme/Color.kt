package com.emailapp.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// ===== Light Theme Colors =====
val LightColorScheme = androidx.compose.material3.lightColorScheme(
    // Primary - Forest/Mint (trust, growth, calm)
    primary = Color(0xFF2D6B4F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD6F4E3),
    onPrimaryContainer = Color(0xFF0D2B1A),

    // Secondary - Warm Gold (warnings, snooze, action needed)
    secondary = Color(0xFF6B5B2D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF5EFC8),
    onSecondaryContainer = Color(0xFF231C00),

    // Tertiary - Soft Blue (info, links)
    tertiary = Color(0xFF2D5B6B),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD6E8F4),
    onTertiaryContainer = Color(0xFF001D2B),

    // Error
    error = Color(0xFFC0392B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = Color(0xFF410002),

    // Background & Surface
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF1A1A1C),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A1A1C),
    surfaceVariant = Color(0xFFF0F0F3),
    onSurfaceVariant = Color(0xFF4A4A4F),
    surfaceContainer = Color(0xFFF5F5F8),
    surfaceContainerHigh = Color(0xFFEAEAEF),
    surfaceContainerHighest = Color(0xFFE0E0E6),

    // Outline
    outline = Color(0xFFD0D0D6),
    outlineVariant = Color(0xFFCACACF),

    // Inverse
    inverseSurface = Color(0xFF2D2D30),
    inverseOnSurface = Color(0xFFE8E8EA),
    inversePrimary = Color(0xFF4ADE80),

    // Shadow & Scrim
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),

    // Surface Tint
    surfaceTint = Color(0xFF2D6B4F)
)

// ===== Dark Theme Colors =====
val DarkColorScheme = androidx.compose.material3.darkColorScheme(
    // Primary - Vibrant Mint
    primary = Color(0xFF4ADE80),
    onPrimary = Color(0xFF0D0D0E),
    primaryContainer = Color(0xFF1A3D2E),
    onPrimaryContainer = Color(0xFFD6F4E3),

    // Secondary - Warm Gold
    secondary = Color(0xFFE8D56A),
    onSecondary = Color(0xFF0D0D0E),
    secondaryContainer = Color(0xFF3D3500),
    onSecondaryContainer = Color(0xFFF5EFC8),

    // Tertiary - Soft Blue
    tertiary = Color(0xFF8ECBE8),
    onTertiary = Color(0xFF0D0D0E),
    tertiaryContainer = Color(0xFF003344),
    onTertiaryContainer = Color(0xFFD6E8F4),

    // Error
    error = Color(0xFFEF6B5E),
    onError = Color(0xFF0D0D0E),
    errorContainer = Color(0xFF5C1A15),
    onErrorContainer = Color(0xFFFDECEA),

    // Background & Surface
    background = Color(0xFF0D0D0E),
    onBackground = Color(0xFFE8E8EA),
    surface = Color(0xFF161618),
    onSurface = Color(0xFFE8E8EA),
    surfaceVariant = Color(0xFF1E1E22),
    onSurfaceVariant = Color(0xFFBEBEC6),
    surfaceContainer = Color(0xFF1A1A1D),
    surfaceContainerHigh = Color(0xFF222226),
    surfaceContainerHighest = Color(0xFF2A2A2F),

    // Outline
    outline = Color(0xFF3A3A3E),
    outlineVariant = Color(0xFF303035),

    // Inverse
    inverseSurface = Color(0xFFE8E8EA),
    inverseOnSurface = Color(0xFF1A1A1C),
    inversePrimary = Color(0xFF2D6B4F),

    // Shadow & Scrim
    shadow = Color(0xFF000000),
    scrim = Color(0xFF000000),

    // Surface Tint
    surfaceTint = Color(0xFF4ADE80)
)

// ===== Semantic Color Extensions =====
// Additional colors for email-specific states

object EmailColors {
    // Account avatar colors (for generating consistent colors from email)
    val AvatarColors = listOf(
        Color(0xFF2D6B4F), // Primary forest
        Color(0xFF6B5B2D), // Gold
        Color(0xFF2D5B6B), // Blue
        Color(0xFF5B2D6B), // Purple
        Color(0xFF6B4A2D), // Orange
        Color(0xFF2D6B5B), // Teal
        Color(0xFF6B2D3D), // Red
        Color(0xFF4A6B2D), // Olive
    )

    // Folder/Label colors
    val FolderColors = mapOf(
        "inbox" to Color(0xFF2D6B4F),
        "sent" to Color(0xFF6B5B2D),
        "drafts" to Color(0xFF2D5B6B),
        "trash" to Color(0xFFC0392B),
        "spam" to Color(0xFFE67E22),
        "archive" to Color(0xFF7F8C8D),
        "important" to Color(0xFFE74C3C),
        "starred" to Color(0xFFF39C12),
    )

    // Bundle colors
    val BundleColors = mapOf(
        "primary" to Color(0xFF2D6B4F),
        "promotions" to Color(0xFF6B5B2D),
        "social" to Color(0xFF2D5B6B),
        "updates" to Color(0xFF5B2D6B),
        "newsletters" to Color(0xFF4A6B2D),
        "travel" to Color(0xFF6B4A2D),
        "finance" to Color(0xFF2D6B5B),
    )

    // Status colors
    val UnreadIndicator = Color(0xFF2D6B4F)
    val FlaggedIndicator = Color(0xFFF39C12)
    val AttachmentIndicator = Color(0xFF7F8C8D)
    val CalendarIndicator = Color(0xFFE74C3C)
}