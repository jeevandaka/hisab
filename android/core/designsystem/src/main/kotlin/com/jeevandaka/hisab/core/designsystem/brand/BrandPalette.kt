package com.jeevandaka.hisab.core.designsystem.brand

import androidx.compose.ui.graphics.Color

/**
 * The brand's raw colours: the indigo shades the accent is made from.
 *
 * To change the accent colour, edit this one file, then run `ContrastTest`: it tells you
 * whether every text colour is still readable. Screens and components never use these
 * shades directly. They use the roles in `AppColors` (accent, accentTint, ...), which are
 * built from them.
 */
object BrandPalette {
    /** Tint behind selected things in light mode. */
    val Indigo100 = Color(0xFFE0E7FF)

    /** Text on the tint in dark mode. */
    val Indigo200 = Color(0xFFC7D2FE)

    /** Coloured text in dark mode, where [Indigo600] would be too faint. */
    val Indigo300 = Color(0xFFA5B4FC)

    /** The accent: filled buttons, in light and dark mode. */
    val Indigo600 = Color(0xFF4F46E5)

    /** Coloured text in light mode: links and text buttons. */
    val Indigo700 = Color(0xFF4338CA)

    /** Text on the tint in light mode. */
    val Indigo800 = Color(0xFF3730A3)

    /** The deep accent: the overall balance card. */
    val Indigo900 = Color(0xFF312E81)

    /** Text on light indigo in dark mode, such as a checked switch. */
    val Indigo950 = Color(0xFF1E1B4B)

    /** Tint behind selected things in dark mode: indigo mixed into the dark surface. */
    val IndigoNight = Color(0xFF2A2D5C)
}
