package com.jeevandaka.hisab

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.jeevandaka.hisab.buildinfo.BuildInfo
import com.jeevandaka.hisab.buildinfo.BuildInfoScreen
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * The app's only screen for now. `@AndroidEntryPoint` lets Hilt hand it objects:
 * here, the [BuildInfo] for the build you opened. Step 9 swaps the screen for the catalog.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Filled in by Hilt inside super.onCreate(), so it's ready before setContent runs.
    @Inject
    lateinit var buildInfo: BuildInfo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Draw behind the status and navigation bars. The screen keeps its text clear of them.
        enableEdgeToEdge()
        setContent {
            // Our theme: light or dark following the phone, with our colours, Inter and shapes.
            AppTheme {
                BuildInfoScreen(buildInfo = buildInfo)
            }
        }
    }
}
