package org.erthi.guide

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class, ExperimentalComposeUiApi::class)
class LocalAudioControlsTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    @Test fun transcriptAndKeyboardControlsAreAvailableInTheSyntheticHost() {
        val transcript = "Synthetic text alternative"
        var ready by mutableStateOf(false)
        rule.setContent {
            val input = LocalInputModeManager.current
            SideEffect { input.requestInputMode(InputMode.Keyboard) }
            MaterialTheme {
                Box(Modifier.verticalScroll(rememberScrollState())) {
                    var playing by remember { mutableStateOf(false) }
                    var repeating by remember { mutableStateOf(false) }
                    var speed by remember { mutableStateOf(1f) }
                    LocalAudioControls(
                        state = when {
                            !ready -> AudioPlaybackState.Empty
                            playing -> AudioPlaybackState.Playing
                            else -> AudioPlaybackState.Paused
                        },
                        speed = speed,
                        repeating = repeating,
                        textAlternative = transcript,
                        onPlay = { playing = true },
                        onPause = { playing = false },
                        onStop = { playing = false },
                        onSpeed = { speed = 1.25f },
                        onRepeat = { repeating = !repeating }
                    )
                }
            }
        }
        fun control(id: Int) = rule.onNodeWithText(rule.activity.getString(id)).performScrollTo()
        rule.onNodeWithText(transcript).assertIsDisplayed()
        control(R.string.audio_play).assertIsNotEnabled()
        rule.runOnIdle { ready = true }

        val play = control(R.string.audio_play)
        play.performSemanticsAction(SemanticsActions.RequestFocus) { request -> check(request()) }
        play.assertIsFocused().performKeyInput { pressKey(Key.Enter) }
        control(R.string.audio_pause).assertIsEnabled()
        control(R.string.audio_stop).performClick()
        control(R.string.audio_play).assertIsEnabled()
        control(R.string.audio_repeat).assertIsNotSelected().performClick().assertIsSelected()
        val resources = rule.activity.resources
        val numbers = java.text.NumberFormat.getNumberInstance(resources.configuration.locales[0])
        rule.onNodeWithText(resources.getString(R.string.audio_speed, numbers.format(1f))).performScrollTo().performClick()
        rule.onNodeWithText(resources.getString(R.string.audio_speed, numbers.format(1.25f))).assertExists()
        captureGuideScreen("audio-controls-synthetic")
    }
}
