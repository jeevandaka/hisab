package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * How readable [foreground] is on [background], as a WCAG 2 contrast ratio: from 1.0
 * (the same colour, invisible) to 21.0 (black on white). Normal text needs at least 4.5,
 * and large text or the parts of a chart need at least 3.0.
 *
 * The order of the two colours doesn't matter. Both must be opaque. `ContrastTest` checks every
 * pair with it, and the catalog shows the ratios on screen.
 */
fun contrastRatio(foreground: Color, background: Color): Double {
    val a = relativeLuminance(foreground)
    val b = relativeLuminance(background)
    return (max(a, b) + 0.05) / (min(a, b) + 0.05)
}

/**
 * How bright a colour looks to the eye, from 0.0 (black) to 1.0 (white). Green counts the
 * most and blue the least, because that's how our eyes work. The formula is from WCAG 2.
 */
internal fun relativeLuminance(color: Color): Double {
    fun linear(channel: Float): Double {
        val c = channel.toDouble()
        return if (c <= 0.04045) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }
    return 0.2126 * linear(color.red) + 0.7152 * linear(color.green) + 0.0722 * linear(color.blue)
}
