package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.jeevandaka.hisab.core.designsystem.brand.BrandPalette

/**
 * Every colour the app uses, named by what it is for (its role), not by how it looks.
 *
 * There is one set for light mode and one for dark mode. A screen asks for a role, such as
 * `AppTheme.colors.ink`, and gets the right colour for the current mode. Money colours are
 * kept apart in [MoneyColors].
 */
@Immutable
data class AppColors(
    /** The page behind everything. */
    val ground: Color,
    /** Cards, sheets and navigation bars. */
    val surface: Color,
    /** Main text and icons. */
    val ink: Color,
    /** Quieter text: hints, dates, secondary lines. */
    val muted: Color,
    /** The brand colour: filled buttons and the brand mark. */
    val accent: Color,
    /** Text and icons on [accent]. */
    val onAccent: Color,
    /** Coloured text on [ground] or [surface]: text buttons and links. */
    val accentText: Color,
    /** A soft accent fill: selected chips and accent icon tiles. */
    val accentTint: Color,
    /** Text and icons on [accentTint]. */
    val onAccentTint: Color,
    /** The deep accent: the overall balance card. */
    val accentDeep: Color,
    /** Text on [accentDeep]. */
    val onAccentDeep: Color,
    /** A soft grey fill: neutral icon tiles, avatars and the track behind balance bars. */
    val neutralTint: Color,
    /** Text and icons on [neutralTint]. */
    val onNeutralTint: Color,
    /** The track of a segmented control. */
    val track: Color,
    /** The selected part of a segmented control, which sits on [track]. */
    val thumb: Color,
    /** Borders of inputs, chips and outlined buttons. */
    val outline: Color,
    /** Thin lines between rows. */
    val divider: Color,
    /**
     * The colours that tell people apart in avatars. Each person gets one by their ID, so it's
     * the same on every screen. See [AvatarColors].
     */
    val avatars: List<AvatarColors>,
    /** True for the dark set. */
    val isDark: Boolean
)

/** The light set. Hex values come from docs/design/tokens.md. */
internal val LightAppColors = AppColors(
    ground = Color(0xFFF5F6FA),
    surface = Color(0xFFFFFFFF),
    ink = Color(0xFF111827),
    muted = Color(0xFF4B5563),
    accent = BrandPalette.Indigo600,
    onAccent = Color(0xFFFFFFFF),
    accentText = BrandPalette.Indigo700,
    accentTint = BrandPalette.Indigo100,
    onAccentTint = BrandPalette.Indigo800,
    accentDeep = BrandPalette.Indigo900,
    onAccentDeep = Color(0xFFFFFFFF),
    neutralTint = Color(0xFFF3F4F6),
    onNeutralTint = Color(0xFF374151),
    track = Color(0xFFE8EAF2),
    thumb = Color(0xFFFFFFFF),
    outline = Color(0xFFE5E7EB),
    divider = Color(0xFFEEF0F4),
    avatars = LightAvatarColors,
    isDark = false
)

/** The dark set. The roles stay the same, and no meaning is inverted. */
internal val DarkAppColors = AppColors(
    ground = Color(0xFF0D0F1A),
    surface = Color(0xFF171A2B),
    ink = Color(0xFFF3F4F6),
    muted = Color(0xFFA1A7B8),
    accent = BrandPalette.Indigo600,
    onAccent = Color(0xFFFFFFFF),
    accentText = BrandPalette.Indigo300,
    accentTint = BrandPalette.IndigoNight,
    onAccentTint = BrandPalette.Indigo200,
    accentDeep = BrandPalette.Indigo900,
    onAccentDeep = Color(0xFFFFFFFF),
    neutralTint = Color(0xFF252A3D),
    onNeutralTint = Color(0xFFD1D5DB),
    track = Color(0xFF1F2337),
    thumb = Color(0xFF2B3045),
    outline = Color(0xFF262B40),
    divider = Color(0xFF262B40),
    avatars = DarkAvatarColors,
    isDark = true
)
