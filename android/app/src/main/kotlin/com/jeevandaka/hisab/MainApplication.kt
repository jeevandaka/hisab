package com.jeevandaka.hisab

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * The app's Application class: Android creates it once, before any screen opens.
 * `@HiltAndroidApp` makes Hilt build its app-wide container here, so every screen
 * can ask Hilt for what it needs.
 */
@HiltAndroidApp
class MainApplication : Application()
