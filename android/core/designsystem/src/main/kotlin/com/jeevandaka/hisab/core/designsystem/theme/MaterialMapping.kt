package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.jeevandaka.hisab.core.designsystem.brand.BrandPalette

/**
 * Copies our colours into Material's colour slots (its [ColorScheme]), so Material's own
 * components, such as text fields, switches and dialogs, match ours. The copy goes one way:
 * our tokens never read Material's. Dynamic colour (colours taken from the wallpaper) is
 * never used, so the app looks the same on every phone.
 *
 * Material uses `primary` for coloured text (text buttons, links, the cursor), so it gets
 * [AppColors.accentText], not the accent: the accent is too faint as text on the dark ground.
 * The error colours stay Material's defaults until the designs pick a "danger" colour.
 */
internal fun AppColors.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = accentText,
        onPrimary = BrandPalette.Indigo950,
        primaryContainer = accentTint,
        onPrimaryContainer = onAccentTint,
        inversePrimary = BrandPalette.Indigo700,
        secondary = accentText,
        onSecondary = BrandPalette.Indigo950,
        secondaryContainer = accentTint,
        onSecondaryContainer = onAccentTint,
        tertiary = accentText,
        onTertiary = BrandPalette.Indigo950,
        tertiaryContainer = accentTint,
        onTertiaryContainer = onAccentTint,
        background = ground,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = neutralTint,
        onSurfaceVariant = muted,
        // Material tints raised surfaces with this colour. Our surfaces stay flat.
        surfaceTint = surface,
        inverseSurface = ink,
        inverseOnSurface = surface,
        outline = muted,
        outlineVariant = outline,
        surfaceBright = neutralTint,
        surfaceContainerLowest = ground,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = track,
        surfaceContainerHighest = neutralTint,
        surfaceDim = ground
    )
} else {
    lightColorScheme(
        primary = accentText,
        onPrimary = onAccent,
        primaryContainer = accentTint,
        onPrimaryContainer = onAccentTint,
        inversePrimary = BrandPalette.Indigo300,
        secondary = accentText,
        onSecondary = onAccent,
        secondaryContainer = accentTint,
        onSecondaryContainer = onAccentTint,
        tertiary = accentText,
        onTertiary = onAccent,
        tertiaryContainer = accentTint,
        onTertiaryContainer = onAccentTint,
        background = ground,
        onBackground = ink,
        surface = surface,
        onSurface = ink,
        surfaceVariant = neutralTint,
        onSurfaceVariant = muted,
        surfaceTint = surface,
        inverseSurface = ink,
        inverseOnSurface = surface,
        outline = muted,
        outlineVariant = outline,
        surfaceBright = surface,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surface,
        surfaceContainerHigh = surface,
        surfaceContainerHighest = neutralTint,
        surfaceDim = track
    )
}
