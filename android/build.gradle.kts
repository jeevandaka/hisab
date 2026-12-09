// Every plugin the modules use is listed here once, with its version, and applied in the
// modules themselves. This keeps one build classpath for the whole project.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    // AGP has Kotlin built in. Declaring the Compose compiler plugin here also sets the
    // Kotlin version that built-in Kotlin uses (the "kotlin" version in the catalog).
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.hilt) apply false
}
