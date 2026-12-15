package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Checks what TalkBack hears. Robolectric runs these Compose tests on your computer's Java,
 * without a phone or an emulator.
 */
@RunWith(RobolectricTestRunner::class)
class AmountTextSemanticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `talkback hears rupees, not the rupee sign`() {
        composeRule.setContent {
            AppTheme { AmountText(paise = 1_320_000) }
        }

        composeRule.onNodeWithText("₹13,200").assertContentDescriptionEquals("13200 rupees")
    }

    @Test
    fun `a stacked balance is read as one phrase`() {
        composeRule.setContent {
            AppTheme { BalanceLabel(paise = -90_000, layout = BalanceLayout.Stacked) }
        }

        composeRule.onNodeWithContentDescription("you owe 900 rupees").assertExists()
    }

    @Test
    fun `an inline balance shows the words and is read with rupees`() {
        composeRule.setContent {
            AppTheme { BalanceLabel(paise = 235_000) }
        }

        composeRule
            .onNodeWithText("you're owed ₹2,350")
            .assertContentDescriptionEquals("you're owed 2350 rupees")
    }
}
