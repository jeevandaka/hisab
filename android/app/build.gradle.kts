plugins {
    alias(libs.plugins.hisab.android.application)
    alias(libs.plugins.hisab.android.compose)
}

android {
    namespace = "com.jeevandaka.hisab"

    defaultConfig {
        applicationId = "com.jeevandaka.hisab"
        versionCode = 1
        versionName = "0.1.0"
    }
}

dependencies {
    implementation(projects.core.designsystem)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
}
