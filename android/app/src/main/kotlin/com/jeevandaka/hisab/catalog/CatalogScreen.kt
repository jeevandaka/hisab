package com.jeevandaka.hisab.catalog

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import com.jeevandaka.hisab.R
import com.jeevandaka.hisab.buildinfo.BuildInfo
import com.jeevandaka.hisab.core.designsystem.component.SegmentedControl
import com.jeevandaka.hisab.core.designsystem.component.SurfaceCard
import com.jeevandaka.hisab.core.designsystem.preview.ThemePreviews
import com.jeevandaka.hisab.core.designsystem.theme.AppTheme

/**
 * The design-system catalog: every Week 1 token and component on one scrolling screen, a switch
 * for light and dark, and the build you're running at the bottom. Compare it with
 * docs/design/screens/09-design-system.png.
 *
 * It's a developer tool, so its own words are plain English in the code. Real screens put every
 * word in strings.xml so it can be translated. In Week 3 the real app takes over, and the
 * catalog moves behind a Dev-only entry.
 *
 * It keeps no state of its own. The theme choice comes in, and a change goes out through
 * [onThemeChoiceChange] (this is called state hoisting), so a preview or a test can show it in
 * any state.
 */
@Composable
fun CatalogScreen(
    buildInfo: BuildInfo,
    themeChoice: ThemeChoice,
    onThemeChoiceChange: (ThemeChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier.fillMaxSize(), color = AppTheme.colors.ground) {
        Column(
            modifier = Modifier
                // The app draws behind the system bars. The padding comes before the scroll, so
                // the content scrolls inside the safe area and never slides under the clock.
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                // 20 dp at the sides, as on every app screen in the designs.
                .padding(AppTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.md)
        ) {
            CatalogHeader(
                appName = stringResource(R.string.app_name),
                versionName = buildInfo.versionName,
                themeChoice = themeChoice,
                onThemeChoiceChange = onThemeChoiceChange
            )
            // The foundations: FoundationSections.kt.
            BrandSection()
            ColoursSection()
            MoneySection()
            TypeSection()
            SpaceAndShapeSection()
            // The components: ComponentSections.kt.
            ButtonsSection()
            ChipsSection()
            TabsSection()
            BalancesSection()
            StatusSection()
            PeopleSection()
            IconsSection()
            CardSection()
            MotionSection()
            BuildSection(buildInfo = buildInfo)
        }
    }
}

/** The title, which app and version this is, and the light and dark switch. */
@Composable
private fun CatalogHeader(
    appName: String,
    versionName: String,
    themeChoice: ThemeChoice,
    onThemeChoiceChange: (ThemeChoice) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.xs)) {
        Text(
            text = "Design system",
            modifier = Modifier.semantics { heading() },
            style = AppTheme.type.title,
            color = AppTheme.colors.ink
        )
        // The app's name says which flavor this is ("... Dev"), so you can tell the three
        // apps apart at a glance. The full build info is at the bottom.
        Text(
            text = "$appName · $versionName",
            style = AppTheme.type.body,
            color = AppTheme.colors.muted
        )
        SegmentedControl(
            options = ThemeLabels,
            selectedIndex = themeChoice.ordinal,
            onSelect = { index -> onThemeChoiceChange(ThemeChoice.entries[index]) },
            modifier = Modifier.padding(top = AppTheme.spacing.xs)
        )
    }
}

/** The words on the switch, in the enum's order. */
private val ThemeLabels: List<String> = ThemeChoice.entries.map { it.label() }

// A `when` instead of the enum's name, so renaming the code never changes the screen. When a
// choice is added, the code doesn't compile until it gets its words here.
private fun ThemeChoice.label(): String = when (this) {
    ThemeChoice.System -> "System"
    ThemeChoice.Light -> "Light"
    ThemeChoice.Dark -> "Dark"
}

/** Which build this is. The labels are the ones step 5's build info screen used. */
@Composable
private fun BuildSection(buildInfo: BuildInfo, modifier: Modifier = Modifier) {
    CatalogSection(title = "Build", modifier = modifier) {
        DetailRow(
            label = stringResource(R.string.build_info_version),
            value = "${buildInfo.versionName} (${buildInfo.versionCode})"
        )
        DetailRow(
            label = stringResource(R.string.build_info_variant),
            value = "${buildInfo.flavor} ${buildInfo.buildType}"
        )
        DetailRow(
            label = stringResource(R.string.build_info_application_id),
            value = buildInfo.applicationId
        )
        DetailRow(
            label = stringResource(R.string.build_info_server),
            value = buildInfo.baseUrl
        )
    }
}

/**
 * One section of the catalog: a card with a small grey title, such as "COLOURS", above its
 * samples, which are spaced 12 dp apart.
 */
@Composable
internal fun CatalogSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    SurfaceCard(modifier = modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(AppTheme.spacing.sm)) {
            SectionTitle(text = title)
            content()
        }
    }
}

/** A section's title in small grey capitals, like "COLOUR · LIGHT" on the design board. */
@Composable
internal fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        modifier = modifier.semantics {
            heading()
            // Some TalkBack voices spell a word in capitals letter by letter, so give it the
            // ordinary word to read.
            contentDescription = text
        },
        style = AppTheme.type.label.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.04.em),
        color = AppTheme.colors.muted
    )
}

/** A label above its value, read by TalkBack as one item, such as "Version, 0.1.0-dev (1)". */
@Composable
internal fun DetailRow(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.semantics(mergeDescendants = true) {}) {
        Text(text = label, style = AppTheme.type.label, color = AppTheme.colors.muted)
        Text(text = value, style = AppTheme.type.body, color = AppTheme.colors.ink)
    }
}

/** A short note under a sample, in the caption style. */
@Composable
internal fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        style = AppTheme.type.caption,
        color = AppTheme.colors.muted
    )
}

private val PreviewBuildInfo = BuildInfo(
    flavor = "dev",
    buildType = "debug",
    applicationId = "com.jeevandaka.hisab.dev",
    versionName = "0.1.0-dev",
    versionCode = 1,
    baseUrl = "http://10.0.2.2:8080/"
)

@ThemePreviews
@Composable
private fun CatalogScreenPreview() {
    AppTheme {
        CatalogScreen(
            buildInfo = PreviewBuildInfo,
            themeChoice = ThemeChoice.System,
            onThemeChoiceChange = {}
        )
    }
}
