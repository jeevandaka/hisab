package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp

/** The corner shapes. Read them as `AppTheme.shapes.card`. */
@Immutable
data class AppShapes(
    /** 12 dp corners: inputs and icon tiles. */
    val tile: CornerBasedShape = RoundedCornerShape(12.dp),
    /** 20 dp corners: cards. */
    val card: CornerBasedShape = RoundedCornerShape(20.dp),
    /** Fully round ends: buttons, chips and segmented controls. */
    val pill: CornerBasedShape = CircleShape
) {
    /** Fills Material's five shape sizes, so Material's components get our corners too. */
    internal fun toMaterial(): Shapes = Shapes(
        extraSmall = tile,
        small = tile,
        medium = card,
        large = card,
        // Dialogs and bottom sheets keep Material's softer 28 dp corners.
        extraLarge = RoundedCornerShape(28.dp)
    )
}

internal val DefaultAppShapes = AppShapes()
