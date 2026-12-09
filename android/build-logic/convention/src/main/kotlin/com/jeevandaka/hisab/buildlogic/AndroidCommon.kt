package com.jeevandaka.hisab.buildlogic

import com.android.build.api.dsl.CommonExtension
import org.gradle.api.JavaVersion

/**
 * Settings that every Android module shares, app and libraries alike.
 */
internal fun CommonExtension.configureAndroidCommon() {
    compileSdk {
        version = release(AndroidSdk.COMPILE) {
            minorApiLevel = AndroidSdk.COMPILE_MINOR
        }
    }
    defaultConfig.minSdk = AndroidSdk.MIN

    // Java 17 bytecode. Built-in Kotlin uses the same target by default.
    compileOptions.sourceCompatibility = JavaVersion.VERSION_17
    compileOptions.targetCompatibility = JavaVersion.VERSION_17
}
