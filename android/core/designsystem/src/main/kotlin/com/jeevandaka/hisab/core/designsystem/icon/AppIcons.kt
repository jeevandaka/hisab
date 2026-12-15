package com.jeevandaka.hisab.core.designsystem.icon

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.jeevandaka.hisab.core.designsystem.R

/**
 * Every icon the app uses, in one place: Material Symbols Rounded, weight 400, 24 dp.
 *
 * Each icon is a small XML file in res/drawable, downloaded only when we need it (see
 * third_party/README.md). Show one with Material's `Icon`, which colours it to match the text:
 * `Icon(AppIcons.Add, contentDescription = null)`. If a rebrand picks another icon style, only
 * the XML files and this object change.
 */
object AppIcons {
    val Add: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.ic_add)

    val Check: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.ic_check)

    val CurrencyRupee: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.ic_currency_rupee)

    val DarkMode: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.ic_dark_mode)

    val Flight: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.ic_flight)

    val Home: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.ic_home)

    val LightMode: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.ic_light_mode)

    val Restaurant: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.ic_restaurant)

    val Schedule: ImageVector
        @Composable
        get() = ImageVector.vectorResource(R.drawable.ic_schedule)
}
