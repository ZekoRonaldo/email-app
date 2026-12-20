package com.emailapp.core.designsystem.theme

import androidx.compose.ui.graphics.Color

// ===== Email-Specific Color Constants =====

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
        "bundle_primary" to Color(0xFF2D6B4F),
        "bundle_promotions" to Color(0xFF6B5B2D),
        "bundle_social" to Color(0xFF2D5B6B),
        "bundle_updates" to Color(0xFF5B2D6B),
        "bundle_newsletters" to Color(0xFF4A6B2D),
        "bundle_travel" to Color(0xFF6B4A2D),
        "bundle_finance" to Color(0xFF2D6B5B),
    )

    // Status colors
    val UnreadIndicator = Color(0xFF2D6B4F)
    val FlaggedIndicator = Color(0xFFF39C12)
    val AttachmentIndicator = Color(0xFF7F8C8D)
    val CalendarIndicator = Color(0xFFE74C3C)
}

// Helper functions for getting colors by key
@Composable
fun BundleColor(bundleId: String): Color {
    return EmailColors.BundleColors[bundleId.lowercase()] ?: MaterialTheme.colorScheme.primary
}

@Composable
fun FolderColor(folderType: String): Color {
    return EmailColors.FolderColors[folderType.lowercase()] ?: MaterialTheme.colorScheme.primary
}

@Composable
fun AccountAvatarColor(email: String): Color {
    val colors = EmailColors.AvatarColors
    val index = Math.abs(email.hashCode()) % colors.size
    return colors[index]
}