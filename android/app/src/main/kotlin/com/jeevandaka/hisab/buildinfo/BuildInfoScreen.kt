package com.jeevandaka.hisab.buildinfo

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.jeevandaka.hisab.R

/**
 * A plain screen that shows which build you opened and the server it talks to.
 * Step 9's design-system catalog replaces it and keeps this information.
 */
@Composable
fun BuildInfoScreen(buildInfo: BuildInfo, modifier: Modifier = Modifier) {
    Surface(modifier = modifier.fillMaxSize()) {
        Column(
            // The app draws behind the system bars (edge to edge), so keep the text clear of them.
            modifier = Modifier
                .safeDrawingPadding()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall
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
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Preview(showBackground = true)
@Composable
private fun BuildInfoScreenPreview() {
    MaterialTheme {
        BuildInfoScreen(
            buildInfo = BuildInfo(
                flavor = "dev",
                buildType = "debug",
                applicationId = "com.jeevandaka.hisab.dev",
                versionName = "0.1.0-dev",
                versionCode = 1,
                baseUrl = "http://10.0.2.2:8080/"
            )
        )
    }
}
