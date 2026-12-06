plugins {
    alias(libs.plugins.hisab.android.library)
    alias(libs.plugins.hisab.android.compose)
}

android {
    namespace = "com.jeevandaka.hisab.core.designsystem"

    buildFeatures {
        resValues = true // the brand_name text, made from brand.name
    }

    defaultConfig {
        // The product name for text inside the app, such as BrandMark. Typed once in
        // gradle.properties (see docs/brand.md).
        resValue("string", "brand_name", providers.gradleProperty("brand.name").get())
    }
}

dependencies {
    // The design system builds on Material 3, and every module that uses it sees Material too.
    api(libs.androidx.compose.material3)

    testImplementation(libs.junit)
}
