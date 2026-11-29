package org.erthi.guide

import androidx.compose.ui.graphics.luminance
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test

class DashboardThemeTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun chooseTheme(option: Int) {
        rule.onNodeWithContentDescription(rule.activity.getString(R.string.settings)).performClick()
        val label = rule.activity.getString(option)
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(label))
        rule.onNodeWithText(label).performClick()
        val back = rule.activity.getString(R.string.back)
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(back))
        rule.onNodeWithText(back).performClick()
    }

    private fun backgroundLuminance(): Float {
        val pixels = rule.onNodeWithTag("guide-root").captureToImage().toPixelMap()
        return pixels[1, pixels.height / 2].luminance()
    }

    @Test fun highContrastReplacesDashboardBackgroundWithBlackOrWhite() {
        chooseTheme(R.string.light)
        rule.onNodeWithContentDescription(rule.activity.getString(R.string.settings)).performClick()
        val toggle = hasText(rule.activity.getString(R.string.high_contrast)) and isToggleable()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(toggle)
        val switch = rule.onNode(toggle)
        val enabled = switch.fetchSemanticsNode().config[androidx.compose.ui.semantics.SemanticsProperties.ToggleableState] ==
            androidx.compose.ui.state.ToggleableState.On
        if (!enabled) switch.performClick()
        switch.assertIsOn()
        val back = rule.activity.getString(R.string.back)
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(back))
        rule.onNodeWithText(back).performClick()
        assertTrue(backgroundLuminance() > .99f)
        chooseTheme(R.string.dark)
        assertTrue(backgroundLuminance() < .01f)
    }

    @Test fun homeActuallyChangesBetweenLightAndDark() {
        chooseTheme(R.string.light)
        assertTrue(backgroundLuminance() > .7f)
        rule.activityRule.scenario.onActivity { activity ->
            val bars = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            assertTrue(bars.isAppearanceLightStatusBars)
        }
        chooseTheme(R.string.dark)
        assertTrue(backgroundLuminance() < .3f)
        rule.activityRule.scenario.onActivity { activity ->
            val bars = WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            assertFalse(bars.isAppearanceLightStatusBars)
        }
    }
}
