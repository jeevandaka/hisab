package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/** Checks what TalkBack learns about the controls: what is selected, and where it sits. */
@RunWith(RobolectricTestRunner::class)
class ControlsSemanticsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val splitTypes = listOf("Equal", "Exact", "Percent")

    @Test
    fun `segmented control says which option is selected and where it sits`() {
        composeRule.setContent {
            AppTheme { SegmentedControl(options = splitTypes, selectedIndex = 0, onSelect = {}) }
        }

        // TalkBack builds "Equal, selected, 1 of 3" from these properties.
        composeRule.onNodeWithText("Equal")
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
            .assert(isItem(index = 0))
        composeRule.onNodeWithText("Percent").assertIsNotSelected().assert(isItem(index = 2))
        composeRule.onNode(isRowOf(count = 3)).assertExists()
    }

    @Test
    fun `tapping an option selects it`() {
        var selected by mutableIntStateOf(0)
        composeRule.setContent {
            AppTheme {
                SegmentedControl(
                    options = splitTypes,
                    selectedIndex = selected,
                    onSelect = { selected = it }
                )
            }
        }

        composeRule.onNodeWithText("Exact").performClick()

        composeRule.onNodeWithText("Exact").assertIsSelected()
        composeRule.onNodeWithText("Equal").assertIsNotSelected()
    }

    @Test
    fun `chip says whether it is selected`() {
        composeRule.setContent {
            AppTheme { ChoiceChip(label = "Food", selected = true, onClick = {}) }
        }

        composeRule.onNodeWithText("Food").assertIsSelected()
    }

    @Test
    fun `avatar stack reads the names and how many more`() {
        val people = listOf("Jeevan", "Riya", "Priya", "Anil", "Meera", "Sam")
            .mapIndexed { i, name -> AvatarPerson(name = name, id = "u$i") }

        composeRule.setContent { AppTheme { AvatarStack(people = people) } }

        // max = 4 circles: three avatars, then "+3".
        composeRule.onNodeWithContentDescription("Jeevan, Riya, Priya and 3 more").assertExists()
    }

    @Test
    fun `avatar stack that fits names everyone`() {
        val people = listOf("Jeevan", "Riya", "Priya", "Anil")
            .mapIndexed { i, name -> AvatarPerson(name = name, id = "u$i") }

        composeRule.setContent { AppTheme { AvatarStack(people = people) } }

        composeRule.onNodeWithContentDescription("Jeevan, Riya, Priya, Anil").assertExists()
    }

    private fun isItem(index: Int) = SemanticsMatcher("is item ${index + 1} in its row") {
        it.config.getOrNull(SemanticsProperties.CollectionItemInfo)?.columnIndex == index
    }

    private fun isRowOf(count: Int) = SemanticsMatcher("is a row of $count options") {
        it.config.getOrNull(SemanticsProperties.CollectionInfo)?.columnCount == count
    }
}
