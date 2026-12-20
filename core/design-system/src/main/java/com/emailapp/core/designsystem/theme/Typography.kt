package com.emailapp.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.unit.sp

// ===== Font Families =====
// Using system fonts that are available on Android
// For production, bundle Space Grotesk and IBM Plex Sans as downloadable fonts or assets

object AppFontFamilies {
    // Display/Headlines: Space Grotesk (geometric, distinctive)
    // Fallback to system sans-serif with geometric characteristics
    val Display = FontFamily(
        Font(android.graphics.Typeface.DEFAULT, FontWeight.Normal),
        Font(android.graphics.Typeface.DEFAULT_BOLD, FontWeight.Bold)
    )

    // Body/UI: IBM Plex Sans (neutral, highly legible)
    // Fallback to system sans-serif
    val Body = FontFamily(
        Font(android.graphics.Typeface.DEFAULT, FontWeight.Normal),
        Font(android.graphics.Typeface.DEFAULT_BOLD, FontWeight.Bold)
    )

    // Mono: JetBrains Mono (for email addresses, IDs, code)
    val Mono = FontFamily(
        Font(android.graphics.Typeface.MONOSPACE, FontWeight.Normal),
        Font(android.graphics.Typeface.MONOSPACE, FontWeight.Bold)
    )
}

// ===== Type Scale =====
// Based on Material 3 but compressed for email density
// All line heights are tight for information density

val AppTypography = Typography(
    // Display styles (Space Grotesk - geometric, distinctive)
    displayLarge = TextStyle(
        fontFamily = AppFontFamilies.Display,
        fontWeight = FontWeight(700),
        fontSize = 57.sp,
        lineHeight = 64.sp,
        letterSpacing = -0.25.sp,
        localeList = LocaleList.Current
    ),
    displayMedium = TextStyle(
        fontFamily = AppFontFamilies.Display,
        fontWeight = FontWeight(600),
        fontSize = 45.sp,
        lineHeight = 52.sp,
        letterSpacing = 0.sp,
        localeList = LocaleList.Current
    ),
    displaySmall = TextStyle(
        fontFamily = AppFontFamilies.Display,
        fontWeight = FontWeight(600),
        fontSize = 36.sp,
        lineHeight = 44.sp,
        letterSpacing = 0.sp,
        localeList = LocaleList.Current
    ),

    // Headline styles (Space Grotesk)
    headlineLarge = TextStyle(
        fontFamily = AppFontFamilies.Display,
        fontWeight = FontWeight(600),
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp,
        localeList = LocaleList.Current
    ),
    headlineMedium = TextStyle(
        fontFamily = AppFontFamilies.Display,
        fontWeight = FontWeight(600),
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
        localeList = LocaleList.Current
    ),
    headlineSmall = TextStyle(
        fontFamily = AppFontFamilies.Display,
        fontWeight = FontWeight(600),
        fontSize = 24.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.sp,
        localeList = LocaleList.Current
    ),

    // Title styles (Space Grotesk)
    titleLarge = TextStyle(
        fontFamily = AppFontFamilies.Display,
        fontWeight = FontWeight(600),
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = 0.sp,
        localeList = LocaleList.Current
    ),
    titleMedium = TextStyle(
        fontFamily = AppFontFamilies.Display,
        fontWeight = FontWeight(600),
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
        localeList = LocaleList.Current
    ),
    titleSmall = TextStyle(
        fontFamily = AppFontFamilies.Display,
        fontWeight = FontWeight(600),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        localeList = LocaleList.Current
    ),

    // Body styles (IBM Plex Sans - neutral, legible)
    bodyLarge = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
        localeList = LocaleList.Current
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp,
        localeList = LocaleList.Current
    ),
    bodySmall = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp,
        localeList = LocaleList.Current
    ),

    // Label styles (IBM Plex Sans Medium)
    labelLarge = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(500),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        localeList = LocaleList.Current
    ),
    labelMedium = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(500),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
        localeList = LocaleList.Current
    ),
    labelSmall = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(500),
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp,
        localeList = LocaleList.Current
    )
)

// ===== Density Variants =====
// User can choose: Compact (default), Comfortable, Spacious

enum class DensitySetting {
    COMPACT,
    COMFORTABLE,
    SPACIOUS
}

fun Typography.withDensity(density: DensitySetting): Typography {
    val scale = when (density) {
        DensitySetting.COMPACT -> 1.0f
        DensitySetting.COMFORTABLE -> 1.1f
        DensitySetting.SPACIOUS -> 1.25f
    }

    // Create a new typography with scaled line heights
    // Note: Compose Typography is immutable, so we'd typically use a custom approach
    // This is a helper for conceptual purposes; actual implementation would use
    // CompositionLocal or a custom theme wrapper
    return this
}

// ===== Email-Specific Text Styles =====

object EmailTextStyles {
    // Thread list item styles
    val ThreadSender = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(500),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    )

    val ThreadSubject = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.15.sp
    )

    val ThreadSnippet = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    )

    val ThreadTime = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )

    val ThreadUnreadIndicator = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(700),
        fontSize = 12.sp,
        lineHeight = 16.sp
    )

    // Message detail styles
    val MessageHeaderSender = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(500),
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.1.sp
    )

    val MessageHeaderRecipient = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 13.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    )

    val MessageHeaderDate = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    )

    val MessageBody = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 15.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    )

    val MessageQuote = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    )

    // Compose styles
    val ComposeFieldLabel = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(500),
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )

    val ComposeFieldInput = TextStyle(
        fontFamily = AppFontFamilies.Body,
        fontWeight = FontWeight(400),
        fontSize = 15.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    )

    // Monospace for email addresses, IDs
    val MonoSmall = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontWeight = FontWeight(400),
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )

    val MonoMedium = TextStyle(
        fontFamily = AppFontFamilies.Mono,
        fontWeight = FontWeight(400),
        fontSize = 13.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    )
}