package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The spacing steps. Gaps and padding use only these, so screens share one rhythm.
 * Read them as `AppTheme.spacing.md`.
 */
@Immutable
data class Spacing(
    /** 4 dp: between an icon and its text. */
    val xxs: Dp = 4.dp,
    /** 8 dp: between closely related things. */
    val xs: Dp = 8.dp,
    /** 12 dp: between items in a list. */
    val sm: Dp = 12.dp,
    /** 16 dp: the standard gap, and the padding inside cards. */
    val md: Dp = 16.dp,
    /** 20 dp: between groups of items, and the side margins of a screen. */
    val lg: Dp = 20.dp,
    /** 24 dp: wider margins, such as the sides of the Welcome screen. */
    val xl: Dp = 24.dp,
    /** 32 dp: between sections. */
    val xxl: Dp = 32.dp
)

internal val DefaultSpacing = Spacing()
