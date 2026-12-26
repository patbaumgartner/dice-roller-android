package com.patbaumgartner.android.diceroller.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.patbaumgartner.android.diceroller.R
import com.patbaumgartner.android.diceroller.domain.model.DieConfig
import com.patbaumgartner.android.diceroller.domain.model.DieType

/**
 * Human-readable label for a die config: its type, or the custom range.
 * D4–D100 are universal notation and render as the enum name; "Custom" is
 * user-facing copy and lives in strings.xml, not in the domain model.
 */
@Composable
internal fun dieLabel(config: DieConfig): String =
    if (config.isCustom) {
        // For custom ranges, format as "min–max"
        "${config.minValue}–${config.maxValue}"
    } else {
        dieTypeLabel(config.type)
    }

@Composable
internal fun dieTypeLabel(type: DieType): String =
    if (type == DieType.CUSTOM) stringResource(R.string.die_type_custom) else type.name