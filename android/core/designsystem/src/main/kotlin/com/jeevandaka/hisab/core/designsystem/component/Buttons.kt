package com.jeevandaka.hisab.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.core.designsystem.icon.AppIcons
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/** How tall a button is. Both sizes are easy to tap; the large one marks the main action. */
enum class ButtonSize(internal val height: Dp) {
    /** 48 dp: most buttons. */
    Regular(48.dp),

    /** 52 dp: the one big action at the bottom of a screen, such as "Settle up". */
    Large(52.dp)
}

/**
 * The main action on a screen, such as "Settle up": an indigo pill with white text. Use at
 * most one per screen, so the eye knows where to go.
 *
 * It uses the accent `#4F46E5` in light and dark mode, exactly as the designs draw it (not
 * Material's `primary`, which is the lighter text indigo in dark mode).
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    size: ButtonSize = ButtonSize.Regular
) {
    AppButton(
        text = text,
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = AppTheme.colors.accent,
            contentColor = AppTheme.colors.onAccent,
            disabledContainerColor = AppTheme.colors.neutralTint,
            disabledContentColor = AppTheme.colors.muted
        ),
        border = null,
        horizontalPadding = AppTheme.spacing.lg,
        enabled = enabled,
        leadingIcon = leadingIcon,
        size = size,
        modifier = modifier
    )
}

/**
 * A second, quieter choice next to the main one, such as "Paid in cash": a light pill with a
 * thin outline.
 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    size: ButtonSize = ButtonSize.Regular
) {
    AppButton(
        text = text,
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = AppTheme.colors.surface,
            contentColor = AppTheme.colors.ink,
            disabledContainerColor = AppTheme.colors.surface,
            disabledContentColor = AppTheme.colors.muted
        ),
        border = BorderStroke(width = 1.dp, color = AppTheme.colors.outline),
        horizontalPadding = AppTheme.spacing.lg,
        enabled = enabled,
        leadingIcon = leadingIcon,
        size = size,
        modifier = modifier
    )
}

/**
 * A small action inside content, such as "Remind" or "+ New group": accent-coloured text with
 * no box. It draws no box, but its touch area is still 48 dp tall.
 */
@Composable
fun TertiaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    size: ButtonSize = ButtonSize.Regular
) {
    AppButton(
        text = text,
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Transparent,
            contentColor = AppTheme.colors.accentText,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = AppTheme.colors.muted
        ),
        border = null,
        horizontalPadding = AppTheme.spacing.xs,
        enabled = enabled,
        leadingIcon = leadingIcon,
        size = size,
        modifier = modifier
    )
}

// The pressed button shrinks to 98% of its size, as the motion table in tokens.md says.
private const val PRESSED_SCALE = 0.98f

/**
 * What the three buttons share. Each one is Material's own [Button] (so it gets the ripple,
 * the disabled state, TalkBack's "button" and the 48 dp touch area for free) in our colours,
 * shape and type, plus the small shrink when pressed.
 */
@Composable
private fun AppButton(
    text: String,
    onClick: () -> Unit,
    colors: ButtonColors,
    border: BorderStroke?,
    horizontalPadding: Dp,
    enabled: Boolean,
    leadingIcon: ImageVector?,
    size: ButtonSize,
    modifier: Modifier = Modifier
) {
    // The button reports its presses here, and we watch them to shrink it while pressed.
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) PRESSED_SCALE else 1f,
        animationSpec = tween(
            durationMillis = AppTheme.motion.press,
            easing = AppTheme.motion.easing
        ),
        label = "button press"
    )
    Button(
        onClick = onClick,
        modifier = modifier
            // Reading the scale inside graphicsLayer only redraws the button. Nothing is
            // measured or composed again while it animates.
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // A minimum, not a fixed height: with the phone's largest font size, the text
            // grows and the button grows with it instead of cutting the text off.
            .heightIn(min = size.height),
        enabled = enabled,
        shape = AppTheme.shapes.pill,
        colors = colors,
        elevation = null,
        border = border,
        contentPadding = PaddingValues(
            horizontal = horizontalPadding,
            vertical = AppTheme.spacing.xs
        ),
        interactionSource = interactionSource
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(AppTheme.spacing.xs))
        }
        Text(text = text, style = buttonTextStyle(), textAlign = TextAlign.Center)
    }
}

/** Button text: the Body size (15 sp) in SemiBold, as the designs draw it. */
@Composable
private fun buttonTextStyle(): TextStyle = AppTheme.type.body.copy(fontWeight = FontWeight.SemiBold)

@ThemePreviews
@Composable
private fun ButtonsPreview() {
    AppTheme {
        Column(
            modifier = Modifier.padding(AppTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PrimaryButton(text = "Settle up", onClick = {})
                SecondaryButton(text = "Paid in cash", onClick = {})
                TertiaryButton(text = "Remind", onClick = {})
            }
            Row(horizontalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)) {
                PrimaryButton(text = "Settle up", onClick = {}, enabled = false)
                SecondaryButton(text = "Paid in cash", onClick = {}, enabled = false)
            }
            TertiaryButton(text = "New group", onClick = {}, leadingIcon = AppIcons.Add)
            PrimaryButton(
                text = "Add expense",
                onClick = {},
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = AppIcons.Add,
                size = ButtonSize.Large
            )
        }
    }
}
