package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Everything you can tap must be at least 48 × 48 dp, even when it looks smaller (Topic 8 of
 * the week doc). Each test draws one component and checks two things:
 *
 * 1. The space it takes on screen. If a chip drew 36 dp and took only 36 dp, the next row
 *    could sit inside its touch area, and taps would land on the wrong thing.
 * 2. The area that accepts a tap, for every clickable part inside it.
 *
 * Only the first check can fail today: Compose itself stretches the tap area of anything small
 * to 48 dp. The second check guards our components if that ever changes.
 */
@RunWith(RobolectricTestRunner::class)
class TouchTargetTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `primary button`() = assertEasyToTap {
        PrimaryButton(text = "Settle up", onClick = {})
    }

    @Test
    fun `secondary button`() = assertEasyToTap {
        SecondaryButton(text = "Paid in cash", onClick = {})
    }

    @Test
    fun `tertiary button, which draws no box`() = assertEasyToTap {
        TertiaryButton(text = "Remind", onClick = {})
    }

    @Test
    fun `chip that looks 36 dp tall`() = assertEasyToTap {
        ChoiceChip(label = "Rent", selected = false, onClick = {})
    }

    @Test
    fun `chip with a one-letter label is still 48 dp wide`() = assertEasyToTap {
        ChoiceChip(label = "A", selected = true, onClick = {})
    }

    @Test
    fun `every option of a segmented control`() = assertEasyToTap {
        SegmentedControl(
            options = listOf("Equal", "Exact", "Percent"),
            selectedIndex = 0,
            onSelect = {},
            modifier = Modifier.width(320.dp)
        )
    }

    @Test
    fun `clickable card with one short line`() = assertEasyToTap {
        SurfaceCard(onClick = {}) { Text(text = "Rent") }
    }

    private fun assertEasyToTap(component: @Composable () -> Unit) {
        composeRule.setContent {
            AppTheme {
                // A plain box that is exactly as big as the space the component takes.
                Box(modifier = Modifier.testTag(HOST)) { component() }
            }
        }

        composeRule.onNodeWithTag(HOST)
            .assertHeightIsAtLeast(MIN_TOUCH)
            .assertWidthIsAtLeast(MIN_TOUCH)

        val clickables = composeRule.onAllNodes(hasClickAction()).fetchSemanticsNodes()
        assertTrue("Found nothing clickable", clickables.isNotEmpty())
        clickables.forEach { node ->
            val touch = node.touchBoundsInRoot
            with(composeRule.density) {
                val width = touch.width.toDp()
                val height = touch.height.toDp()
                assertTrue(
                    "A clickable part accepts taps on only $width × $height",
                    width >= MIN_TOUCH - TOLERANCE && height >= MIN_TOUCH - TOLERANCE
                )
            }
        }
    }

    private companion object {
        const val HOST = "host"
        val MIN_TOUCH = 48.dp

        /** Pixels don't always divide into whole dp, so allow half a dp, as Compose's checks do. */
        val TOLERANCE = 0.5.dp
    }
}
