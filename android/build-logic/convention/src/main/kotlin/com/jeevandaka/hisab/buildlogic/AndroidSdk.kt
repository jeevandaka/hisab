package com.jeevandaka.hisab.buildlogic

/**
 * The three Android version numbers, in one place. See Topic 11 of docs/weeks/week-01.md.
 */
internal object AndroidSdk {
    /** The oldest Android version the app installs on: Android 8.0. */
    const val MIN = 26

    /** The Android version whose rules the app follows: Android 17. */
    const val TARGET = 37

    /** The Android libraries we compile against: 37.1, which the Compose libraries need. */
    const val COMPILE = 37
    const val COMPILE_MINOR = 1
}
