package com.jeevandaka.hisab.core.designsystem.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview

/**
 * Shows a preview twice in Android Studio: in light mode and in dark mode. Put it on a
 * private preview function instead of writing both `@Preview` lines each time.
 */
@Preview(name = "Light", showBackground = true, backgroundColor = 0xFFF5F6FA)
@Preview(
    name = "Dark",
    showBackground = true,
    backgroundColor = 0xFF0D0F1A,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
annotation class ThemePreviews
