package com.resb.agencyonline.presentation.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun rememberSemanticColorScheme(darkTheme: Boolean): ColorScheme {
    return if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFF8CB9FF),
            onPrimary = Color(0xFF082F67),
            primaryContainer = BrandNavy,
            onPrimaryContainer = Color(0xFFD8E7FF),
            secondary = Color(0xFFFF858A),
            onSecondary = Color(0xFF5B0811),
            secondaryContainer = Color(0xFF7F1821),
            onSecondaryContainer = Color(0xFFFFDADB),
            tertiary = Color(0xFF50D7F2),
            onTertiary = Color(0xFF003544),
            tertiaryContainer = Color(0xFF004E64),
            onTertiaryContainer = Color(0xFFB7ECF5),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF93000A),
            onErrorContainer = Color(0xFFFFDAD6),
            background = Color(0xFF0C1728),
            onBackground = Color(0xFFEAF1FC),
            surface = Color(0xFF121F32),
            onSurface = Color(0xFFEAF1FC),
            surfaceVariant = Color(0xFF20324B),
            onSurfaceVariant = Color(0xFFB9C9DE),
            outline = Color(0xFF8398B5),
            outlineVariant = Color(0xFF3B4D65),
            inverseSurface = Color(0xFFEAF1FC),
            inverseOnSurface = Color(0xFF17263C),
            inversePrimary = BrandNavy,
        )
    } else {
        lightColorScheme(
            primary = BrandNavy,
            onPrimary = Color.White,
            primaryContainer = Color(0xFFD8E9FF),
            onPrimaryContainer = BrandNavy,
            secondary = BrandRed,
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFFFE1E2),
            onSecondaryContainer = Color(0xFF8F1018),
            tertiary = BrandCyanDark,
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFC9F2FF),
            onTertiaryContainer = Color(0xFF004C68),
            error = ErrorRed,
            onError = Color.White,
            errorContainer = Color(0xFFFFDAD6),
            onErrorContainer = Color(0xFF93000A),
            background = GhostWhite,
            onBackground = Color(0xFF132747),
            surface = SurfaceLight,
            onSurface = Color(0xFF132747),
            surfaceVariant = LightGrey,
            onSurfaceVariant = DarkGrey,
            outline = Color(0xFF8498B4),
            outlineVariant = LightGrey,
            inverseSurface = Color(0xFF20324B),
            inverseOnSurface = Color(0xFFEAF1FC),
            inversePrimary = Color(0xFF8CB9FF),
        )
    }
}

// Additional semantic colors for the app
@Composable
fun successColor() = SuccessGreen

@Composable
fun successContainerColor() = SuccessGreen.copy(alpha = 0.12f)

@Composable
fun onSuccessColor() = Color.White

@Composable
fun onSuccessContainerColor() = SuccessGreen

@Composable
fun warningColor() = Color(0xFFFFAD05)

@Composable
fun warningContainerColor() = Color(0xFFFFAD05).copy(alpha = 0.12f)

@Composable
fun onWarningColor() = Color.White

@Composable
fun onWarningContainerColor() = Color(0xFFFFAD05)

@Composable
fun infoColor() = BluePrimary

@Composable
fun infoContainerColor() = BluePrimary.copy(alpha = 0.12f)

@Composable
fun onInfoColor() = Color.White

@Composable
fun onInfoContainerColor() = BluePrimary

// Surface container variants
@Composable
fun surfaceContainerLowestColor() = MaterialTheme.colorScheme.surface

@Composable
fun surfaceContainerLowColor() = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)

@Composable
fun surfaceContainerColor() = MaterialTheme.colorScheme.surfaceVariant

@Composable
fun surfaceContainerHighColor() = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 1.05f)

@Composable
fun surfaceContainerHighestColor() = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 1.1f)