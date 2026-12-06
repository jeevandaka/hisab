package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import com.jeevandaka.hisab.core.designsystem.money.InrFormatter
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/**
 * An amount of money: "₹1,00,000", with Indian digit grouping and tabular figures, so amounts
 * in a column line up. TalkBack says "100000 rupees" instead of reading out the symbols.
 *
 * @param paise the amount in paise. Negative amounts get a minus sign.
 * @param style one of the amount styles, such as `AppTheme.type.amountLarge`.
 * @param color usually ink. For "you owe" and "you're owed", use [BalanceLabel] instead,
 *   which picks the words and the colour together.
 */
@Composable
fun AmountText(
    paise: Long,
    modifier: Modifier = Modifier,
    style: TextStyle = AppTheme.type.amount,
    color: Color = AppTheme.colors.ink
) {
    val spoken = InrFormatter.spoken(paise)
    Text(
        text = InrFormatter.format(paise),
        modifier = modifier.semantics { contentDescription = spoken },
        style = style,
        color = color
    )
}

@ThemePreviews
@Composable
private fun AmountTextPreview() {
    AppTheme {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)
        ) {
            AmountText(paise = 1_320_000, style = AppTheme.type.amountLarge)
            AmountText(paise = 10_000_000)
            AmountText(paise = 33_334)
            AmountText(paise = -90_000, style = AppTheme.type.amountSmall)
        }
    }
}
