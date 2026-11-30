package org.erthi.guide

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AssessmentQuestionTest {
    private val colors = listOf(AnswerOption("red", "Red"), AnswerOption("blue", "Blue"))

    @Test fun choiceAndTrueFalseRequireOneRecognizedAnswer() {
        val choice = AssessmentQuestion("color", AssessmentType.Choice, "Select red.",
            colors, emptyList(), listOf("red"), "Synthetic fixture")
        assertTrue(choice.isCorrect(listOf("red")))
        assertFalse(choice.isCorrect(listOf("blue")))
        assertFalse(choice.canGrade(listOf("red", "blue")))

        val trueFalse = AssessmentQuestion("color2", AssessmentType.TrueFalse, "Red is a color.",
            listOf(AnswerOption("true", "True"), AnswerOption("false", "False")),
            emptyList(), listOf("true"), "Synthetic fixture")
        assertTrue(trueFalse.isCorrect(listOf("true")))
        assertFalse(trueFalse.canGrade(listOf("red")))
    }

    @Test fun matchingAndOrderingRequireCompleteUniqueSelectionsAndCompareOrder() {
        val matching = AssessmentQuestion("match", AssessmentType.Matching, "Match each item with its color.",
            colors, listOf("Red tile", "Blue tile"), listOf("red", "blue"), "Synthetic fixture")
        val ordering = AssessmentQuestion("order", AssessmentType.Ordering, "Select red before blue.",
            colors, emptyList(), listOf("red", "blue"), "Synthetic fixture")
        for (question in listOf(matching, ordering)) {
            assertFalse(question.canGrade(listOf("red")))
            assertFalse(question.canGrade(listOf("red", "red")))
            assertTrue(question.canGrade(listOf("blue", "red")))
            assertFalse(question.isCorrect(listOf("blue", "red")))
            assertTrue(question.isCorrect(listOf("red", "blue")))
        }
    }

    @Test fun maximumOrderingAndMatchingRejectInvalidDefinitions() {
        val options = (1..10).map { AnswerOption("tile-$it", "Tile $it") }
        val order = options.map { it.id }
        val ordering = AssessmentQuestion("max", AssessmentType.Ordering, "Order the tiles.",
            options, emptyList(), order, "Synthetic fixture")
        assertTrue(ordering.isCorrect(order))
        assertFalse(ordering.canGrade(order.dropLast(1)))
        assertFalse(ordering.canGrade(order.dropLast(1) + "missing"))
        assertFalse(ordering.canGrade(order + order.first()))
        for (invalid in listOf<() -> AssessmentQuestion>(
            { ordering.copy(options = options + AnswerOption("tile-11", "Tile 11")) },
            { ordering.copy(options = options.dropLast(1) + options.first()) },
            { ordering.copy(type = AssessmentType.Matching, matchingPrompts = listOf("Only one")) },
            { ordering.copy(type = AssessmentType.TrueFalse, correctAnswers = listOf(order.first())) }
        )) {
            assertTrue(runCatching(invalid).exceptionOrNull() is IllegalArgumentException)
        }
    }

    @Test fun storedAttemptsAcceptPartialAnswersAndRejectUnknownOrMalformedSelections() {
        val matching = AssessmentQuestion("match", AssessmentType.Matching, "Match the colors.",
            colors, listOf("Red tile", "Blue tile"), listOf("red", "blue"), "Synthetic fixture")
        val ordering = AssessmentQuestion("order", AssessmentType.Ordering, "Order the colors.",
            colors, emptyList(), listOf("red", "blue"), "Synthetic fixture")
        assertTrue(matching.accepts(matching.emptyAttempt()))
        assertTrue(matching.accepts(AssessmentAttempt(listOf("", "blue"))))
        assertTrue(ordering.accepts(AssessmentAttempt(listOf("red"))))
        assertFalse(ordering.accepts(AssessmentAttempt(listOf(""))))
        assertFalse(matching.accepts(AssessmentAttempt(listOf("red", "red"))))
        assertFalse(matching.accepts(AssessmentAttempt(listOf("unknown", ""))))
        assertFalse(matching.accepts(AssessmentAttempt(listOf("red", ""), submitted = true)))
        assertTrue(matching.accepts(AssessmentAttempt(listOf("blue", "red"), submitted = true)))
    }

}
