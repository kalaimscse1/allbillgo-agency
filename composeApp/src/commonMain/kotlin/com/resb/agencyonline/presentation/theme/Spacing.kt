package com.resb.agencyonline.presentation.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.Dp

// Spacing tokens from APK analysis - top-level properties to avoid FIR compiler issues
val Spacing_xxxs: Dp = 2.dp
val Spacing_xxs: Dp = 4.dp
val Spacing_xs: Dp = 8.dp
val Spacing_sm: Dp = 12.dp
val Spacing_md: Dp = 16.dp
val Spacing_lg: Dp = 20.dp
val Spacing_xl: Dp = 24.dp
val Spacing_xxl: Dp = 32.dp
val Spacing_xxxl: Dp = 40.dp
val Spacing_xxxxl: Dp = 48.dp
val Spacing_xxxxxl: Dp = 56.dp
val Spacing_xxxxxx: Dp = 64.dp

// Responsive spacing based on screen size
@Composable
fun rememberResponsiveSpacing(): SpacingValues {
    // For now, return default spacing
    return SpacingValues()
}

data class SpacingValues(
    val xxxs: Dp = Spacing_xxxs,
    val xxs: Dp = Spacing_xxs,
    val xs: Dp = Spacing_xs,
    val sm: Dp = Spacing_sm,
    val md: Dp = Spacing_md,
    val lg: Dp = Spacing_lg,
    val xl: Dp = Spacing_xl,
    val xxl: Dp = Spacing_xxl,
    val xxxl: Dp = Spacing_xxxl,
    val xxxxl: Dp = Spacing_xxxxl,
    val xxxxxl: Dp = Spacing_xxxxxl,
    val xxxxxxl: Dp = Spacing_xxxxxx,
) {
    companion object {
        val xxxs = Spacing_xxxs
        val xxs = Spacing_xxs
        val xs = Spacing_xs
        val sm = Spacing_sm
        val md = Spacing_md
        val lg = Spacing_lg
        val xl = Spacing_xl
        val xxl = Spacing_xxl
        val xxxl = Spacing_xxxl
        val xxxxl = Spacing_xxxxl
        val xxxxxl = Spacing_xxxxxl
        val xxxxxxl = Spacing_xxxxxx
    }
}

typealias SpacingTokens = SpacingValues