package com.jeevandaka.hisab

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.jeevandaka.hisab.buildinfo.BuildInfo
import com.jeevandaka.hisab.catalog.CatalogScreen
import com.jeevandaka.hisab.catalog.ThemeChoice
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * The app's only screen for now: the design-system catalog. `@AndroidEntryPoint` lets Hilt hand
 * it objects, here the [BuildInfo] for the build you opened.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Filled in by Hilt inside super.onCreate(), so it's ready before setContent runs.
    @Inject
    lateinit var buildInfo: BuildInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind the status and navigation bars. The screen keeps its content clear of them.
        enableEdgeToEdge()
        setContent {
            // The catalog's switch: follow the phone, or force light or dark. rememberSaveable
            // keeps the choice when the phone rotates or Android recreates the screen.
            var themeChoice by rememberSaveable { mutableStateOf(ThemeChoice.System) }
            val darkTheme = themeChoice.isDark(systemDark = isSystemInDarkTheme())

            // The icons in the status bar must be dark on a light screen and light on a dark one.
            // enableEdgeToEdge() above picks them from the phone's setting, which is wrong once
            // the switch forces the other look. So pick them again each time darkTheme changes.
            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT) {
                        darkTheme
                    },
                    navigationBarStyle = SystemBarStyle.auto(LightScrim, DarkScrim) { darkTheme }
                )
                onDispose {}
            }

            AppTheme(darkTheme = darkTheme) {
                CatalogScreen(
                    buildInfo = buildInfo,
                    themeChoice = themeChoice,
                    onThemeChoiceChange = { themeChoice = it }
                )
            }
        }
    }
}

// The see-through scrims Android draws behind three-button navigation, the same values that
// enableEdgeToEdge() uses by default. Gesture navigation shows no scrim.
private val LightScrim = Color.argb(0xE6, 0xFF, 0xFF, 0xFF)
private val DarkScrim = Color.argb(0x80, 0x1B, 0x1B, 0x1B)
