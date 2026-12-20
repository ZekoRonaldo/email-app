package com.emailapp.core.designsystem.theme

import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ===== Shape System =====
// Subtle, purposeful radii - not the generic "everything 12dp" approach

val AppShapes = Shapes(
    // Extra small - for chips, badges, small inline elements
    extraSmall = androidx.compose.foundation.shape.RoundedCornerShape(4.dp),

    // Small - for buttons, text fields, list items
    small = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),

    // Medium - for cards, dialogs, bottom sheets
    medium = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),

    // Large - for modal sheets, full-screen dialogs
    large = androidx.compose.foundation.shape.RoundedCornerShape(16.dp),

    // Extra large - for special containers
    extraLarge = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
)

// ===== Email-Specific Shapes =====

object EmailShapes {
    // Thread list item - subtle top/bottom only for visual separation
    val ThreadItem = androidx.compose.foundation.shape.RoundedCornerShape(
        topStart = 0.dp, topEnd = 0.dp,
        bottomStart = 0.dp, bottomEnd = 0.dp
    )

    // Message bubble in thread detail
    val MessageBubble = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)

    // Compose input fields
    val ComposeField = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)

    // Attachment chip
    val AttachmentChip = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)

    // Avatar
    val Avatar = androidx.compose.foundation.shape.CircleShape

    // Chip/Filter
    val Chip = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)

    // FAB
    val Fab = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)

    // Bottom sheet / Modal
    val BottomSheet = androidx.compose.foundation.shape.RoundedCornerShape(
        topStart = 16.dp, topEnd = 16.dp,
        bottomStart = 0.dp, bottomEnd = 0.dp
    )

    // Dropdown menu
    val DropdownMenu = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)

    // Tooltip
    val Tooltip = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
}