package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.core.designsystem.R
import com.jeevandaka.hisab.core.designsystem.icon.AppIcons
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme
import com.jeevandaka.hisab.core.designsystem.theme.StatusColors

/** The kinds of [StatusBadge]. More arrive when the app needs them, such as "Couldn't sync". */
enum class StatusTone {
    /** Saved on the phone, not yet on the server: amber, with a clock. */
    Pending
}

/**
 * A small pill that tells the state of something, such as "◷ Waiting to sync". It isn't
 * clickable. The icon is decoration; the words carry the meaning.
 */
@Composable
fun StatusBadge(
    text: String,
    modifier: Modifier = Modifier,
    tone: StatusTone = StatusTone.Pending
) {
    val colors = tone.colors()
    Row(
        modifier = modifier
            .clip(AppTheme.shapes.pill)
            .background(colors.fill)
            .padding(horizontal = AppTheme.spacing.xs, vertical = AppTheme.spacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.xxs)
    ) {
        Icon(
            imageVector = tone.icon(),
            contentDescription = null,
            modifier = Modifier.size(12.dp),
            tint = colors.text
        )
        Text(text = text, style = AppTheme.type.caption, color = colors.text)
    }
}

@Composable
private fun StatusTone.colors(): StatusColors = when (this) {
    StatusTone.Pending -> AppTheme.money.pending
}

@Composable
private fun StatusTone.icon(): ImageVector = when (this) {
    StatusTone.Pending -> AppIcons.Schedule
}

@ThemePreviews
@Composable
private fun StatusBadgePreview() {
    AppTheme {
        Box(modifier = Modifier.padding(AppTheme.spacing.md)) {
            StatusBadge(text = stringResource(R.string.status_waiting_to_sync))
        }
    }
}
