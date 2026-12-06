import com.android.build.api.dsl.ApplicationExtension
import com.jeevandaka.hisab.buildlogic.AndroidSdk
import com.jeevandaka.hisab.buildlogic.configureAndroidCommon
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.apply
import org.gradle.kotlin.dsl.configure

/**
 * `hisab.android.application`: the app module. Shared settings plus the target SDK.
 */
class AndroidApplicationConventionPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        with(target) {
            apply(plugin = "com.android.application")

            extensions.configure<ApplicationExtension> {
                configureAndroidCommon()
                defaultConfig.targetSdk = AndroidSdk.TARGET
            }
        }
    }
}
