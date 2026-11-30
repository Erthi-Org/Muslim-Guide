package org.erthi.guide

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.util.AtomicFile
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import java.io.IOException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class AssessmentSessionDeviceTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val session = AssessmentSession("synthetic-review", 1, listOf(
        question("one", AssessmentType.Choice, listOf("red", "blue"), listOf("red")),
        question("two", AssessmentType.TrueFalse, listOf("true", "false"), listOf("true")),
        question("three", AssessmentType.Matching, listOf("square", "circle"), listOf("square", "circle"),
            listOf("Left", "Right")),
        question("four", AssessmentType.Ordering, listOf("first", "second"), listOf("first", "second"))
    ))
    private fun question(id: String, type: AssessmentType, options: List<String>, correct: List<String>,
        prompts: List<String> = emptyList()) = AssessmentQuestion(id, type, "Fixture $id",
        options.map { AnswerOption(it, it) }, prompts, correct, "Synthetic test fixture")

    @Test fun multiQuestionRoundSurvivesActiveProcessDeath() {
        val phase = InstrumentationRegistry.getArguments().getString("reviewSessionPhase")
        val directory = rule.activity.cacheDir
        val snapshot = AtomicFile(File(directory, "multi-question-session.json"))
        val marker = File(directory, "multi-question-session-staged")
        if (phase != "verify") snapshot.delete()
        if (phase == "seed") marker.delete()
        val store = AssessmentSessionStore(session, snapshot)
        try {
            rule.setContent { MaterialTheme { AssessmentSessionScreen(session, store) } }
            if (phase != "verify") {
                rule.onNodeWithText(text(R.string.assessment_session_submit)).assertIsNotEnabled()
                tap("blue")
                tap(R.string.next)
                tap("true")
                tap(R.string.previous)
                rule.onNodeWithText("blue").assertIsSelected()
                // An incomplete attempt may be edited before it is committed as a scored round.
                tap("red")
                tap(R.string.next)
                tap(R.string.next)
                assertEquals(2, store.load().position)
                assertTrue(store.load().history.isEmpty())
                if (phase == "seed") {
                    marker.writeText("staged")
                    check(!CountDownLatch(1).await(90, TimeUnit.SECONDS))
                    error("The active session process was not stopped by ADB")
                }
            }
            rule.onNodeWithText("Fixture three").assertExists()
            rule.onNodeWithText(text(R.string.assessment_answer_review)).assertDoesNotExist()
            tap(R.string.previous)
            rule.onNodeWithText("true").assertIsSelected()
            tap(R.string.previous)
            rule.onNodeWithText("red").assertIsSelected()
            tap(R.string.next)
            tap(R.string.next)
            rule.onNodeWithContentDescription("Left, square").performScrollTo().performClick()
            rule.onNodeWithContentDescription("Right, circle").performScrollTo().performClick()
            tap(R.string.next)
            tap("second")
            tap("first")
            rule.onNodeWithText(text(R.string.assessment_answer_review)).assertDoesNotExist()
            tap(R.string.assessment_session_submit)
            val score = rule.activity.getString(R.string.assessment_session_score, 3, 4)
            rule.onNodeWithText(score).assertExists()
            assertTrue(store.load().completed)
            assertEquals(1, store.load().history.size)
            repeat(3) { tap(R.string.next) }
            rule.onNodeWithText(text(R.string.assessment_answer_review)).assertExists()
            val capture = if (phase == "verify") "multi-question-restart-synthetic" else "multi-question-review-synthetic"
            captureGuideScreen(capture, rule.activity.resources.configuration)
            assertEquals(1, store.load().history.size)
            tap(R.string.retry)
            assertTrue(store.load().completed)
            assertEquals(1, store.load().history.size)
            assertFalse(store.load().reviewing)
            rule.onNodeWithText(score).assertExists()
            rule.onNodeWithText("Fixture one").assertExists()
            rule.onNodeWithText("red").assertIsNotSelected()
        } finally {
            if (phase != "seed") {
                marker.delete()
                snapshot.delete()
            }
        }
    }

    @Test fun rejectsCorruptIncompatibleAndStaleSessionSavesWithoutReplacement() {
        val file = AtomicFile(File.createTempFile("review-state", ".json", rule.activity.cacheDir))
        file.delete()
        try {
            val store = AssessmentSessionStore(session, file)
            val blank = session.initial()
            val answer = session.answer(blank, AssessmentAttempt(listOf("red")))
            assertTrue(store.save(blank, answer))
            val previous = file.readFully()
            assertFalse(store.save(blank, session.move(blank, 1)))
            assertTrue(previous.contentEquals(file.readFully()))
            val incompatible = AssessmentSessionStore(AssessmentSession(session.id, 2, session.questions), file)
            assertThrows(IOException::class.java) { incompatible.load() }
            assertFalse(incompatible.save(blank, answer))
            val missing = AssessmentSessionStore(AssessmentSession(session.id, 1, session.questions.dropLast(1)), file)
            assertThrows(IOException::class.java) { missing.load() }
            val truncated = previous.copyOf(previous.size - 2)
            file.writeSnapshot(truncated)
            assertThrows(IOException::class.java) { store.load() }
            assertFalse(store.save(blank, answer))
            assertTrue(truncated.contentEquals(file.readFully()))
        } finally {
            file.delete()
        }
    }

    @Test fun concurrentSessionSavesAcceptExactlyOneUpdateOfTheSameSnapshot() {
        val file = AtomicFile(File.createTempFile("review-concurrent", ".json", rule.activity.cacheDir))
        file.delete()
        val start = CountDownLatch(1)
        val workers = Executors.newFixedThreadPool(2)
        val blank = session.initial()
        val updates = listOf(session.answer(blank, AssessmentAttempt(listOf("red"))), session.move(blank, 1))
        try {
            val writes = updates.map { next ->
                workers.submit<Boolean> {
                    check(start.await(5, TimeUnit.SECONDS))
                    AssessmentSessionStore(session, file).save(blank, next)
                }
            }
            start.countDown()
            val accepted = writes.map { it.get(10, TimeUnit.SECONDS) }
            assertEquals(1, accepted.count { it })
            assertEquals(updates[accepted.indexOf(true)], AssessmentSessionStore(session, file).load())
        } finally {
            workers.shutdownNow()
            file.delete()
        }
    }

    private fun text(id: Int) = rule.activity.getString(id)
    private fun tap(id: Int) = tap(text(id))
    private fun tap(label: String) = rule.onNode(hasText(label) and hasClickAction()).performScrollTo().performClick()
}
