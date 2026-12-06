package com.jeevandaka.hisab.buildinfo

/**
 * Which build of the app is running, and which server it talks to.
 *
 * Gradle writes these values into the app module's `BuildConfig`. Library modules can't
 * see that class, so Hilt hands out a [BuildInfo] instead. Week 4's network module will
 * get the server address this way.
 */
data class BuildInfo(
    /** The flavor: `dev`, `staging` or `prod`. */
    val flavor: String,
    /** The build type: `debug` or `release`. */
    val buildType: String,
    /** For example `com.jeevandaka.hisab.dev`. */
    val applicationId: String,
    /** For example `0.1.0-dev`. */
    val versionName: String,
    val versionCode: Int,
    /** The server this build talks to, ending in a slash. */
    val baseUrl: String
)
