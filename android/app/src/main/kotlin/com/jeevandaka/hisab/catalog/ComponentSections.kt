package com.jeevandaka.hisab.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.core.designsystem.R as DesignSystemR
import com.jeevandaka.hisab.core.designsystem.component.Avatar
import com.jeevandaka.hisab.core.designsystem.component.AvatarPerson
import com.jeevandaka.hisab.core.designsystem.component.AvatarStack
import com.jeevandaka.hisab.core.designsystem.component.BalanceLabel
import com.jeevandaka.hisab.core.designsystem.component.BalanceLayout
import com.jeevandaka.hisab.core.designsystem.component.ButtonSize
import com.jeevandaka.hisab.core.designsystem.component.ChoiceChip
import com.jeevandaka.hisab.core.designsystem.component.IconTile
import com.jeevandaka.hisab.core.designsystem.component.IconTileTone
import com.jeevandaka.hisab.core.designsystem.component.PrimaryButton
import com.jeevandaka.hisab.core.designsystem.component.SecondaryButton
import com.jeevandaka.hisab.core.designsystem.component.SegmentedControl
import com.jeevandaka.hisab.core.designsystem.component.StatusBadge
import com.jeevandaka.hisab.core.designsystem.component.SurfaceCard
import com.jeevandaka.hisab.core.designsystem.component.TertiaryButton
import com.jeevandaka.hisab.core.designsystem.icon.AppIcons
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

// The catalog's second half: every Week 1 component, in the order of the design board, with
// the words the real screens will use. Buttons do nothing when tapped; chips and tabs remember
// what you pick, so you can try them.

/** The three buttons, turned off, and the large one with an icon. */
@Composable
internal fun ButtonsSection(modifier: Modifier = Modifier) {
    CatalogSection(title = "Buttons", modifier = modifier) {
        ButtonRow(enabled = true)
        Caption("Turned off:")
        ButtonRow(enabled = false)
        Caption("Large, with an icon:")
        PrimaryButton(
            text = "Add expense",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            leadingIcon = AppIcons.Add,
            size = ButtonSize.Large
        )
    }
}

@Composable
private fun ButtonRow(enabled: Boolean, modifier: Modifier = Modifier) {
    // A FlowRow puts what doesn't fit on the next line, for narrow phones and big fonts.
    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
    ) {
        PrimaryButton(text = "Settle up", onClick = {}, enabled = enabled)
        SecondaryButton(text = "Paid in cash", onClick = {}, enabled = enabled)
        TertiaryButton(text = "Remind", onClick = {}, enabled = enabled)
    }
}

/** Choice chips, plain as on the board and with icons. Each row is one choice. */
@Composable
internal fun ChipsSection(modifier: Modifier = Modifier) {
    // rememberSaveable keeps your pick when the phone rotates.
    var plainChoice by rememberSaveable { mutableIntStateOf(0) }
    var iconChoice by rememberSaveable { mutableIntStateOf(1) }
    // AppIcons are read during composition, so this list is made here and not at the top level.
    val icons = listOf(AppIcons.Restaurant, AppIcons.Flight, AppIcons.Home)
    CatalogSection(title = "Chips", modifier = modifier) {
        ChipRow(selectedIndex = plainChoice, onSelect = { plainChoice = it })
        ChipRow(selectedIndex = iconChoice, onSelect = { iconChoice = it }, icons = icons)
    }
}

@Composable
private fun ChipRow(
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<ImageVector>? = null
) {
    FlowRow(
        // selectableGroup tells TalkBack these chips are one choice: "1 of 3".
        modifier = modifier.selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs),
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
    ) {
        ChipLabels.forEachIndexed { index, label ->
            ChoiceChip(
                label = label,
                selected = index == selectedIndex,
                onClick = { onSelect(index) },
                leadingIcon = icons?.get(index)
            )
        }
    }
}

private val ChipLabels = listOf("Food", "Travel", "Rent")

/** Segmented controls: the split types, and a two-option one. */
@Composable
internal fun TabsSection(modifier: Modifier = Modifier) {
    var split by rememberSaveable { mutableIntStateOf(0) }
    var view by rememberSaveable { mutableIntStateOf(0) }
    CatalogSection(title = "Tabs", modifier = modifier) {
        SegmentedControl(options = SplitOptions, selectedIndex = split, onSelect = { split = it })
        SegmentedControl(options = ViewOptions, selectedIndex = view, onSelect = { view = it })
        Caption("The thumb slides to your pick with the theme's soft spring.")
    }
}

private val SplitOptions = listOf("Equal", "Exact", "Percent")
private val ViewOptions = listOf("Expenses", "Balances")

/** Balances in words and colour: one line for list rows, two lines for the end of a card. */
@Composable
internal fun BalancesSection(modifier: Modifier = Modifier) {
    CatalogSection(title = "Balances", modifier = modifier) {
        BalanceLabel(paise = -40_000)
        BalanceLabel(paise = 180_000)
        BalanceLabel(paise = 0)
        Caption("Stacked, for the end of a card's row:")
        Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xl)) {
            BalanceLabel(paise = -90_000, layout = BalanceLayout.Stacked)
            BalanceLabel(paise = 235_000, layout = BalanceLayout.Stacked)
        }
    }
}

/** The status badge for changes that are saved on the phone but not yet on the server. */
@Composable
internal fun StatusSection(modifier: Modifier = Modifier) {
    CatalogSection(title = "Status", modifier = modifier) {
        StatusBadge(text = stringResource(DesignSystemR.string.status_waiting_to_sync))
    }
}

/** Avatars: a stack of four, a stack with more people than fit, and two sizes. */
@Composable
internal fun PeopleSection(modifier: Modifier = Modifier) {
    CatalogSection(title = "People", modifier = modifier) {
        AvatarStack(people = SamplePeople.take(4))
        AvatarStack(people = SamplePeople)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
        ) {
            Avatar(name = "Riya", id = "u2")
            Avatar(name = "Riya", id = "u2", size = 48.dp)
        }
        Caption("Each person's colour comes from their ID, so it's the same on every screen.")
    }
}

// The IDs u1 to u4 pick the four avatar colours in order (grey, indigo, pink, amber), so the
// first stack shows every colour. ("u1".hashCode() is 3676, and 3676 mod 4 is 0.)
private val SamplePeople = listOf(
    AvatarPerson(name = "Jeevan", id = "u1"),
    AvatarPerson(name = "Riya", id = "u2"),
    AvatarPerson(name = "Priya", id = "u3"),
    AvatarPerson(name = "Anil", id = "u4"),
    AvatarPerson(name = "Meera", id = "u5"),
    AvatarPerson(name = "Karan", id = "u6")
)

/** Every icon in AppIcons, with its name, and the icon tiles. */
@Composable
internal fun IconsSection(modifier: Modifier = Modifier) {
    // AppIcons are read during composition, so this list is made here and not at the top level.
    val icons = listOf(
        "Add" to AppIcons.Add,
        "Check" to AppIcons.Check,
        "CurrencyRupee" to AppIcons.CurrencyRupee,
        "DarkMode" to AppIcons.DarkMode,
        "Flight" to AppIcons.Flight,
        "Home" to AppIcons.Home,
        "LightMode" to AppIcons.LightMode,
        "Restaurant" to AppIcons.Restaurant,
        "Schedule" to AppIcons.Schedule
    )
    CatalogSection(title = "Icons", modifier = modifier) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
        ) {
            icons.forEach { (name, icon) -> IconSample(name = name, icon = icon) }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
        ) {
            IconTile(icon = AppIcons.Flight)
            IconTile(icon = AppIcons.Restaurant, tone = IconTileTone.Neutral)
            IconTile(icon = AppIcons.Home, size = 40.dp)
        }
        Caption("Tiles: accent, neutral, and the 40 dp size used in expense rows.")
    }
}

@Composable
private fun IconSample(name: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .widthIn(min = 64.dp)
            .semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xxs)
    ) {
        // The name below says what it is, so the icon itself is decoration.
        Icon(imageVector = icon, contentDescription = null, tint = AppTheme.colors.ink)
        Caption(name)
    }
}

/**
 * A group card as on the Groups screen. Cards sit on the page, not inside another card, so this
 * section has a title but no card of its own.
 */
@Composable
internal fun CardSection(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
    ) {
        SectionTitle(text = "Card", modifier = Modifier.padding(horizontal = AppTheme.spacing.md))
        SurfaceCard(modifier = Modifier.fillMaxWidth(), onClick = {}) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
            ) {
                IconTile(icon = AppIcons.Flight)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Goa Trip",
                        style = AppTheme.type.heading,
                        color = AppTheme.colors.ink
                    )
                    Text(
                        text = "4 members · 14–15 Nov",
                        style = AppTheme.type.label,
                        color = AppTheme.colors.muted
                    )
                }
                BalanceLabel(paise = -90_000, layout = BalanceLayout.Stacked)
            }
        }
        Caption(
            text = "Tap it: the whole card is one button, and TalkBack reads it as one item.",
            modifier = Modifier.padding(horizontal = AppTheme.spacing.md)
        )
    }
}

/** A button to press and hold, the motion tokens, and the phone's "Remove animations" state. */
@Composable
internal fun MotionSection(modifier: Modifier = Modifier) {
    val motion = AppTheme.motion
    CatalogSection(title = "Motion", modifier = modifier) {
        PrimaryButton(text = "Press and hold me", onClick = {})
        Caption(
            if (motion.reduceMotion) {
                "Remove animations is on, so nothing moves and effects show their end state."
            } else {
                "Buttons shrink to 98% while pressed. Turn on Remove animations in the phone's " +
                    "accessibility settings, and motion stops."
            }
        )
        TokenRow(name = "press", value = "${motion.press} ms")
        TokenRow(name = "fade", value = "${motion.fade} ms")
        TokenRow(name = "appear", value = "${motion.appear} ms")
        TokenRow(name = "slide", value = "${motion.slide} ms")
        TokenRow(name = "expand", value = "${motion.expand} ms")
        TokenRow(name = "countUp", value = "${motion.countUp} ms")
        TokenRow(name = "celebrate", value = "${motion.celebrate} ms")
        TokenRow(name = "spring damping", value = "${motion.springDampingRatio}")
        TokenRow(name = "spring stiffness", value = "${motion.springStiffness.toInt()}")
    }
}

/** A token's name on the left and its value on the right. */
@Composable
private fun TokenRow(name: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = name, style = AppTheme.type.label, color = AppTheme.colors.ink)
        Text(text = value, style = AppTheme.type.amountSmall, color = AppTheme.colors.muted)
    }
}
