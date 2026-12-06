package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** The three colours of one money status. */
@Immutable
data class StatusColors(
    /** Words and amounts, such as "you owe ₹400". */
    val text: Color,
    /** A soft background behind [text], such as a badge. */
    val fill: Color,
    /** Bars in balance charts. They sit on `AppColors.neutralTint`. */
    val bar: Color
)

/**
 * The money colours: owed (green), owe (coral) and pending (amber).
 *
 * They live outside Material's colour scheme on purpose: nothing in Material, and no
 * wallpaper colour, can repaint "you owe". They always come with words, never alone.
 */
@Immutable
data class MoneyColors(
    /** Money coming to you: "you're owed", "gets back". */
    val owed: StatusColors,
    /** Money you have to pay: "you owe", "owes". */
    val owe: StatusColors,
    /** Changes not yet sent to the server: "Waiting to sync". */
    val pending: StatusColors
)

/** Light mode. The owed bar is #15803D, not the canvas's #16A34A, which was 2.99:1 on its track. */
internal val LightMoneyColors = MoneyColors(
    owed = StatusColors(
        text = Color(0xFF166534),
        fill = Color(0xFFDCFCE7),
        bar = Color(0xFF15803D)
    ),
    owe = StatusColors(
        text = Color(0xFFC2410C),
        fill = Color(0xFFFFEDD5),
        bar = Color(0xFFEA580C)
    ),
    // There are no pending bars in the designs yet, so the bar uses the text colour.
    pending = StatusColors(
        text = Color(0xFF92400E),
        fill = Color(0xFFFEF3C7),
        bar = Color(0xFF92400E)
    )
)

/** Dark mode: brighter text on darker fills, with the same meanings. */
internal val DarkMoneyColors = MoneyColors(
    owed = StatusColors(
        text = Color(0xFF4ADE80),
        fill = Color(0xFF15301F),
        bar = Color(0xFF22C55E)
    ),
    owe = StatusColors(
        text = Color(0xFFFB923C),
        fill = Color(0xFF3A2414),
        bar = Color(0xFFF97316)
    ),
    pending = StatusColors(
        text = Color(0xFFFCD34D),
        fill = Color(0xFF3B2F14),
        bar = Color(0xFFFCD34D)
    )
)
