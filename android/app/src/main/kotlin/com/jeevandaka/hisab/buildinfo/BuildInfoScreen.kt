package com.jeevandaka.hisab.buildinfo

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.jeevandaka.hisab.R
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/**
 * A plain screen that shows which build you opened and the server it talks to.
 * Step 9's design-system catalog replaces it and keeps this information.
 */
@Composable
fun BuildInfoScreen(buildInfo: BuildInfo, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize(), color = AppTheme.colors.ground) {
        Column(
            // The app draws behind the system bars (edge to edge), so keep the text clear of them.
            modifier = Modifier
                .safeDrawingPadding()
                .padding(AppTheme.spacing.xl),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = AppTheme.type.title,
                color = AppTheme.colors.ink
            )
            BuildInfoRow(
                label = stringResource(R.string.build_info_version),
                value = "${buildInfo.versionName} (${buildInfo.versionCode})"
            )
            BuildInfoRow(
                label = stringResource(R.string.build_info_variant),
                value = "${buildInfo.flavor} ${buildInfo.buildType}"
            )
            BuildInfoRow(
                label = stringResource(R.string.build_info_application_id),
                value = buildInfo.applicationId
            )
            BuildInfoRow(
                label = stringResource(R.string.build_info_server),
                value = buildInfo.baseUrl
            )
        }
    }
}

@Composable
private fun BuildInfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = AppTheme.type.label, color = AppTheme.colors.muted)
        Text(text = value, style = AppTheme.type.body, color = AppTheme.colors.ink)
    }
}

private val PreviewBuildInfo = BuildInfo(
    flavor = "dev",
    buildType = "debug",
    applicationId = "com.jeevandaka.hisab.dev",
    versionName = "0.1.0-dev",
    versionCode = 1,
    baseUrl = "http://10.0.2.2:8080/"
)

@Preview(name = "Light")
@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun BuildInfoScreenPreview() {
    AppTheme {
        BuildInfoScreen(buildInfo = PreviewBuildInfo)
    }
}
