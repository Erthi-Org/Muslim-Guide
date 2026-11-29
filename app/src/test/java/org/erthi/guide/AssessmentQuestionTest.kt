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
}
