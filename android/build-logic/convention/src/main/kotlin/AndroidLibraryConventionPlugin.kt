import com.android.build.api.dsl.LibraryExtension
import com.jeevandaka.hisab.buildlogic.AndroidSdk
import com.jeevandaka.hisab.buildlogic.configureAndroidCommon
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

/**
 * `hisab.android.library`: any Android library module, such as `:core:designsystem`.
 */
class AndroidLibraryConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.library")

            extensions.configure<LibraryExtension> {
                configureAndroidCommon()
                // A library has no target SDK of its own; these tell its tests and lint
                // which Android version's rules to check against.
                testOptions.targetSdk = AndroidSdk.TARGET
                lint.targetSdk = AndroidSdk.TARGET
                lint.abortOnError = true
            }
        }
    }
}
