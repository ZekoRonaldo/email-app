package com.emailapp.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
fun EmailAvatar(
    modifier: Modifier = Modifier,
    name: String? = null,
    email: String? = null,
    imageUrl: String? = null,
    size: Int = 40,
    variant: AvatarVariant = AvatarVariant.STANDARD
) {
    val avatarSize = size.dp
    val textSize = when (size) {
        24 -> 10.sp
        32 -> 12.sp
        40 -> 16.sp
        48 -> 18.sp
        56 -> 22.sp
        64 -> 24.sp
        else -> 14.sp
    }

    val backgroundColor = if (email != null) {
        EmailColors.AvatarColors[Math.abs(email.hashCode()) % EmailColors.AvatarColors.size]
    } else if (name != null) {
        EmailColors.AvatarColors[Math.abs(name.hashCode()) % EmailColors.AvatarColors.size]
    } else {
        MaterialTheme.colorScheme.primary
    }

    val initials = getInitials(name, email)

    Box(
        modifier = modifier
            .size(avatarSize)
            .clip(CircleShape)
            .background(backgroundColor),
        contentAlignment = Alignment.Center
    ) {
        if (imageUrl != null && imageUrl.isNotBlank()) {
            // In production, use Coil AsyncImage here
            // AsyncImage(model = imageUrl, contentDescription = name ?: email ?: "Avatar", modifier = Modifier.size(avatarSize))
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = textSize, fontWeight = FontWeight(600)),
                color = Color.White
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = textSize, fontWeight = FontWeight(600)),
                color = Color.White
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailAvatarGroup(
    modifier: Modifier = Modifier,
    accounts: List<com.emailapp.core.domain.model.Account>,
    maxVisible: Int = 3,
    size: Int = 32,
    overlap: Int = 8
) {
    val visibleAccounts = accounts.take(maxVisible)
    val remainingCount = accounts.size - maxVisible

    Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(-overlap.dp)) {
        visibleAccounts.forEachIndexed { index, account ->
            val avatarColor = EmailColors.AvatarColors[Math.abs(account.email.hashCode()) % EmailColors.AvatarColors.size]
            val zIndex = (accounts.size - index).toFloat()

            Box(
                modifier = Modifier
                    .size(size.dp)
                    .clip(CircleShape)
                    .background(avatarColor)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                    .zIndex(zIndex),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = account.displayName.firstOrNull()?.uppercase() ?? "?",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = when (size) {
                            24 -> 8.sp
                            32 -> 10.sp
                            40 -> 14.sp
                            else -> 12.sp
                        },
                        fontWeight = FontWeight(600)
                    ),
                    color = Color.White
                )
            }
        }

        if (remainingCount > 0) {
            Box(
                modifier = Modifier
                    .size(size.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+$remainingCount",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight(600)),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ===== Variants =====

enum class AvatarVariant {
    STANDARD, // Colored background with initials
    IMAGE,    // Image with fallback to initials
    OUTLINED  // Outlined variant
}

// ===== Helpers =====

fun getInitials(name: String?, email: String?): String {
    return if (name != null && name.isNotBlank()) {
        name.trim().split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
    } else if (email != null && email.isNotBlank()) {
        val localPart = email.substringBefore("@")
        localPart.take(2).uppercase()
    } else {
        "?"
    }
}

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row