package com.jeevandaka.hisab.core.designsystem.component

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.core.designsystem.R
import com.jeevandaka.hisab.core.designsystem.icon.AppIcons
import com.jeevandaka.hisab.core.designsystem.money.BalanceStatus
import com.jeevandaka.hisab.core.designsystem.money.InrFormatter
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/** How [BalanceLabel] lays out its words and its amount. */
enum class BalanceLayout {
    /** One line, "you owe ₹400", for list rows. */
    Inline,

    /**
     * Two lines, "you owe" above "₹400", lined up on the right: for the end of a card's row,
     * as in the group list. The words are quiet grey and the amount carries the colour.
     */
    Stacked
}

/**
 * A balance in words and colour: "you owe ₹400", "you're owed ₹2,350" or "✓ settled up".
 *
 * It takes paise and picks both the words and the colour itself, so a caller can't show a debt
 * in green, or a colour without words. A negative balance means you owe, a positive one means
 * you're owed. TalkBack reads it as one phrase, such as "you owe 400 rupees".
 */
@Composable
fun BalanceLabel(
    paise: Long,
    modifier: Modifier = Modifier,
    layout: BalanceLayout = BalanceLayout.Inline
) {
    when (BalanceStatus.of(paise)) {
        BalanceStatus.YouOwe -> MoneyLabel(
            paise = paise,
            words = R.string.balance_you_owe,
            phrase = R.string.balance_you_owe_amount,
            color = AppTheme.money.owe.text,
            layout = layout,
            modifier = modifier
        )

        BalanceStatus.YouAreOwed -> MoneyLabel(
            paise = paise,
            words = R.string.balance_you_are_owed,
            phrase = R.string.balance_you_are_owed_amount,
            color = AppTheme.money.owed.text,
            layout = layout,
            modifier = modifier
        )

        BalanceStatus.Settled -> SettledLabel(modifier = modifier)
    }
}

@Composable
private fun MoneyLabel(
    paise: Long,
    @StringRes words: Int,
    @StringRes phrase: Int,
    color: Color,
    layout: BalanceLayout,
    modifier: Modifier = Modifier
) {
    // The words already say which way the money goes, so the amount has no minus sign.
    val amount = InrFormatter.format(paise, withSign = false)
    val spoken = stringResource(phrase, InrFormatter.spoken(paise, withSign = false))
    when (layout) {
        BalanceLayout.Inline -> Text(
            text = stringResource(phrase, amount),
            modifier = modifier.semantics { contentDescription = spoken },
            style = AppTheme.type.amount,
            color = color
        )

        BalanceLayout.Stacked -> Column(
            // One phrase for TalkBack instead of two separate pieces.
            modifier = modifier.clearAndSetSemantics { contentDescription = spoken },
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = stringResource(words),
                style = AppTheme.type.caption,
                color = AppTheme.colors.muted
            )
            Text(text = amount, style = AppTheme.type.amount, color = color)
        }
    }
}

@Composable
private fun SettledLabel(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xxs)
    ) {
        Icon(
            imageVector = AppIcons.Check,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = AppTheme.colors.muted
        )
        Text(
            text = stringResource(R.string.balance_settled_up),
            style = AppTheme.type.label,
            color = AppTheme.colors.muted
        )
    }
}

@ThemePreviews
@Composable
private fun BalanceLabelPreview() {
    AppTheme {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
        ) {
            BalanceLabel(paise = -40_000)
            BalanceLabel(paise = 235_000)
            BalanceLabel(paise = 0)
            BalanceLabel(paise = -90_000, layout = BalanceLayout.Stacked)
        }
    }
}
