package com.patbaumgartner.android.diceroller.ui.screens

import com.patbaumgartner.android.diceroller.domain.model.DieConfig

/** Human-readable label for a die config: its type, or the custom range. */
internal fun dieLabel(config: DieConfig): String =
    if (config.isCustom) {
        // For custom ranges, format as "min–max"
        "${config.minValue}–${config.maxValue}"
    } else {
        config.type.label
    }