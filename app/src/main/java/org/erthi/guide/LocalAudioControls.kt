package org.erthi.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.text.NumberFormat

/** Controls for an approved media host. No public destination enables media yet. */
@Composable
internal fun LocalAudioControls(
    state: AudioPlaybackState,
    speed: Float,
    repeating: Boolean,
    textAlternative: String,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onStop: () -> Unit,
    onSpeed: () -> Unit,
    onRepeat: () -> Unit
) {
    val playing = state == AudioPlaybackState.Playing
    val ready = state == AudioPlaybackState.Paused || state == AudioPlaybackState.Finished || playing
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (!ready) {
            Text(stringResource(if (state == AudioPlaybackState.Loading) R.string.loading else R.string.no_audio))
        }
        Text(textAlternative)
        Button(
            onClick = if (playing) onPause else onPlay,
            enabled = ready,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text(stringResource(if (playing) R.string.audio_pause else R.string.audio_play))
        }
        OutlinedButton(onClick = onStop, enabled = ready, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.audio_stop))
        }
        OutlinedButton(onClick = onSpeed, enabled = ready, modifier = Modifier.heightIn(min = 48.dp)) {
            Text(stringResource(R.string.audio_speed, NumberFormat.getNumberInstance(LocalConfiguration.current.locales[0]).format(speed)))
        }
        OutlinedButton(
            onClick = onRepeat, enabled = ready,
            modifier = Modifier.heightIn(min = 48.dp).semantics { selected = repeating }
        ) {
            Text(stringResource(R.string.audio_repeat))
        }
    }
}
