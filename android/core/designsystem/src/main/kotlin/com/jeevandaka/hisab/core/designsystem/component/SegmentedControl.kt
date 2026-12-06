package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/**
 * Two to four options in a pill-shaped track, with a thumb under the selected one that slides
 * when the choice changes. For example Equal / Exact / Percent, or Expenses / Balances.
 *
 * Every option gets the same width. TalkBack reads an option as, for example, "Equal,
 * selected, 1 of 3".
 *
 * @param options the words on the options, in order.
 * @param selectedIndex which option is selected, counted from 0.
 * @param onSelect called with the index of the option the user tapped.
 */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (index: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    require(options.size >= 2) { "A segmented control needs at least two options." }
    require(selectedIndex in options.indices) { "selectedIndex $selectedIndex is not an option." }

    val colors = AppTheme.colors
    // Where the thumb is, counted in options: 0 is under the first one, 1 under the second.
    // It springs to the new option instead of jumping. With "Remove animations" on, Compose
    // makes it jump.
    val thumbPosition by animateFloatAsState(
        targetValue = selectedIndex.toFloat(),
        animationSpec = AppTheme.motion.springSpec(),
        label = "segmented control thumb"
    )
    Row(
        modifier = modifier
            .clip(AppTheme.shapes.pill)
            .background(colors.track)
            .padding(TrackPadding)
            // As tall as the tallest label, so every option and the thumb are the same height.
            .height(IntrinsicSize.Min)
            .drawBehind {
                // Drawn behind the labels, inside the track's padding. Reading thumbPosition
                // here means the animation only redraws; nothing is measured again.
                val gap = SegmentGap.toPx()
                val width = (size.width - gap * (options.size - 1)) / options.size
                val fromStart = thumbPosition * (width + gap)
                val left = if (layoutDirection == LayoutDirection.Rtl) {
                    size.width - fromStart - width
                } else {
                    fromStart
                }
                drawRoundRect(
                    color = colors.thumb,
                    topLeft = Offset(left, 0f),
                    size = Size(width, size.height),
                    cornerRadius = CornerRadius(size.height / 2)
                )
            }
            .selectableGroup()
            .semantics {
                collectionInfo = CollectionInfo(rowCount = 1, columnCount = options.size)
            },
        horizontalArrangement = Arrangement.spacedBy(SegmentGap)
    ) {
        options.forEachIndexed { index, option ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    // 40 dp drawn, in a 48 dp track: taps on the track's edge reach the
                    // nearest option, so the whole track height counts as touch area.
                    .heightIn(min = SegmentHeight)
                    .clip(AppTheme.shapes.pill)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(index) })
                    .semantics {
                        collectionItemInfo = CollectionItemInfo(
                            rowIndex = 0,
                            rowSpan = 1,
                            columnIndex = index,
                            columnSpan = 1
                        )
                    }
                    .padding(horizontal = AppTheme.spacing.xs),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = option,
                    style = AppTheme.type.body.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (selected) colors.ink else colors.muted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// Sizes from the design board: a 4 dp track padding around 40 dp options makes 48 dp.
private val TrackPadding = 4.dp
private val SegmentHeight = 40.dp
private val SegmentGap = 4.dp

@ThemePreviews
@Composable
private fun SegmentedControlPreview() {
    AppTheme {
        var selected by remember { mutableIntStateOf(0) }
        Box(modifier = Modifier.padding(AppTheme.spacing.md)) {
            SegmentedControl(
                options = listOf("Equal", "Exact", "Percent"),
                selectedIndex = selected,
                onSelect = { selected = it },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
