package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.jeevandaka.hisab.core.designsystem.R

/**
 * Inter, bundled with the app as one variable font file. A variable font holds every weight
 * in one file, and each [Font] below asks it for one weight through its `wght` axis.
 */
internal val InterFontFamily: FontFamily = FontFamily(
    inter(FontWeight.Normal),
    inter(FontWeight.Medium),
    inter(FontWeight.SemiBold),
    inter(FontWeight.Bold)
)

// Pass variationSettings on purpose: the Font(...) overload without it leaves a variable font
// at its default weight (400), whatever weight is asked for.
private fun inter(weight: FontWeight): Font = Font(
    resId = R.font.inter_variable,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

/**
 * Tabular figures: every digit is the same width, so amounts in a column line up.
 * It's an OpenType feature of the font, switched on per text style.
 */
private const val TABULAR_FIGURES = "tnum"

/** The app's text styles: six named styles, plus three for amounts. Sizes are in sp. */
@Immutable
data class AppTypography(
    /** 40/48 Bold, tabular figures: the big balance, such as "₹13,200". */
    val display: TextStyle,
    /** 24/30 Bold: screen and group titles, such as "Goa Trip". */
    val title: TextStyle,
    /** 17/24 SemiBold: section headings, such as "Who owes whom". */
    val heading: TextStyle,
    /** 15/22 Regular: most text, such as "Dinner at the shack". */
    val body: TextStyle,
    /** 13/18 Medium: labels and buttons, such as "Paid by you". */
    val label: TextStyle,
    /** 12/16 Medium: the smallest text, such as "you owe" under an amount. */
    val caption: TextStyle,
    /** The overall balance. The same as [display]. */
    val amountLarge: TextStyle,
    /** An amount in a list row or a balance label: 15/22 Bold, tabular figures. */
    val amount: TextStyle,
    /** A smaller, quieter amount, such as "paid ₹1,200": 13/18 Medium, tabular figures. */
    val amountSmall: TextStyle
) {
    /** Fills Material's 15 text slots from our styles, so Material's components use Inter too. */
    internal fun toMaterial(): Typography = Typography(
        displayLarge = display,
        displayMedium = display,
        displaySmall = display,
        headlineLarge = title,
        headlineMedium = title,
        headlineSmall = title,
        titleLarge = title,
        titleMedium = heading,
        titleSmall = heading,
        bodyLarge = body,
        bodyMedium = body,
        bodySmall = caption,
        labelLarge = label,
        labelMedium = label,
        labelSmall = caption
    )
}

internal val DefaultAppTypography: AppTypography = run {
    val display = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 48.sp,
        fontFeatureSettings = TABULAR_FIGURES
    )
    AppTypography(
        display = display,
        title = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 24.sp,
            lineHeight = 30.sp
        ),
        heading = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 17.sp,
            lineHeight = 24.sp
        ),
        body = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        label = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        caption = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp
        ),
        amountLarge = display,
        amount = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontFeatureSettings = TABULAR_FIGURES
        ),
        amountSmall = TextStyle(
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontFeatureSettings = TABULAR_FIGURES
        )
    )
}
