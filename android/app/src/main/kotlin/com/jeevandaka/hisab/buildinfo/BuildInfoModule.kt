package com.jeevandaka.hisab.buildinfo

import com.jeevandaka.hisab.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Tells Hilt how to make a [BuildInfo]: copy the values Gradle wrote into `BuildConfig`.
 * Installed in [SingletonComponent], so the whole app shares one copy.
 */
@Module
@InstallIn(SingletonComponent::class)
object BuildInfoModule {
    @Provides
    @Singleton
    fun provideBuildInfo(): BuildInfo = BuildInfo(
        flavor = BuildConfig.FLAVOR,
        buildType = BuildConfig.BUILD_TYPE,
        applicationId = BuildConfig.APPLICATION_ID,
        versionName = BuildConfig.VERSION_NAME,
        versionCode = BuildConfig.VERSION_CODE,
        baseUrl = BuildConfig.BASE_URL
    )
}
