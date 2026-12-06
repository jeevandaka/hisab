import java.util.Properties

plugins {
    alias(libs.plugins.hisab.android.application)
    alias(libs.plugins.hisab.android.compose)
    alias(libs.plugins.hisab.android.hilt)
}

// The product name, typed once in gradle.properties (see docs/brand.md).
val brandName: String = providers.gradleProperty("brand.name").get()

// The Dev app talks to the server on your laptop. 10.0.2.2 is your laptop as the emulator
// sees it. For a real phone, put your laptop's address in your own local.properties, e.g.
//   dev.baseUrl=http://192.168.1.20:8080/
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use(::load)
}
val devBaseUrl: String = localProperties.getProperty("dev.baseUrl") ?: "http://10.0.2.2:8080/"

android {
    namespace = "com.jeevandaka.hisab"

    defaultConfig {
        applicationId = "com.jeevandaka.hisab"
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        buildConfig = true // BuildConfig.BASE_URL and friends
        resValues = true // the app_name text, made from brand.name
    }

    // Robolectric tests need the app's resources: strings, icons and the Inter font.
    testOptions.unitTests.isIncludeAndroidResources = true

    // Three environments. Different app IDs make them three separate apps on one phone.
    flavorDimensions += "environment"
    productFlavors {
        create("dev") {
            dimension = "environment"
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            resValue("string", "app_name", "$brandName Dev")
            buildConfigField("String", "BASE_URL", "\"$devBaseUrl\"")
        }
        create("staging") {
            dimension = "environment"
            applicationIdSuffix = ".staging"
            versionNameSuffix = "-staging"
            resValue("string", "app_name", "$brandName Staging")
            // Placeholder until the real domain is picked with the final name.
            buildConfigField("String", "BASE_URL", "\"https://staging-api.example.com/\"")
        }
        create("prod") {
            dimension = "environment"
            resValue("string", "app_name", brandName)
            // Placeholder until the real domain is picked with the final name.
            buildConfigField("String", "BASE_URL", "\"https://api.example.com/\"")
        }
    }

    buildTypes {
        release {
            // R8: remove unused code and resources, optimise, shorten names.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            // Until Week 13 brings the real release key, release builds are signed with the
            // debug key so you can install them. Play rejects debug-signed uploads.
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

androidComponents {
    // No build that can be debugged should ever talk to production, so prodDebug doesn't exist.
    beforeVariants(
        selector().withBuildType("debug").withFlavor("environment" to "prod")
    ) { variant ->
        variant.enable = false
    }
}

dependencies {
    implementation(projects.core.designsystem)

    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.compose.ui.test.junit4)
    // Declares the empty activity that Compose tests open their content in. Debug builds only.
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
