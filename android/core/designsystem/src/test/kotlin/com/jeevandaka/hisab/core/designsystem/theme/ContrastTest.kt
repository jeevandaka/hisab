package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Checks that every text colour is readable on the background it sits on, in light and dark
 * mode, using the WCAG 2 contrast ratio. Change a colour (for example the accent in
 * BrandPalette), run this test, and a failure lists every pair that became too faint.
 */
class ContrastTest {

    @Test
    fun `contrast ratio matches known WCAG values`() {
        assertEquals(21.0, contrastRatio(Color.Black, Color.White), 0.001)
        assertEquals(1.0, contrastRatio(Color.White, Color.White), 0.001)
        // #767676 is known as the lightest grey that passes 4.5:1 on white (4.54:1).
        assertEquals(4.54, contrastRatio(Color(0xFF767676), Color.White), 0.005)
    }

    @Test
    fun `order of the two colours does not matter`() {
        val accent = Color(0xFF4F46E5)
        assertEquals(contrastRatio(Color.White, accent), contrastRatio(accent, Color.White), 0.0)
    }

    @Test
    fun `light colours are readable`() {
        assertReadable(tokenChecks(LightAppColors, LightMoneyColors))
    }

    @Test
    fun `dark colours are readable`() {
        assertReadable(tokenChecks(DarkAppColors, DarkMoneyColors))
    }

    @Test
    fun `material colour slots are readable in light mode`() {
        assertReadable(materialChecks(LightAppColors))
    }

    @Test
    fun `material colour slots are readable in dark mode`() {
        assertReadable(materialChecks(DarkAppColors))
    }

    @Test
    fun `avatar initials are readable`() {
        assertReadable(avatarChecks("light", LightAppColors) + avatarChecks("dark", DarkAppColors))
    }

    @Test
    fun `light and dark have the same number of avatar colours`() {
        // A person's colour is picked by its position in the list, so the lists must line up.
        assertEquals(LightAppColors.avatars.size, DarkAppColors.avatars.size)
    }

    private data class Check(
        val name: String,
        val foreground: Color,
        val background: Color,
        val minimum: Double
    )

    private fun tokenChecks(colors: AppColors, money: MoneyColors): List<Check> {
        val c = colors
        val roles = listOf(
            Check("ink on ground", c.ink, c.ground, TEXT),
            Check("ink on surface", c.ink, c.surface, TEXT),
            Check("muted on ground", c.muted, c.ground, TEXT),
            Check("muted on surface", c.muted, c.surface, TEXT),
            Check("accentText on ground", c.accentText, c.ground, TEXT),
            Check("accentText on surface", c.accentText, c.surface, TEXT),
            Check("onAccent on accent", c.onAccent, c.accent, TEXT),
            Check("onAccentTint on accentTint", c.onAccentTint, c.accentTint, TEXT),
            Check("onAccentDeep on accentDeep", c.onAccentDeep, c.accentDeep, TEXT),
            Check("onNeutralTint on neutralTint", c.onNeutralTint, c.neutralTint, TEXT),
            Check("ink on track", c.ink, c.track, TEXT),
            Check("muted on track", c.muted, c.track, TEXT),
            Check("ink on thumb", c.ink, c.thumb, TEXT)
        )
        val statuses = listOf("owed" to money.owed, "owe" to money.owe, "pending" to money.pending)
        val moneyChecks = statuses.flatMap { (name, status) ->
            listOf(
                Check("$name text on its fill", status.text, status.fill, TEXT),
                Check("$name text on surface", status.text, c.surface, TEXT),
                Check("$name text on ground", status.text, c.ground, TEXT),
                Check("$name bar on its track", status.bar, c.neutralTint, NON_TEXT)
            )
        }
        return roles + moneyChecks
    }

    private fun materialChecks(colors: AppColors): List<Check> {
        val s = colors.toMaterialColorScheme()
        return listOf(
            Check("onPrimary on primary", s.onPrimary, s.primary, TEXT),
            Check("primary on surface", s.primary, s.surface, TEXT),
            Check("primary on background", s.primary, s.background, TEXT),
            Check(
                "onPrimaryContainer on primaryContainer",
                s.onPrimaryContainer,
                s.primaryContainer,
                TEXT
            ),
            Check(
                "onSecondaryContainer on secondaryContainer",
                s.onSecondaryContainer,
                s.secondaryContainer,
                TEXT
            ),
            Check("onSurface on surface", s.onSurface, s.surface, TEXT),
            Check("onSurfaceVariant on surface", s.onSurfaceVariant, s.surface, TEXT),
            Check("onSurfaceVariant on surfaceVariant", s.onSurfaceVariant, s.surfaceVariant, TEXT),
            Check("onSurface on surfaceContainerHigh", s.onSurface, s.surfaceContainerHigh, TEXT),
            Check(
                "onSurface on surfaceContainerHighest",
                s.onSurface,
                s.surfaceContainerHighest,
                TEXT
            ),
            Check("inverseOnSurface on inverseSurface", s.inverseOnSurface, s.inverseSurface, TEXT),
            Check("inversePrimary on inverseSurface", s.inversePrimary, s.inverseSurface, TEXT),
            Check("outline on surface", s.outline, s.surface, NON_TEXT)
        )
    }

    private fun avatarChecks(mode: String, colors: AppColors): List<Check> =
        colors.avatars.mapIndexed { index, avatar ->
            Check("$mode avatar $index: initial on its fill", avatar.text, avatar.fill, TEXT)
        }

    private fun assertReadable(checks: List<Check>) {
        val failures = checks.mapNotNull { check ->
            val ratio = contrastRatio(check.foreground, check.background)
            if (ratio < check.minimum) {
                "${check.name}: ${"%.2f".format(ratio)}:1, needs ${check.minimum}:1"
            } else {
                null
            }
        }
        assertTrue("Too little contrast:\n" + failures.joinToString("\n"), failures.isEmpty())
    }

    private companion object {
        /** WCAG AA for normal text. */
        const val TEXT = 4.5

        /** WCAG AA for large text and for the parts of a chart, such as balance bars. */
        const val NON_TEXT = 3.0
    }
}
