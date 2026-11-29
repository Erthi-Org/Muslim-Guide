package org.erthi.guide

import android.app.Application
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.util.AtomicFile
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class KeyboardAssessmentTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private val questions = listOf(
        question("choice", AssessmentType.Choice, listOf("Red", "Blue"), listOf("Red")),
        question("boolean", AssessmentType.TrueFalse, listOf("true", "false"), listOf("true")),
        question("matching", AssessmentType.Matching, listOf("Circle", "Square", "Triangle"),
            listOf("Circle", "Square"), listOf("First shape", "Second shape")),
        question("order", AssessmentType.Ordering, listOf("One", "Two"), listOf("One", "Two"))
    )

    @Test fun completesAndReviewsAllAssessmentFormatsWithKeyboardOnly() {
        val app = rule.activity.application as Application
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val phase = InstrumentationRegistry.getArguments().getString("keyboardAssessmentPhase")
        val originalTouchMode = rule.runOnIdle { rule.activity.window.decorView.isInTouchMode }
        instrumentation.setInTouchMode(false)
        val file = AtomicFile(File(app.cacheDir, "keyboard-assessment.json"))
        if (phase != "verify") file.delete()
        var keepSnapshot = false
        try {
            val store = LearningProgressStore(app, file, "keyboard-assessment-legacy")
            val packaged = AssetLessonCatalog(app.assets)
            val activity = packaged.paths.getValue("prayer").first()
            val catalog = object : LessonCatalog by packaged {
                override val paths = packaged.paths + ("prayer" to
                    (listOf(activity) + questions.map { LessonStep.Assessment(it.id, setOf(activity.id)) }))
                override fun assessment(id: String, language: String) = questions.single { it.id == id }
                override fun assessmentLanguage(id: String, language: String) = "en"
            }
            val content = GuideContentRepository(app.assets, catalog)
            val model = GuideModel(app, store, content)
            rule.runOnUiThread {
                rule.activity.window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
            }
            rule.setContent { MaterialTheme { HomeScreen({}, {}, {}, model) } }
            rule.waitUntil(20000) { rule.activity.hasWindowFocus() }

            if (rule.activity.resources.configuration.fontScale >= 1.5f) activate(R.string.guide_navigation)
            activate(R.string.library)
            activate(R.string.learn_prayer)
            if (phase == "verify") {
                activate(R.string.lesson_resume)
                rule.onNodeWithText("Blue").assertIsSelected()
                activate("Red")
                submit()
                feedback("choice", correct = true)
                assertEquals(setOf(questions.first().id), store.load(content.paths).passedAssessments)
                return
            }
            activate(R.string.lesson_start)
            activate(R.string.next)
            rule.onNodeWithText(text(R.string.assessment_prerequisites)).assertIsDisplayed()
            activate(R.string.previous)
            activate(R.string.activity_finished)
            activate(R.string.next)

            activate("Blue")
            if (phase == "seed") {
                val saved = store.load(content.paths)
                assertEquals(AssessmentAttempt(listOf("Blue")), saved.assessmentAttempts[questions.first().id])
                assertEquals(emptySet<String>(), saved.passedAssessments)
                keepSnapshot = true
                return
            }
            rule.onNodeWithText(text(R.string.assessment_answer_review)).assertDoesNotExist()
            submit()
            feedback("choice", correct = false)
            rule.onNodeWithText("Blue").assertIsSelected()
            rule.onNodeWithText(text(R.string.assessment_answer_review)).assert(SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))
            activate(R.string.retry)
            activate("Blue")
            activate("Red")
            submit()
            feedback("choice", correct = true)
            rule.onNodeWithText("Red").assertIsSelected()
            activate(R.string.next)

            activate("false")
            moveFocusTo(hasText("false"))
            press(Key.DirectionUp)
            rule.onNodeWithText("true").assertIsFocused()
            press(Key.DirectionCenter)
            rule.onNodeWithText("true").assertIsSelected()
            submit()
            feedback("boolean", correct = true)
            activate(R.string.next)

            activate(hasContentDescription("First shape, Triangle"))
            activate(hasContentDescription("First shape, Circle"))
            activate(hasContentDescription("Second shape, Square"))
            submit()
            feedback("matching", correct = true)
            activate(R.string.next)

            activate("Two")
            activate(R.string.assessment_undo_last)
            activate("One")
            activate("Two")
            submit()
            feedback("order", correct = true)
            rule.onNodeWithText("1. One").assertExists()
            rule.onNodeWithText("2. Two").assertExists()
            captureGuideScreen("assessment-keyboard-synthetic", rule.activity.resources.configuration)

            activate(R.string.retry)
            activate("One")
            activate(R.string.learn_prayer)
            activate(R.string.lesson_resume)
            rule.onNodeWithText("1. One").assertExists()
            activate("Two")
            submit()
            feedback("order", correct = true)
            rule.onNodeWithTag("assessment-submit").assertIsNotEnabled()

            val reloaded = store.load(content.paths)
            assertEquals(questions.map { it.id }.toSet(), reloaded.passedAssessments)
            assertEquals(questions.last().id, reloaded.positions["prayer"])
            assertEquals(AssessmentAttempt(listOf("One", "Two"), submitted = true),
                reloaded.assessmentAttempts[questions.last().id])
        } finally {
            if (!keepSnapshot) file.delete()
            instrumentation.setInTouchMode(originalTouchMode)
        }
    }

    private fun submit() = activate(hasTestTag("assessment-submit"))

    private fun feedback(id: String, correct: Boolean) {
        val outcome = if (correct) "Correct" else "Incorrect"
        rule.onNodeWithText("$outcome $id").assertExists()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
    }

    private fun activate(id: Int) = activate(text(id))

    private fun activate(label: String) = activate(hasText(label))

    private fun text(id: Int) = rule.activity.getString(id)

    private fun activate(target: SemanticsMatcher) {
        moveFocusTo(target)
        press(Key.Enter)
    }

    private fun moveFocusTo(target: SemanticsMatcher) {
        val activatable = target and hasClickAction() and isEnabled()
        val visited = linkedSetOf<String>()
        repeat(70) {
            val focused = rule.onAllNodes(isFocused()).fetchSemanticsNodes()
            if (focused.any(activatable::matches)) return
            visited += focused.mapNotNull { node ->
                node.config.getOrNull(SemanticsProperties.Text)?.joinToString()
                    ?: node.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()
            }
            press(Key.Tab)
        }
        error("Tab traversal could not reach ${target.description}. Focused nodes: $visited")
    }

    private fun press(key: Key) {
        rule.onRoot().performKeyInput { pressKey(key) }
        rule.waitForIdle()
    }

    private fun question(
        key: String,
        type: AssessmentType,
        options: List<String>,
        answers: List<String>,
        prompts: List<String> = emptyList()
    ) = AssessmentQuestion(
        id = "prayer:quiz:keyboard-$key",
        type = type,
        prompt = "Synthetic $key question",
        options = options.map { AnswerOption(it, it) },
        matchingPrompts = prompts,
        correctAnswers = answers,
        source = "Synthetic keyboard fixture",
        feedback = AssessmentFeedback("Correct $key", "Incorrect $key")
    )
}
