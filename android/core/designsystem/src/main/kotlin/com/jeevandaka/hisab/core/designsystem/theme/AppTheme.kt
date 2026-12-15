package com.jeevandaka.hisab.core.designsystem.theme

import android.content.ContentResolver
import android.database.ContentObserver
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode

// CompositionLocals hand a value to every composable below the theme without passing it
// through each function. The "static" kind is the cheapest to read. When one changes (light to
// dark), everything below redraws, which is exactly what a theme change needs.
private val LocalAppColors = staticCompositionLocalOf { LightAppColors }
private val LocalMoneyColors = staticCompositionLocalOf { LightMoneyColors }
private val LocalAppTypography = staticCompositionLocalOf { DefaultAppTypography }
private val LocalSpacing = staticCompositionLocalOf { DefaultSpacing }
private val LocalAppShapes = staticCompositionLocalOf { DefaultAppShapes }
private val LocalAppMotion = staticCompositionLocalOf { AppMotion() }

/**
 * The app's theme. Wrap each screen's content in it once, at the top. Everything inside reads
 * the tokens through [AppTheme.colors], [AppTheme.money], [AppTheme.type] and the rest, and
 * Material's components get matching colours, type and shapes.
 *
 * @param darkTheme dark colours or light ones. It follows the phone's setting unless the
 *   caller decides, as the catalog's light and dark switch will.
 */
@Composable
fun AppTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (darkTheme) DarkAppColors else LightAppColors
    val money = if (darkTheme) DarkMoneyColors else LightMoneyColors
    val reduceMotion = rememberReduceMotion()
    val motion = remember(reduceMotion) { AppMotion(reduceMotion = reduceMotion) }
    val materialColors = remember(colors) { colors.toMaterialColorScheme() }

    CompositionLocalProvider(
        LocalAppColors provides colors,
        LocalMoneyColors provides money,
        LocalAppTypography provides DefaultAppTypography,
        LocalSpacing provides DefaultSpacing,
        LocalAppShapes provides DefaultAppShapes,
        LocalAppMotion provides motion
    ) {
        MaterialTheme(
            colorScheme = materialColors,
            typography = MaterialTypography,
            shapes = MaterialShapes,
            content = content
        )
    }
}

/** Reads the current theme's tokens, for example `AppTheme.colors.ink`. */
object AppTheme {
    val colors: AppColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAppColors.current

    val money: MoneyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMoneyColors.current

    val type: AppTypography
        @Composable
        @ReadOnlyComposable
        get() = LocalAppTypography.current

    val spacing: Spacing
        @Composable
        @ReadOnlyComposable
        get() = LocalSpacing.current

    val shapes: AppShapes
        @Composable
        @ReadOnlyComposable
        get() = LocalAppShapes.current

    val motion: AppMotion
        @Composable
        @ReadOnlyComposable
        get() = LocalAppMotion.current
}

private val MaterialTypography = DefaultAppTypography.toMaterial()
private val MaterialShapes = DefaultAppShapes.toMaterial()

/**
 * True while the phone's "Remove animations" setting is on (the animator duration scale is 0).
 * It updates while the app is open, because the setting can change at any time.
 */
@Composable
private fun rememberReduceMotion(): Boolean {
    // Android Studio's previews have no system settings to read.
    if (LocalInspectionMode.current) return false

    val resolver = LocalContext.current.contentResolver
    var reduceMotion by remember(resolver) { mutableStateOf(isAnimationOff(resolver)) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                reduceMotion = isAnimationOff(resolver)
            }
        }
        resolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE),
            false,
            observer
        )
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return reduceMotion
}

private fun isAnimationOff(resolver: ContentResolver): Boolean =
    Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
