import com.android.build.api.dsl.CommonExtension
import com.jeevandaka.hisab.buildlogic.library
import com.jeevandaka.hisab.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies
import org.gradle.kotlin.dsl.getByType

/**
 * `hisab.android.compose`: turns on Jetpack Compose in an app or library module.
 * Apply it after `hisab.android.application` or `hisab.android.library`.
 */
class AndroidComposeConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "org.jetbrains.kotlin.plugin.compose")

            pluginManager.withPlugin("com.android.base") {
                extensions.getByType<CommonExtension>().buildFeatures.compose = true

                dependencies {
                    // The BOM picks matching versions for every Compose library.
                    val bom = libs.library("androidx-compose-bom")
                    "implementation"(platform(bom))
                    "testImplementation"(platform(bom))
                    "implementation"(libs.library("androidx-compose-ui-tooling-preview"))
                    "debugImplementation"(libs.library("androidx-compose-ui-tooling"))
                    // Lint rules that catch common Compose mistakes.
                    "lintChecks"(libs.library("compose-lint-checks"))
                }
            }
        }
    }
}
