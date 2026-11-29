package org.erthi.guide

import org.junit.Assert.*
import org.junit.Test

class AssessmentSessionTest {
    private fun question(id: String) = AssessmentQuestion(id, AssessmentType.Choice, "Fixture",
        listOf(AnswerOption("a", "A"), AnswerOption("b", "B")), emptyList(), listOf("a"), "Fixture")

    @Test fun rejectsEmptyAndDuplicateCatalogsAndInvalidDrafts() {
        val first = question("first")
        assertThrows(IllegalArgumentException::class.java) { AssessmentSession("test", 1, emptyList()) }
        assertThrows(IllegalArgumentException::class.java) { AssessmentSession("test", 1, listOf(first, first)) }
        val session = AssessmentSession("test", 1, listOf(first, question("second")))
        val blank = session.initial()
        assertFalse(session.accepts(blank.copy(draft = emptyList())))
        assertFalse(session.accepts(blank.copy(position = 7)))
        assertFalse(session.accepts(blank.copy(reviewing = true)))
        assertEquals(blank, session.answer(blank, AssessmentAttempt(listOf("other"))))
        assertEquals(blank, session.answer(blank, AssessmentAttempt(listOf("a"), submitted = true)))
        assertEquals(blank, session.submit(blank))
        assertEquals(1, session.move(blank, 1).position)
        assertEquals(blank, session.move(blank, -1))
    }

    @Test fun submissionIsIdempotentAndRetryKeepsBoundedHistoryAndCompletion() {
        val session = AssessmentSession("test", 1, listOf(question("question")))
        var state = session.initial()
        repeat(MAX_REVIEW_HISTORY + 2) {
            val draft = session.answer(state, AssessmentAttempt(listOf("a")))
            val done = session.submit(draft)
            assertTrue(done.completed)
            assertTrue(done.reviewing)
            assertEquals(1, session.score(done.history.last()))
            assertEquals(done, session.submit(done))
            assertEquals(done, session.answer(done, AssessmentAttempt(listOf("b"))))
            state = session.retry(done)
            assertTrue(state.completed)
            assertFalse(state.reviewing)
            assertEquals(session.initial().draft, state.draft)
        }
        assertEquals(MAX_REVIEW_HISTORY, state.history.size)
    }
}
