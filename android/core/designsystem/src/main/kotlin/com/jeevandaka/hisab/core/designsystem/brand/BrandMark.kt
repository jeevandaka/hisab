package com.jeevandaka.hisab.core.designsystem.brand

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.jeevandaka.hisab.core.designsystem.R
import com.jeevandaka.hisab.core.designsystem.icon.AppIcons
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/** How big a [BrandMark] is. */
enum class BrandMarkSize(
    internal val tile: Dp,
    internal val corner: Dp,
    internal val symbol: Dp,
    internal val gap: Dp
) {
    /** A 32 dp tile, as on the welcome screen. */
    Regular(tile = 32.dp, corner = 10.dp, symbol = 20.dp, gap = 10.dp),

    /** A 40 dp tile, for a header with more room, such as the catalog's. */
    Large(tile = 40.dp, corner = 12.dp, symbol = 24.dp, gap = 12.dp)
}

/**
 * The logo: a ₹ in an indigo tile, then the product name.
 *
 * The name comes from the `brand_name` text, which Gradle makes from `brand.name` in
 * gradle.properties. A rename changes it with no code change (see docs/brand.md). The ₹ is
 * the same Material Symbols sign as the launcher icon.
 */
@Composable
fun BrandMark(modifier: Modifier = Modifier, size: BrandMarkSize = BrandMarkSize.Regular) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(size.gap)
    ) {
        Box(
            modifier = Modifier
                .size(size.tile)
                .clip(RoundedCornerShape(size.corner))
                .background(AppTheme.colors.accent),
            contentAlignment = Alignment.Center
        ) {
            // Decoration: TalkBack reads only the name.
            Icon(
                imageVector = AppIcons.CurrencyRupee,
                contentDescription = null,
                modifier = Modifier.size(size.symbol),
                tint = AppTheme.colors.onAccent
            )
        }
        Text(
            text = stringResource(R.string.brand_name),
            style = nameStyle(size),
            color = AppTheme.colors.ink
        )
    }
}

/** The name in Bold, drawn a little tighter (-1% letter spacing), as the logo is drawn. */
@Composable
private fun nameStyle(size: BrandMarkSize): TextStyle {
    val base = when (size) {
        BrandMarkSize.Regular -> AppTheme.type.title.copy(fontSize = 20.sp, lineHeight = 26.sp)
        BrandMarkSize.Large -> AppTheme.type.title
    }
    return base.copy(letterSpacing = (-0.01).em)
}

@ThemePreviews
@Composable
private fun BrandMarkPreview() {
    AppTheme {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)
        ) {
            BrandMark()
            BrandMark(size = BrandMarkSize.Large)
        }
    }
}
