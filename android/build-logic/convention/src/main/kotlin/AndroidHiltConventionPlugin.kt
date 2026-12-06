import com.jeevandaka.hisab.buildlogic.library
import com.jeevandaka.hisab.buildlogic.libs
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.dependencies

/**
 * `hisab.android.hilt`: dependency injection with Hilt. KSP runs Hilt's code generator.
 */
class AndroidHiltConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.google.devtools.ksp")

            pluginManager.withPlugin("com.android.base") {
                apply(plugin = "com.google.dagger.hilt.android")

                dependencies {
                    "implementation"(libs.library("hilt-android"))
                    "ksp"(libs.library("hilt-compiler"))
                    // Lets Hilt's generator read classes compiled by our (newer) Kotlin.
                    "ksp"(libs.library("kotlin-metadata-jvm"))
                }
            }
        }
    }
}
