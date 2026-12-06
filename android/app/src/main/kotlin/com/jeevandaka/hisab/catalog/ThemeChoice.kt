package com.jeevandaka.hisab.catalog

/**
 * The catalog's light and dark switch. [System] follows the phone's dark mode setting. [Light]
 * and [Dark] force one look, so you can check both without opening the phone's settings.
 *
 * The switch shows the choices in this order.
 */
enum class ThemeChoice {
    /** Follow the phone's dark mode setting. */
    System,

    /** Always light. */
    Light,

    /** Always dark. */
    Dark;

    /** True to draw in dark colours, given whether the phone is in dark mode right now. */
    fun isDark(systemDark: Boolean): Boolean = when (this) {
        System -> systemDark
        Light -> false
        Dark -> true
    }
}
