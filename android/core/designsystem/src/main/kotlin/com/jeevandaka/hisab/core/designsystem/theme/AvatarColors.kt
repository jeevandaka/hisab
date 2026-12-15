package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** One avatar colour: the circle's fill and the initial drawn on it. */
@Immutable
data class AvatarColors(
    /** The circle. */
    val fill: Color,
    /** The initial on [fill]. */
    val text: Color
)

// The avatar colours tell people apart. Each person's colour is picked from this list by their
// ID, so the same person has the same colour on every screen and every phone.
//
// Two rules keep that promise:
// - Keep the order. Entry 2 is pink in light mode and pink in dark mode.
// - Settle the number of colours before launch. The pick is "ID hash mod list size", so adding
//   a colour later changes the colour of most people.

/** Light mode: grey, indigo, pink and amber, as in the designs. */
internal val LightAvatarColors = listOf(
    AvatarColors(fill = Color(0xFFE5E7EB), text = Color(0xFF374151)),
    AvatarColors(fill = Color(0xFFE0E7FF), text = Color(0xFF3730A3)),
    AvatarColors(fill = Color(0xFFFCE7F3), text = Color(0xFF9D174D)),
    AvatarColors(fill = Color(0xFFFEF3C7), text = Color(0xFF92400E))
)

/** Dark mode: the same four colours, in the same order, from the dark designs. */
internal val DarkAvatarColors = listOf(
    AvatarColors(fill = Color(0xFF2B3045), text = Color(0xFFE5E7EB)),
    AvatarColors(fill = Color(0xFF2A2D5C), text = Color(0xFFC7D2FE)),
    AvatarColors(fill = Color(0xFF4A1D33), text = Color(0xFFF9A8D4)),
    AvatarColors(fill = Color(0xFF3B2F14), text = Color(0xFFFCD34D))
)
