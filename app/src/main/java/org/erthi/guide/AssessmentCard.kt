package org.erthi.guide

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
internal fun AssessmentCard(
    question: AssessmentQuestion,
    englishFallback: Boolean,
    passed: Boolean,
    attempt: AssessmentAttempt,
    standaloneActions: Boolean = true,
    onAttemptChanged: (AssessmentAttempt) -> Unit
) {
    val ordering = question.type == AssessmentType.Ordering
    val activeAttempt = attempt.takeIf(question::accepts) ?: question.emptyAttempt()
    val answers = activeAttempt.answers
    val result = if (activeAttempt.submitted) question.isCorrect(answers) else null
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(question.prompt, style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.semantics { heading() })
        if (englishFallback) Text(stringResource(R.string.english_content))
        if (ordering) {
            if (answers.isNotEmpty()) {
                Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
                    answers.forEachIndexed { index, id ->
                        val option = question.options.first { it.id == id }
                        Text("${index + 1}. ${option.text}")
                    }
                }
            }
            for (option in question.options) {
                if (option.id !in answers) {
                    OutlinedButton(onClick = { onAttemptChanged(AssessmentAttempt(answers + option.id)) },
                        enabled = result == null, modifier = Modifier.fillMaxWidth()) {
                        Text(option.text)
                    }
                }
            }
            if (result == null && answers.isNotEmpty()) {
                TextButton(onClick = { onAttemptChanged(AssessmentAttempt(answers.dropLast(1))) }) {
                    Text(stringResource(R.string.assessment_undo_last))
                }
            }
        } else {
            repeat(question.answerCount) { index ->
                Column(Modifier.selectableGroup()) {
                    val matchingPrompt = question.matchingPrompts.getOrNull(index)
                    matchingPrompt?.let { prompt ->
                        Text(prompt, style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.semantics { heading() })
                    }
                    for (option in question.options) {
                        val selected = answers[index] == option.id
                        val available = result == null && (selected || option.id !in answers)
                        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                            .selectable(selected = selected, enabled = available, role = Role.RadioButton,
                                onClick = {
                                    val updated = answers.toMutableList().apply { set(index, option.id) }
                                    onAttemptChanged(AssessmentAttempt(updated))
                                })
                            .semantics {
                                if (matchingPrompt != null) contentDescription = "$matchingPrompt, ${option.text}"
                            },
                            verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(selected = selected, onClick = null, enabled = available)
                            Text(option.text)
                        }
                    }
                }
            }
        }
        if (standaloneActions) {
            Button(modifier = Modifier.testTag("assessment-submit"),
                enabled = result == null && question.canGrade(answers),
                onClick = { onAttemptChanged(activeAttempt.copy(submitted = true)) }) {
                Text(stringResource(R.string.assessment_check))
            }
        }
        val feedback = when (result) {
            true -> question.feedback?.correct ?: stringResource(R.string.assessment_correct)
            false -> question.feedback?.incorrect ?: stringResource(R.string.assessment_incorrect)
            null -> if (passed) stringResource(R.string.assessment_passed) else null
        }
        if (feedback != null) Text(feedback,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        if (result == false) {
            Text(stringResource(R.string.assessment_answer_review),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() })
            question.correctAnswers.forEachIndexed { index, id ->
                val answer = question.options.first { it.id == id }.text
                val prompt = question.matchingPrompts.getOrNull(index)
                Text(when {
                    prompt != null -> "$prompt — $answer"
                    ordering -> "${index + 1}. $answer"
                    else -> answer
                })
            }
        }
        if (standaloneActions && (result != null || answers.any { it.isNotEmpty() })) {
            TextButton(modifier = Modifier.testTag("assessment-retry"),
                onClick = { onAttemptChanged(question.emptyAttempt()) }) { Text(stringResource(R.string.retry)) }
        }
        Text(question.source, style = MaterialTheme.typography.labelMedium)
    }
}
