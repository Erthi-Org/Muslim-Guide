package org.erthi.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import java.io.IOException

/** Internal review surface. The published lesson catalog supplies no session entry points. */
@Composable
internal fun AssessmentSessionScreen(session: AssessmentSession, store: AssessmentSessionStore) {
    var state by remember(session, store) {
        mutableStateOf(try { store.load() } catch (_: IOException) { null })
    }
    var failed by remember(session, store) { mutableStateOf(false) }
    val current = state

    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (current == null || failed) {
            val error = if (current == null) R.string.backup_error else R.string.learning_save_error
            Text(stringResource(error),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        }
        if (current == null) return@Column
        fun update(next: AssessmentSessionState) {
            if (state != current) return
            if (store.save(current, next)) {
                state = next
                failed = false
            } else {
                failed = true
            }
        }

        if (current.reviewing) {
            PageTitle(stringResource(R.string.assessment_session_score,
                session.score(current.history.last()), session.questions.size))
        }
        PageTitle(stringResource(R.string.lesson_step, current.position + 1, session.questions.size))
        AssessmentCard(session.questions[current.position], englishFallback = false, passed = false,
            attempt = current.current, standaloneActions = false) {
            update(session.answer(current, it))
        }

        Button(enabled = current.position > 0,
            onClick = { update(session.move(current, current.position - 1)) }) {
            Text(stringResource(R.string.previous))
        }
        Button(enabled = current.position < session.questions.lastIndex,
            onClick = { update(session.move(current, current.position + 1)) }) {
            Text(stringResource(R.string.next))
        }
        if (current.reviewing) {
            Button(onClick = { update(session.retry(current)) }) { Text(stringResource(R.string.retry)) }
        } else {
            Button(enabled = session.canSubmit(current), onClick = { update(session.submit(current)) }) {
                Text(stringResource(R.string.assessment_session_submit))
            }
        }
        val earlierRounds = if (current.reviewing) current.history.dropLast(1) else current.history
        if (earlierRounds.isNotEmpty()) {
            Column(Modifier.testTag("assessment-session-history")) {
                PageTitle(stringResource(R.string.unit_review))
                for (round in earlierRounds.asReversed()) {
                    Text(stringResource(R.string.assessment_session_score, session.score(round), session.questions.size))
                }
            }
        }
    }
}
