package com.patbaumgartner.android.diceroller.ui.screens

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.patbaumgartner.android.diceroller.R
import com.patbaumgartner.android.diceroller.ui.MainActivity
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Accessibility regression test: the settings toggle rows and the dice-count
 * slider must be exposed to TalkBack with labels and states, not as unnamed
 * controls next to labels.
 */
@RunWith(AndroidJUnit4::class)
class SettingsAccessibilityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun soundEffectsToggleIsALabelledToggleable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Open menu and navigate to Settings
        composeRule.onNodeWithContentDescription(context.getString(R.string.cd_menu)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.screen_settings)).performClick()
        val soundRow = composeRule.onNodeWithText(context.getString(R.string.settings_sound))

        soundRow.assertIsDisplayed()
        val config = soundRow.fetchSemanticsNode().config
        assertTrue("Sound effects row must be clickable for TalkBack", config.contains(SemanticsActions.OnClick))
        assertTrue(
            "Sound effects row must expose a toggle state to TalkBack",
            config.contains(SemanticsProperties.ToggleableState),
        )
    }

    @Test
    fun hapticFeedbackToggleIsALabelledToggleable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Open menu and navigate to Settings
        composeRule.onNodeWithContentDescription(context.getString(R.string.cd_menu)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.screen_settings)).performClick()
        val hapticRow = composeRule.onNodeWithText(context.getString(R.string.settings_haptics))

        hapticRow.assertIsDisplayed()
        val config = hapticRow.fetchSemanticsNode().config
        assertTrue("Haptic feedback row must be clickable for TalkBack", config.contains(SemanticsActions.OnClick))
        assertTrue(
            "Haptic feedback row must expose a toggle state to TalkBack",
            config.contains(SemanticsProperties.ToggleableState),
        )
    }

    @Test
    fun shakeToRollToggleIsALabelledToggleable() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Open menu and navigate to Settings
        composeRule.onNodeWithContentDescription(context.getString(R.string.cd_menu)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.screen_settings)).performClick()
        val shakeRow = composeRule.onNodeWithText(context.getString(R.string.settings_shake))

        shakeRow.assertIsDisplayed()
        val config = shakeRow.fetchSemanticsNode().config
        assertTrue("Shake to roll row must be clickable for TalkBack", config.contains(SemanticsActions.OnClick))
        assertTrue(
            "Shake to roll row must expose a toggle state to TalkBack",
            config.contains(SemanticsProperties.ToggleableState),
        )
    }

    @Test
    fun diceCountSliderHasContentDescriptionAndStateDescription() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext

        // Open menu and navigate to Settings
        composeRule.onNodeWithContentDescription(context.getString(R.string.cd_menu)).performClick()
        composeRule.onNodeWithText(context.getString(R.string.screen_settings)).performClick()
        val slider = composeRule.onNodeWithTag("dice-count-slider")

        slider.assertIsDisplayed()
        val config = slider.fetchSemanticsNode().config
        assertTrue(
            "Dice count slider must have a contentDescription for TalkBack",
            config.contains(SemanticsProperties.ContentDescription),
        )
        assertTrue(
            "Dice count slider must have a stateDescription for TalkBack",
            config.contains(SemanticsProperties.StateDescription),
        )
    }
}
