package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.core.designsystem.icon.AppIcons
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/**
 * One choice from a small set, such as the category of an expense (Food, Travel, Rent).
 *
 * It *looks* 36 dp tall but takes 48 dp of space, so it's as easy to tap as a button. Put a
 * row of chips in a parent with `Modifier.selectableGroup()`, so TalkBack knows they belong
 * together. TalkBack reads a chip as "Food, selected" or "Travel, not selected".
 */
@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null
) {
    val colors = AppTheme.colors
    val shape = AppTheme.shapes.pill
    val fill = if (selected) colors.accentTint else colors.surface
    val content = if (selected) colors.onAccentTint else colors.ink
    // accentText, not accent: the accent is too faint on the dark tint (2.05:1).
    val border = if (selected) colors.accentText else colors.outline
    Row(
        modifier = modifier
            // The chip draws 36 dp, and this reserves 48 dp around it, so no neighbour can sit
            // inside its touch area. Compose sends taps in the extra space to the chip.
            .minimumInteractiveComponentSize()
            // A minimum, so the chip grows with the phone's font size instead of cutting text.
            .heightIn(min = ChipHeight)
            .clip(shape)
            .background(fill)
            .border(width = 1.dp, color = border, shape = shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = ChipPadding, vertical = AppTheme.spacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = content
            )
        }
        Text(
            text = label,
            style = AppTheme.type.label.copy(
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            ),
            color = content
        )
    }
}

// Sizes from the design board (09-design-system.png).
private val ChipHeight = 36.dp
private val ChipPadding = 14.dp

@ThemePreviews
@Composable
private fun ChoiceChipPreview() {
    AppTheme {
        var selected by remember { mutableIntStateOf(0) }
        val options = listOf(
            "Food" to AppIcons.Restaurant,
            "Travel" to AppIcons.Flight,
            "Rent" to AppIcons.Home
        )
        Box(modifier = Modifier.padding(AppTheme.spacing.md)) {
            Row(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
            ) {
                options.forEachIndexed { index, (label, icon) ->
                    ChoiceChip(
                        label = label,
                        selected = index == selected,
                        onClick = { selected = index },
                        leadingIcon = icon
                    )
                }
            }
        }
    }
}
