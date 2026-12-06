package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.core.designsystem.R
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme
import com.jeevandaka.hisab.core.designsystem.theme.AvatarColors

/** One person in an [AvatarStack]: the name gives the initial, and the ID picks the colour. */
@Immutable
data class AvatarPerson(val name: String, val id: String)

/**
 * A person's initial in a coloured circle.
 *
 * The colour comes from the person's [id], not their name, so it stays the same on every
 * screen, even if two people share a name or someone changes theirs.
 *
 * TalkBack skips it, because the name is usually written next to it. If an avatar stands
 * alone, such as an account button, give the button a description.
 *
 * @param size the circle's width and height. The initial scales with it.
 */
@Composable
fun Avatar(name: String, id: String, modifier: Modifier = Modifier, size: Dp = AvatarSize) {
    val colors = avatarColorsFor(id)
    AvatarCircle(
        text = initialOf(name),
        fill = colors.fill,
        textColor = colors.text,
        size = size,
        modifier = modifier
    )
}

/**
 * A row of overlapping avatars, such as the members of a group. When there are more people
 * than [max], the last circle shows how many more ("+3").
 *
 * TalkBack reads it as one item: "Jeevan, Riya, Priya and 3 more".
 *
 * @param max the most circles to draw, counting the "+3" circle.
 * @param ringColor the colour behind the stack. Each avatar gets a 2 dp ring in it, which
 *   separates it from the one it overlaps. Use the card's colour (the default) or, on the
 *   page itself, `AppTheme.colors.ground`.
 */
@Composable
fun AvatarStack(
    people: List<AvatarPerson>,
    modifier: Modifier = Modifier,
    max: Int = 4,
    size: Dp = AvatarSize,
    ringColor: Color = AppTheme.colors.surface
) {
    require(max >= 2) { "max must leave room for at least one avatar and the \"+\" circle." }

    // With 6 people and max 4: three avatars, then "+3". There is never a "+1": that circle
    // would hide exactly one person, so we draw that person instead.
    val hidden = if (people.size > max) people.size - (max - 1) else 0
    val shown = if (hidden > 0) people.take(max - 1) else people
    val names = shown.joinToString(separator = ", ") { it.name }
    val description = if (hidden > 0) {
        pluralStringResource(R.plurals.avatar_stack_description_more, hidden, names, hidden)
    } else {
        names
    }
    val ring = Modifier.border(width = RingWidth, color = ringColor, shape = CircleShape)

    Row(
        // One description for the whole stack, instead of TalkBack stopping at every letter.
        modifier = modifier.clearAndSetSemantics { contentDescription = description },
        // A negative gap makes each circle overlap the one before it.
        horizontalArrangement = Arrangement.spacedBy(-AvatarOverlap)
    ) {
        shown.forEach { person ->
            Avatar(name = person.name, id = person.id, size = size, modifier = ring)
        }
        if (hidden > 0) {
            AvatarCircle(
                text = stringResource(R.string.avatar_stack_hidden, hidden),
                fill = AppTheme.colors.neutralTint,
                textColor = AppTheme.colors.onNeutralTint,
                size = size,
                modifier = ring
            )
        }
    }
}

/** The circle both [Avatar] and the "+3" circle are drawn with. */
@Composable
private fun AvatarCircle(
    text: String,
    fill: Color,
    textColor: Color,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(fill)
            .clearAndSetSemantics {},
        contentAlignment = Alignment.Center
    ) {
        Text(text = text, style = initialStyle(size), color = textColor)
    }
}

/**
 * The initial is 40% of the circle, as in the designs. It's sized from the circle (dp), not
 * from the phone's font size setting, because the circle doesn't grow: a bigger letter would
 * spill out of it. The name next to the avatar does follow the font size.
 */
@Composable
private fun initialStyle(size: Dp): TextStyle {
    val fontSize = with(LocalDensity.current) { (size * 0.4f).toSp() }
    return AppTheme.type.label.copy(
        fontWeight = FontWeight.SemiBold,
        fontSize = fontSize,
        lineHeight = fontSize
    )
}

@Composable
@ReadOnlyComposable
private fun avatarColorsFor(id: String): AvatarColors {
    val palette = AppTheme.colors.avatars
    return palette[avatarColorIndex(id, palette.size)]
}

/**
 * Picks a colour for an ID: the same ID always gives the same index, on every phone.
 *
 * `String.hashCode()` is fixed by the Java language rules, so it doesn't change between runs
 * or phones. But it can be negative, and `%` keeps the sign (-7 % 4 is -3), which would crash
 * the list lookup. [mod] always gives 0 or more. Taking `abs` first isn't enough either:
 * `abs(Int.MIN_VALUE)` is still negative.
 */
internal fun avatarColorIndex(id: String, paletteSize: Int): Int = id.hashCode().mod(paletteSize)

/**
 * The first letter of a name, in capitals: "riya" gives "R". It takes the first whole
 * character, so a name starting with an emoji keeps the emoji intact, and an empty name
 * gives "?".
 */
internal fun initialOf(name: String): String {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return "?"
    // Some characters, such as emoji, take two Java chars. A code point is the whole character.
    val first = String(Character.toChars(trimmed.codePointAt(0)))
    return first.uppercase()
}

// Sizes from the designs: 30 dp avatars with a 2 dp ring, overlapping by 8 dp.
private val AvatarSize = 30.dp
private val RingWidth = 2.dp
private val AvatarOverlap = 8.dp

@ThemePreviews
@Composable
private fun AvatarPreview() {
    val people = listOf("Jeevan", "Riya", "Priya", "Anil", "Meera", "Sam").mapIndexed { i, name ->
        AvatarPerson(name = name, id = "u${i + 1}")
    }
    AppTheme {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)) {
                people.take(4).forEach { Avatar(name = it.name, id = it.id, size = 36.dp) }
            }
            AvatarStack(people = people.take(4), ringColor = AppTheme.colors.ground)
            AvatarStack(people = people, ringColor = AppTheme.colors.ground)
        }
    }
}
