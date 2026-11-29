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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
    onPass: () -> Unit
) {
    val ordering = question.type == AssessmentType.Ordering
    var answers by rememberSaveable(question.id) {
        mutableStateOf<ArrayList<String>>(if (ordering) arrayListOf() else ArrayList(List(question.answerCount) { "" }))
    }
    var result by rememberSaveable(question.id) { mutableStateOf<Boolean?>(null) }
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
                    OutlinedButton(onClick = { answers = ArrayList(answers + option.id) },
                        enabled = result == null, modifier = Modifier.fillMaxWidth()) {
                        Text(option.text)
                    }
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
                                onClick = { answers = ArrayList(answers).apply { set(index, option.id) } })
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
        Button(modifier = Modifier.testTag("assessment-submit"),
            enabled = result == null && question.canGrade(answers),
            onClick = {
                result = question.isCorrect(answers)
                if (result == true) onPass()
            }) {
            Text(stringResource(R.string.assessment_check))
        }
        val feedback = when (result) {
            true -> question.feedback?.correct ?: stringResource(R.string.assessment_correct)
            false -> question.feedback?.incorrect ?: stringResource(R.string.assessment_incorrect)
            null -> if (passed) stringResource(R.string.assessment_passed) else null
        }
        if (feedback != null) Text(feedback,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        if (result != null || answers.any { it.isNotEmpty() }) {
            TextButton(modifier = Modifier.testTag("assessment-retry"), onClick = {
                answers = if (ordering) arrayListOf() else ArrayList(List(question.answerCount) { "" })
                result = null
            }) { Text(stringResource(R.string.retry)) }
        }
        Text(question.source, style = MaterialTheme.typography.labelMedium)
    }
}
