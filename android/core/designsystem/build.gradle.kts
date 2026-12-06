plugins {
    alias(libs.plugins.hisab.android.library)
    alias(libs.plugins.hisab.android.compose)
}

android {
    namespace = "com.jeevandaka.hisab.core.designsystem"
}

dependencies {
    // The design system builds on Material 3, and every module that uses it sees Material too.
    api(libs.androidx.compose.material3)
}
