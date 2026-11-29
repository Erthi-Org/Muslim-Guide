package org.erthi.guide

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AssessmentCardTest {
    @get:Rule val rule = createComposeRule()

    @Test fun wrongAnswerDoesNotPassAndRetryClearsSelection() {
        val question = AssessmentQuestion(
            "color", AssessmentType.Choice, "Select red.",
            listOf(AnswerOption("red", "Red tile"), AnswerOption("blue", "Blue tile")),
            emptyList(), listOf("red"), "Synthetic fixture"
        )
        var passes = 0
        rule.setContent {
            MaterialTheme {
                AssessmentCard(question, englishFallback = false, passed = false, onPass = { passes++ })
            }
        }
        val submit = rule.onNodeWithTag("assessment-submit")
        submit.assertIsNotEnabled()
        rule.onNodeWithText("Blue tile").performClick().assertIsSelected()
        submit.performClick().assertIsNotEnabled()
        rule.runOnIdle { assertEquals(0, passes) }
        rule.onNodeWithTag("assessment-retry").performClick()
        submit.assertIsNotEnabled()
        rule.onNodeWithText("Red tile").performClick().assertIsSelected()
        submit.performClick()
        rule.runOnIdle { assertEquals(1, passes) }
    }
}
