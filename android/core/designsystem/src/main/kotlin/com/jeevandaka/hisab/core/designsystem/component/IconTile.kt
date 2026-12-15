package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.core.designsystem.icon.AppIcons
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/** The colours of an [IconTile]. */
enum class IconTileTone {
    /** Indigo tint: things that stand out, such as a trip. */
    Accent,

    /** Grey tint: everyday things, such as an office lunch or an expense row. */
    Neutral
}

/**
 * An icon in a tinted, rounded square: the picture for a group or an expense.
 *
 * It's decoration, so TalkBack skips it: the group's or expense's name next to it says what
 * it is.
 *
 * @param size the square's width and height: 48 dp in the group list, 40 dp in expense rows.
 *   The icon is half as big.
 */
@Composable
fun IconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tone: IconTileTone = IconTileTone.Accent,
    size: Dp = 48.dp
) {
    val colors = AppTheme.colors
    val fill = when (tone) {
        IconTileTone.Accent -> colors.accentTint
        IconTileTone.Neutral -> colors.neutralTint
    }
    val tint = when (tone) {
        IconTileTone.Accent -> colors.onAccentTint
        IconTileTone.Neutral -> colors.onNeutralTint
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(AppTheme.shapes.tile)
            .background(fill),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(size / 2),
            tint = tint
        )
    }
}

@ThemePreviews
@Composable
private fun IconTilePreview() {
    AppTheme {
        Row(
            modifier = Modifier.padding(AppTheme.spacing.md),
            horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTile(icon = AppIcons.Flight)
            IconTile(icon = AppIcons.Restaurant, tone = IconTileTone.Neutral)
            IconTile(icon = AppIcons.Home, tone = IconTileTone.Neutral, size = 40.dp)
        }
    }
}
