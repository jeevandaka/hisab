package com.jeevandaka.hisab.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.R
import com.jeevandaka.hisab.core.designsystem.R as DesignSystemR
import com.jeevandaka.hisab.core.designsystem.brand.BrandMark
import com.jeevandaka.hisab.core.designsystem.brand.BrandMarkSize
import com.jeevandaka.hisab.core.designsystem.brand.BrandPalette
import com.jeevandaka.hisab.core.designsystem.brand.brandString
import com.jeevandaka.hisab.core.designsystem.component.AmountText
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme
import com.jeevandaka.hisab.core.designsystem.theme.StatusColors
import com.jeevandaka.hisab.core.designsystem.theme.contrastRatio

// The catalog's first half: the foundations every component is built from. Brand, colours,
// money colours, type, and space and shape.

/** The brand mark, a sentence with the product name filled in, and the indigo shades. */
@Composable
internal fun BrandSection(modifier: Modifier = Modifier) {
    CatalogSection(title = "Brand", modifier = modifier) {
        BrandMark(size = BrandMarkSize.Large)
        // The sentence leaves a blank for the product name, and brandString fills it in.
        // Change brand.name in gradle.properties and this line changes with no code change.
        Text(
            text = brandString(R.string.catalog_brand_sentence),
            style = AppTheme.type.body,
            color = AppTheme.colors.ink
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
        ) {
            BrandShades.forEach { (name, color) -> ShadeSwatch(name = name, color = color) }
        }
        Caption("The accent is 600. Screens use the colour roles below, never these shades.")
    }
}

// The catalog is the one place that shows BrandPalette's raw shades. Everything else uses
// the roles in AppColors.
private val BrandShades: List<Pair<String, Color>> = listOf(
    "100" to BrandPalette.Indigo100,
    "200" to BrandPalette.Indigo200,
    "300" to BrandPalette.Indigo300,
    "600" to BrandPalette.Indigo600,
    "700" to BrandPalette.Indigo700,
    "800" to BrandPalette.Indigo800,
    "900" to BrandPalette.Indigo900,
    "950" to BrandPalette.Indigo950,
    "Night" to BrandPalette.IndigoNight
)

@Composable
private fun ShadeSwatch(name: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = "Indigo $name, ${color.hex()}"
        },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xxs)
    ) {
        Swatch(color = color)
        Text(text = name, style = AppTheme.type.caption, color = AppTheme.colors.muted)
    }
}

/**
 * The colour roles of the current mode, shown in pairs: a text colour on the background it's
 * used on, with the contrast ratio worked out from the real colours. Flip the switch at the top
 * to see the other mode.
 */
@Composable
internal fun ColoursSection(modifier: Modifier = Modifier) {
    val c = AppTheme.colors
    val mode = if (c.isDark) "dark" else "light"
    CatalogSection(title = "Colours · $mode", modifier = modifier) {
        ColourPair("ink on ground", c.ink, c.ground, "Main text on the page")
        ColourPair("ink on surface", c.ink, c.surface, "Main text on cards")
        ColourPair("muted on surface", c.muted, c.surface, "Hints, dates and second lines")
        ColourPair("accentText on surface", c.accentText, c.surface, "Text buttons and links")
        ColourPair("onAccent on accent", c.onAccent, c.accent, "Filled buttons, the brand mark")
        ColourPair("onAccentTint on accentTint", c.onAccentTint, c.accentTint, "Selected chips")
        ColourPair("onAccentDeep on accentDeep", c.onAccentDeep, c.accentDeep, "The balance card")
        ColourPair("onNeutralTint on neutralTint", c.onNeutralTint, c.neutralTint, "Neutral tiles")
        ColourPair("ink on thumb", c.ink, c.thumb, "The selected tab")
        ColourPair("muted on track", c.muted, c.track, "The other tabs")
        LineSample("outline", c.outline, "Borders of chips and outlined buttons")
        LineSample("divider", c.divider, "Thin lines between rows")
        Caption("Text needs 4.5:1. ContrastTest checks every pair in CI, in light and dark.")
    }
}

/** "Aa" in [foreground] on [background], their names and hex codes, and the contrast ratio. */
@Composable
private fun ColourPair(
    name: String,
    foreground: Color,
    background: Color,
    use: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
    ) {
        Swatch(color = background, modifier = Modifier.clearAndSetSemantics {}) {
            Text(text = "Aa", style = AppTheme.type.heading, color = foreground)
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, style = AppTheme.type.label, color = AppTheme.colors.ink)
            Caption("${foreground.hex()} on ${background.hex()} · $use")
        }
        Text(
            text = ratioText(contrastRatio(foreground, background)),
            style = AppTheme.type.amountSmall,
            color = AppTheme.colors.ink
        )
    }
}

/** A line colour, drawn as a 1 dp border like the borders that use it. No contrast minimum. */
@Composable
private fun LineSample(name: String, color: Color, use: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
    ) {
        Box(
            modifier = Modifier
                .size(SwatchSize)
                .border(1.dp, color, AppTheme.shapes.tile)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, style = AppTheme.type.label, color = AppTheme.colors.ink)
            Caption("${color.hex()} · $use")
        }
    }
}

/**
 * The three money colours, each with its words: a badge (text on fill), a bar on its grey track,
 * and the contrast ratios that matter.
 */
@Composable
internal fun MoneySection(modifier: Modifier = Modifier) {
    val money = AppTheme.money
    CatalogSection(title = "Money", modifier = modifier) {
        MoneySample(
            name = "owed",
            words = stringResource(DesignSystemR.string.balance_you_are_owed),
            colors = money.owed,
            barShare = 0.7f
        )
        MoneySample(
            name = "owe",
            words = stringResource(DesignSystemR.string.balance_you_owe),
            colors = money.owe,
            barShare = 0.45f
        )
        MoneySample(
            name = "pending",
            words = stringResource(DesignSystemR.string.status_waiting_to_sync),
            colors = money.pending,
            barShare = 0.25f
        )
        Caption("Money colours always come with words. Bars need 3:1 against their track.")
    }
}

@Composable
private fun MoneySample(
    name: String,
    words: String,
    colors: StatusColors,
    barShare: Float,
    modifier: Modifier = Modifier
) {
    val surface = AppTheme.colors.surface
    val track = AppTheme.colors.neutralTint
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
        ) {
            Text(
                text = words,
                modifier = Modifier
                    .clip(AppTheme.shapes.pill)
                    .background(colors.fill)
                    .padding(horizontal = AppTheme.spacing.xs, vertical = AppTheme.spacing.xxs),
                style = AppTheme.type.label,
                color = colors.text
            )
            Text(text = name, style = AppTheme.type.label, color = AppTheme.colors.ink)
        }
        // The bar on its track, as in the balance charts.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(AppTheme.shapes.pill)
                .background(track)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(barShare)
                    .fillMaxHeight()
                    .clip(AppTheme.shapes.pill)
                    .background(colors.bar)
            )
        }
        Caption(
            "text ${colors.text.hex()}: ${ratioText(contrastRatio(colors.text, surface))} " +
                "on surface, ${ratioText(contrastRatio(colors.text, colors.fill))} " +
                "on fill ${colors.fill.hex()}"
        )
        Caption("bar ${colors.bar.hex()}: ${ratioText(contrastRatio(colors.bar, track))} on track")
    }
}

/** The six text styles and the three amount styles, each with its size and weight. */
@Composable
internal fun TypeSection(modifier: Modifier = Modifier) {
    val type = AppTheme.type
    CatalogSection(title = "Type · Inter", modifier = modifier) {
        AmountSample(paise = 1_320_000, name = "Display and amountLarge", style = type.display)
        TextSample(text = "Goa Trip", name = "Title", style = type.title)
        TextSample(text = "Who owes whom", name = "Heading", style = type.heading)
        TextSample(text = "Dinner at the shack", name = "Body", style = type.body)
        TextSample(text = "Paid by you", name = "Label", style = type.label)
        TextSample(text = "you owe", name = "Caption", style = type.caption)
        AmountSample(paise = 123_456_789, name = "Amount", style = type.amount)
        AmountSample(paise = 33_334, name = "Amount small", style = type.amountSmall)
        Caption("Every amount uses tabular figures, so columns of rupees line up.")
    }
}

@Composable
private fun TextSample(
    text: String,
    name: String,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = text, style = style, color = AppTheme.colors.ink)
        Caption(typeSpec(name, style))
    }
}

/** An amount through AmountText, so it also shows the Indian digit grouping. */
@Composable
private fun AmountSample(
    paise: Long,
    name: String,
    style: TextStyle,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        AmountText(paise = paise, style = style)
        Caption(typeSpec(name, style))
    }
}

/** The spacing steps as bars of their real width, and the three corner shapes. */
@Composable
internal fun SpaceAndShapeSection(modifier: Modifier = Modifier) {
    val spacing = AppTheme.spacing
    val steps = listOf(
        "xxs" to spacing.xxs,
        "xs" to spacing.xs,
        "sm" to spacing.sm,
        "md" to spacing.md,
        "lg" to spacing.lg,
        "xl" to spacing.xl,
        "xxl" to spacing.xxl
    )
    CatalogSection(title = "Space and shape", modifier = modifier) {
        steps.forEach { (name, size) -> SpaceSample(name = name, size = size) }
        Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)) {
            ShapeSample(name = "tile", shape = AppTheme.shapes.tile)
            ShapeSample(name = "card", shape = AppTheme.shapes.card)
            ShapeSample(name = "pill", shape = AppTheme.shapes.pill)
        }
        Caption("Everything you can tap is at least 48 × 48 dp, even when it looks smaller.")
    }
}

@Composable
private fun SpaceSample(name: String, size: Dp, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
    ) {
        Text(
            text = "$name · ${size.value.toInt()} dp",
            modifier = Modifier.widthIn(min = 96.dp),
            style = AppTheme.type.label,
            color = AppTheme.colors.ink
        )
        Box(
            modifier = Modifier
                .width(size)
                .height(12.dp)
                .background(AppTheme.colors.accent)
        )
    }
}

@Composable
private fun ShapeSample(name: String, shape: CornerBasedShape, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.semantics(mergeDescendants = true) {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xxs)
    ) {
        Box(
            modifier = Modifier
                .size(width = 72.dp, height = 48.dp)
                .clip(shape)
                .background(AppTheme.colors.accentTint)
        )
        Caption(name)
    }
}

/**
 * A square of [color] with a thin outline, so white still shows on a white card. Anything in
 * [content] sits in the middle.
 */
@Composable
private fun Swatch(
    color: Color,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    Box(
        modifier = modifier
            .size(SwatchSize)
            .clip(AppTheme.shapes.tile)
            .background(color)
            .border(1.dp, AppTheme.colors.outline, AppTheme.shapes.tile),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

private val SwatchSize = 48.dp
