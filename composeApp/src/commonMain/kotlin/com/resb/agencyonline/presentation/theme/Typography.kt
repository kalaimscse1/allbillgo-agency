package com.resb.agencyonline.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit

@Composable
fun rememberResponsiveTypography(): Typography {
    // Screen size detection would go here for responsiveness
    // For now using default scaling
    val scale = 1.0f
    val scaleLarge = 1.1f

    // Helper to convert scaled float to TextUnit (sp)
    fun scaledSp(value: Float): TextUnit = value.sp

    return Typography(
        displayLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(57f * scaleLarge),
            letterSpacing = scaledSp(-0.25f * scaleLarge),
            lineHeight = scaledSp(64f * scaleLarge),
        ),
        displayMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(45f * scaleLarge),
            lineHeight = scaledSp(52f * scaleLarge),
        ),
        displaySmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(36f * scaleLarge),
            lineHeight = scaledSp(44f * scaleLarge),
        ),
        headlineLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(32f * scale),
            lineHeight = scaledSp(40f * scale),
        ),
        headlineMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(28f * scale),
            lineHeight = scaledSp(36f * scale),
        ),
        headlineSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(24f * scale),
            lineHeight = scaledSp(32f * scale),
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Bold,
            fontSize = scaledSp(22f * scale),
            lineHeight = scaledSp(28f * scale),
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = scaledSp(16f * scale),
            letterSpacing = scaledSp(0.15f * scale),
            lineHeight = scaledSp(24f * scale),
        ),
        titleSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = scaledSp(14f * scale),
            letterSpacing = scaledSp(0.1f * scale),
            lineHeight = scaledSp(20f * scale),
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = scaledSp(16f * scale),
            letterSpacing = scaledSp(0.5f * scale),
            lineHeight = scaledSp(24f * scale),
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Normal,
            fontSize = scaledSp(14f * scale),
            letterSpacing = scaledSp(0.25f * scale),
            lineHeight = scaledSp(20f * scale),
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = scaledSp(14f * scale),
            letterSpacing = scaledSp(0.1f * scale),
            lineHeight = scaledSp(20f * scale),
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = scaledSp(12f * scale),
            letterSpacing = scaledSp(0.5f * scale),
            lineHeight = scaledSp(16f * scale),
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.Default,
            fontWeight = FontWeight.Medium,
            fontSize = scaledSp(11f * scale),
            letterSpacing = scaledSp(0.5f * scale),
            lineHeight = scaledSp(16f * scale),
        ),
    )
}
