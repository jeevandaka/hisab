package com.jeevandaka.hisab.core.designsystem.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.runtime.Immutable

/**
 * How things move: set durations (in milliseconds), one easing curve and one soft spring.
 *
 * Motion explains a change and never decorates. Compose's own animations already follow the
 * phone's "Remove animations" setting. An effect that would look broken if frozen half-way,
 * such as a balance counting up, must check [reduceMotion] and show its end state instead.
 */
@Immutable
data class AppMotion(
    /** 100 ms: a button pressing down. */
    val press: Int = 100,
    /** 150 ms: small fades, such as the "Waiting to sync" badge leaving. */
    val fade: Int = 150,
    /** 200 ms: content appearing, such as result cards. */
    val appear: Int = 200,
    /** 250 ms: a new row sliding into a list. */
    val slide: Int = 250,
    /** 300 ms: a card expanding into a screen header. */
    val expand: Int = 300,
    /** 400 ms: a balance counting to its new value. */
    val countUp: Int = 400,
    /** 600 ms: the one-time "everyone is settled" celebration. */
    val celebrate: Int = 600,
    /** Material's standard curve: it starts quickly and settles gently. */
    val easing: Easing = CubicBezierEasing(0.2f, 0f, 0f, 1f),
    /** How bouncy the spring is: 1 is no bounce, lower is bouncier. */
    val springDampingRatio: Float = 0.8f,
    /** How fast the spring moves. */
    val springStiffness: Float = Spring.StiffnessMediumLow,
    /** True when the phone's "Remove animations" setting is on. */
    val reduceMotion: Boolean = false
) {
    /** The soft spring, for example for shares re-flowing when the split type changes. */
    fun <T> springSpec(): SpringSpec<T> = spring(
        dampingRatio = springDampingRatio,
        stiffness = springStiffness
    )
}
