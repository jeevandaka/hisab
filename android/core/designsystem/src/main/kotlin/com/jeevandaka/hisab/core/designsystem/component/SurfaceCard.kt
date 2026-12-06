package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/**
 * A flat card with 20 dp corners, in the surface colour: white in light mode, dark blue-grey in
 * dark mode. It holds a group, an expense or a section of a screen.
 *
 * @param onClick makes the whole card one tap target, such as a group in the list. TalkBack
 *   then reads everything inside as one item. Leave it null for a card that only shows things.
 * @param contentPadding the space between the card's edge and its content: 16 dp unless you
 *   need content that touches the edges, such as a list with dividers.
 */
@Composable
fun SurfaceCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(AppTheme.spacing.md),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = AppTheme.shapes.card,
        color = AppTheme.colors.surface,
        contentColor = AppTheme.colors.ink
    ) {
        // The click sits inside the Surface, which clips to the card's corners, so the ripple
        // stays inside the rounded shape. The content is written once, for both cases.
        Column(
            modifier = Modifier
                .then(
                    if (onClick != null) {
                        // A tappable card is never smaller than 48 dp, even with tiny content.
                        Modifier.minimumInteractiveComponentSize().clickable(onClick = onClick)
                    } else {
                        Modifier
                    }
                )
                .padding(contentPadding),
            content = content
        )
    }
}

@ThemePreviews
@Composable
private fun SurfaceCardPreview() {
    AppTheme {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
        ) {
            SurfaceCard(modifier = Modifier.fillMaxWidth(), onClick = {}) {
                Text(text = "Goa Trip", style = AppTheme.type.heading)
                Text(
                    text = "4 members · 14–15 Nov",
                    style = AppTheme.type.label,
                    color = AppTheme.colors.muted
                )
            }
            SurfaceCard(modifier = Modifier.fillMaxWidth()) {
                Text(text = "A card that only shows things", style = AppTheme.type.body)
            }
        }
    }
}
