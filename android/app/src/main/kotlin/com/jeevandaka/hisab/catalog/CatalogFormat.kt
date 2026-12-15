package com.jeevandaka.hisab.catalog

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import kotlin.math.floor

// The catalog's labels are made from the real tokens by these helpers, never typed by hand.
// So when a token changes, its label changes with it, and the catalog can't show a hex code or
// a size that the code doesn't use. They are pure functions, tested in CatalogFormatTest.

/** The colour as "#4F46E5". Every token is opaque, so the alpha part is left out. */
internal fun Color.hex(): String =
    "#" + (toArgb() and 0xFFFFFF).toString(16).padStart(6, '0').uppercase()

/**
 * A contrast ratio as "4.5:1", rounded down to one decimal place. Rounding down means a pair
 * that fails, such as 4.49, can never show up as a pass ("4.5:1").
 */
internal fun ratioText(ratio: Double): String {
    val tenths = floor(ratio * 10).toInt()
    return "${tenths / 10}.${tenths % 10}:1"
}

/**
 * A text style as "Body · 15/22 · Regular": a name, then the size and line height in sp, then
 * the weight. Styles with tabular figures (the amounts) end with "· tabular figures".
 */
internal fun typeSpec(name: String, style: TextStyle): String {
    val tabular = style.fontFeatureSettings?.contains("tnum") == true
    val sizes = "${style.fontSize.spText()}/${style.lineHeight.spText()}"
    val spec = "$name · $sizes · ${weightName(style.fontWeight)}"
    return if (tabular) "$spec · tabular figures" else spec
}

/** "15" for 15 sp, "13.5" for 13.5 sp, and "?" for a size the style leaves unset. */
private fun TextUnit.spText(): String = when {
    !isSpecified -> "?"
    value % 1f == 0f -> value.toInt().toString()
    else -> value.toString()
}

/** The weight's name, as Compose's FontWeight spells it. No weight means Regular. */
private fun weightName(weight: FontWeight?): String = when (weight) {
    null, FontWeight.Normal -> "Regular"
    FontWeight.Medium -> "Medium"
    FontWeight.SemiBold -> "SemiBold"
    FontWeight.Bold -> "Bold"
    else -> "weight ${weight.weight}"
}
