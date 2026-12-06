package com.jeevandaka.hisab.core.designsystem.brand

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.jeevandaka.hisab.core.designsystem.R

/**
 * A text resource with the product name filled in.
 *
 * A sentence that mentions the product never types the name. It leaves a blank, `%1$s`, such
 * as `<string name="settle_no_holding">%1$s never holds your money.</string>`, and this fills
 * the blank with `brand_name`. The name is typed only in gradle.properties (the brand guard
 * fails a pull request that types it anywhere else), so a rename changes every such sentence
 * with no code change. See docs/brand.md.
 */
@Composable
@ReadOnlyComposable
fun brandString(@StringRes id: Int): String =
    stringResource(id, stringResource(R.string.brand_name))
