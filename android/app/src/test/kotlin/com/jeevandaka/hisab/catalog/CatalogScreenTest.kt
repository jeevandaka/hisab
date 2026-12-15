package com.jeevandaka.hisab.catalog

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.jeevandaka.hisab.buildinfo.BuildInfo
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Opens the whole catalog on the laptop, with Robolectric, and works its light and dark switch.
 * Because the catalog draws every component, this also proves that each one draws, in both modes,
 * without crashing.
 */
// A plain Application instead of MainApplication: the catalog needs nothing from Hilt.
@Config(application = Application::class)
@RunWith(RobolectricTestRunner::class)
class CatalogScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val buildInfo = BuildInfo(
        flavor = "dev",
        buildType = "debug",
        applicationId = "com.jeevandaka.hisab.dev",
        versionName = "0.1.0-dev",
        versionCode = 1,
        baseUrl = "http://10.0.2.2:8080/"
    )

    @Test
    fun `the switch forces dark, then light`() {
        // The same wiring as MainActivity, on a phone that is in light mode.
        var themeChoice by mutableStateOf(ThemeChoice.System)
        composeRule.setContent {
            AppTheme(darkTheme = themeChoice.isDark(systemDark = false)) {
                CatalogScreen(
                    buildInfo = buildInfo,
                    themeChoice = themeChoice,
                    onThemeChoiceChange = { themeChoice = it }
                )
            }
        }
        composeRule.onNodeWithText("COLOURS · LIGHT").assertExists()

        composeRule.onNodeWithText("Dark").performClick()
        assertEquals(ThemeChoice.Dark, themeChoice)
        composeRule.onNodeWithText("COLOURS · DARK").assertExists()

        composeRule.onNodeWithText("Light").performClick()
        assertEquals(ThemeChoice.Light, themeChoice)
        composeRule.onNodeWithText("COLOURS · LIGHT").assertExists()
    }

    @Test
    fun `the build section shows which build is running`() {
        composeRule.setContent {
            AppTheme {
                CatalogScreen(
                    buildInfo = buildInfo,
                    themeChoice = ThemeChoice.System,
                    onThemeChoiceChange = {}
                )
            }
        }
        composeRule.onNodeWithText("dev debug").assertExists()
        composeRule.onNodeWithText("com.jeevandaka.hisab.dev").assertExists()
        composeRule.onNodeWithText("http://10.0.2.2:8080/").assertExists()
    }
}
