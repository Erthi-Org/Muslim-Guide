package org.erthi.guide

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AssessmentCardTest {
    @get:Rule val rule = createComposeRule()

    private var passes = 0

    private fun show(question: AssessmentQuestion, englishFallback: Boolean = false) {
        rule.setContent {
            MaterialTheme {
                Box(Modifier.verticalScroll(rememberScrollState())) {
                    var attempt by remember(question.id) { mutableStateOf(question.emptyAttempt()) }
                    AssessmentCard(question, englishFallback = englishFallback, passed = false, attempt = attempt) { updated ->
                        attempt = updated
                        if (updated.submitted && question.isCorrect(updated.answers)) passes++
                    }
                }
            }
        }
    }

    private fun option(text: String) = rule.onNodeWithText(text).performScrollTo()
    private fun match(label: String) = rule.onNodeWithContentDescription(label).performScrollTo()
    private fun submit() = rule.onNodeWithTag("assessment-submit").performScrollTo()
    private fun retry() = rule.onNodeWithTag("assessment-retry").performScrollTo().performClick()

    @Test fun wrongAnswerDoesNotPassAndRetryClearsSelection() {
        val question = AssessmentQuestion(
            "color", AssessmentType.Choice, "Select red.",
            listOf(AnswerOption("red", "Red tile"), AnswerOption("blue", "Blue tile")),
            emptyList(), listOf("red"), "Synthetic fixture",
            AssessmentFeedback("Red matches the prompt.", "Try the red tile.")
        )
        show(question, englishFallback = true)
        val context = androidx.test.platform.app.InstrumentationRegistry.getInstrumentation().targetContext
        rule.onNodeWithText(context.getString(R.string.english_content)).assertExists()
        submit().assertIsNotEnabled()
        option("Blue tile").performClick().assertIsSelected()
        submit().performClick().assertIsNotEnabled()
        rule.onNodeWithText("Try the red tile.").performScrollTo().assertIsDisplayed()
        rule.runOnIdle { assertEquals(0, passes) }
        retry()
        rule.onNodeWithText("Try the red tile.").assertDoesNotExist()
        submit().assertIsNotEnabled()
        option("Red tile").performClick().assertIsSelected()
        submit().performClick()
        rule.onNodeWithText("Red matches the prompt.").performScrollTo().assertIsDisplayed()
        rule.runOnIdle { assertEquals(1, passes) }
    }

    @Test fun trueFalseRequiresOneAnswerAndReportsBothOutcomes() {
        show(AssessmentQuestion("tf", AssessmentType.TrueFalse, "Two is an even number.",
            listOf(AnswerOption("true", "True"), AnswerOption("false", "False")),
            emptyList(), listOf("true"), "Synthetic fixture"))
        submit().assertIsNotEnabled()
        option("False").performClick()
        submit().performClick()
        rule.runOnIdle { assertEquals(0, passes) }
        retry()
        option("True").performClick()
        submit().performClick()
        rule.runOnIdle { assertEquals(1, passes) }
    }

    @Test fun matchingRejectsReuseAndDistinguishesCorrectPairs() {
        show(AssessmentQuestion("pairs", AssessmentType.Matching, "Match the colors.",
            listOf(AnswerOption("a", "Red"), AnswerOption("b", "Blue")),
            listOf("Red tile", "Blue tile"), listOf("a", "b"), "Synthetic fixture"))
        match("Red tile, Blue").performClick().assertIsSelected()
        match("Blue tile, Blue").assertIsNotEnabled()
        submit().assertIsNotEnabled()
        match("Blue tile, Red").performClick()
        submit().performClick()
        rule.runOnIdle { assertEquals(0, passes) }
        retry()
        match("Red tile, Red").performClick()
        match("Blue tile, Blue").performClick()
        submit().performClick()
        rule.runOnIdle { assertEquals(1, passes) }
        captureGuideScreen("assessment-matching-synthetic")
    }

    @Test fun orderingRejectsReversedSequenceAndRequiresEveryOption() {
        show(AssessmentQuestion("order", AssessmentType.Ordering, "Order the numbers.",
            listOf(AnswerOption("one", "One"), AnswerOption("two", "Two")),
            emptyList(), listOf("one", "two"), "Synthetic fixture"))
        option("Two").performClick()
        submit().assertIsNotEnabled()
        option("One").performClick()
        submit().performClick()
        rule.runOnIdle { assertEquals(0, passes) }
        retry()
        option("One").performClick()
        option("Two").performClick()
        submit().performClick()
        rule.runOnIdle { assertEquals(1, passes) }
        captureGuideScreen("assessment-ordering-synthetic")
    }
}
