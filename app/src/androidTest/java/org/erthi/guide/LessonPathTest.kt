package org.erthi.guide

import android.app.Application
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.util.AtomicFile
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TestRule
import org.junit.runner.RunWith
import org.junit.runners.model.Statement

/** Emulator evidence for the prayer learning path; not a TalkBack or physical-device study. */
@RunWith(AndroidJUnit4::class)
class LessonPathTest {

    @get:Rule(order = 0)
    val clearPrefsRule: TestRule = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                InstrumentationRegistry.getInstrumentation().targetContext.run {
                    deleteSharedPreferences("guide-learning-v1")
                    androidx.core.util.AtomicFile(java.io.File(filesDir, "learning-progress-v1.json")).delete()
                }
                base.evaluate()
            }
        }
    }

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<MainActivity>()

    private fun scrollTo(text: String) {
        try {
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text))
        } catch (_: Throwable) { /* already visible or scroll unavailable */ }
    }

    private fun waitForText(text: String, timeoutMs: Long = 20000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun waitReady() {
        rule.waitUntil(60000) {
            rule.onAllNodesWithContentDescription(rule.activity.getString(R.string.settings))
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun everyPackagedUnitRetainsIndependentCompletionAndResumePosition() {
        val app = rule.activity.application as Application
        val snapshot = AtomicFile(File(app.cacheDir, "all-lesson-paths.json"))
        snapshot.delete()
        try {
            val store = LearningProgressStore(app, snapshot, "all-lesson-paths-legacy")
            val model = GuideModel(app, store)
            assertEquals(11, model.content.paths.size)
            assertEquals(35, model.content.paths.values.sumOf { it.size })
            rule.runOnIdle {
                for ((module, steps) in model.content.paths) {
                    assertTrue(steps.none(model::isCompleted))
                    for (step in steps) {
                        model.saveLessonPosition(module, step)
                        when (step) {
                            is LessonStep.Activity -> model.toggleActivity(step.id)
                            is LessonStep.Reading -> model.toggleReading(step)
                            is LessonStep.Assessment -> error("The packaged catalog awaits assessment approval")
                        }
                    }
                    assertTrue(steps.all(model::isCompleted))
                }
            }
            val restored = GuideModel(app, store)
            for ((module, steps) in restored.content.paths) {
                assertEquals(steps.last().id, restored.lessonPosition(module))
                assertTrue(steps.all(restored::isCompleted))
            }
        } finally {
            snapshot.delete()
        }
    }

    @Test fun prayerLessonPathShowsThreeStepsWithSourceAttribution() {
        waitReady()
        val arabic = rule.activity.resources.configuration.locales[0].language == "ar"
        rule.onNodeWithText(rule.activity.getString(R.string.library)).performClick()
        val prayerTitle = rule.activity.getString(R.string.learn_prayer)
        scrollTo(prayerTitle)
        rule.onNodeWithText(prayerTitle).performClick()
        val startLesson = rule.activity.getString(R.string.lesson_start)
        waitForText(startLesson)
        scrollTo(startLesson)
        rule.onNodeWithText(startLesson).assertIsDisplayed().performClick()
        val step1Text = rule.activity.getString(R.string.lesson_step, 1, 3)
        waitForText(step1Text)
        scrollTo(step1Text)
        rule.onNodeWithText(step1Text).assertExists()
        val step1Title = if (arabic) "تهيّأ للصلاة" else "Prepare for prayer"
        rule.onNodeWithText(step1Title).assertExists()
        val next = rule.activity.getString(R.string.next)
        scrollTo(next)
        rule.onNodeWithText(next).performClick()
        val step2Text = rule.activity.getString(R.string.lesson_step, 2, 3)
        waitForText(step2Text)
        rule.onNodeWithText(step2Text).assertExists()
        rule.onNodeWithText("2:43").assertExists()
        val exactText = rule.activity.assets.open("quran/dua-uthmani-1.1.txt")
            .bufferedReader().useLines { lines ->
                lines.first { it.startsWith("2|43|") }.split('|', limit = 3)[2]
            }
        scrollTo(exactText)
        rule.onNodeWithText(exactText).assertExists()
        val languageLabel = rule.activity.getString(R.string.quran_language)
        scrollTo(languageLabel)
        rule.onNodeWithText(languageLabel).assertIsDisplayed()
        scrollTo("Tanzil Project · https://tanzil.net")
        rule.onNodeWithText("Tanzil Project · https://tanzil.net").assertExists()
        scrollTo(next)
        rule.onNodeWithText(next).performClick()
        val step3Text = rule.activity.getString(R.string.lesson_step, 3, 3)
        waitForText(step3Text)
        rule.onNodeWithText(step3Text).assertExists()
        val step2Title = if (arabic) "تدرّب ثم اسأل" else "Practise and ask"
        scrollTo(step2Title)
        rule.onNodeWithText(step2Title).assertExists()
        scrollTo(prayerTitle)
        rule.onNodeWithText(prayerTitle).performClick()
        val resume = rule.activity.getString(R.string.lesson_resume)
        waitForText(resume)
        scrollTo(resume)
        rule.onNodeWithText(resume).performClick()
        waitForText(step3Text)
        val previous = rule.activity.getString(R.string.previous)
        scrollTo(previous)
        rule.onNodeWithText(previous).performClick()
        waitForText(step2Text)
    }

    @Test fun supplicationsUsesItsOwnFiveStepPath() {
        waitReady()
        rule.onNodeWithText(rule.activity.getString(R.string.library)).performClick()
        val title = rule.activity.getString(R.string.supplications)
        scrollTo(title)
        rule.onNodeWithText(title).performClick()
        val resources = rule.activity.resources
        val outline = resources.getString(
            R.string.unit_outline,
            resources.getQuantityString(R.plurals.unit_activities, 2, 2),
            resources.getQuantityString(R.plurals.unit_verses, 3, 3)
        )
        scrollTo(outline)
        rule.onNodeWithText(outline).assertExists()
        captureGuideScreen("supplications-outline")
        val start = rule.activity.getString(R.string.lesson_start)
        scrollTo(start)
        rule.onNodeWithText(start).performClick()

        val next = rule.activity.getString(R.string.next)
        for (step in 1..5) {
            waitForText(rule.activity.getString(R.string.lesson_step, step, 5))
            if (step in 2..4) {
                val reference = listOf("2:201", "7:23", "14:40")[step - 2]
                scrollTo(reference)
                rule.onNodeWithText(reference).assertExists()
            }
            if (step < 5) {
                scrollTo(next)
                rule.onNodeWithText(next).performClick()
            }
        }
        rule.onNodeWithText(next).assertDoesNotExist()
    }

    @Test fun lessonAllDoneBannerShowsWhenBothActivitiesCompleted() {
        waitReady()
        rule.onNodeWithText(rule.activity.getString(R.string.library)).performClick()
        val prayerTitle = rule.activity.getString(R.string.learn_prayer)
        scrollTo(prayerTitle)
        rule.onNodeWithText(prayerTitle).performClick()

        val startLesson = rule.activity.getString(R.string.lesson_start)
        scrollTo(startLesson)
        rule.onNodeWithText(startLesson).performClick()

        val activityFinished = rule.activity.getString(R.string.activity_finished)
        val next = rule.activity.getString(R.string.next)

        // Step 1 of 3 (lessonStep = 0): only LearningActivityCard(lessons[0]) = prayer:0
        // is visible — exactly one activityFinished node. Toggle it via singular selector.
        val step1 = rule.activity.getString(R.string.lesson_step, 1, 3)
        waitForText(step1)
        scrollTo(activityFinished)
        rule.onNodeWithText(activityFinished).assertIsOff().performClick()
        rule.waitForIdle()

        // Advance step 1 → step 2.
        scrollTo(next)
        rule.onNodeWithText(next).performClick()

        val step2 = rule.activity.getString(R.string.lesson_step, 2, 3)
        waitForText(step2)
        val readingFinished = rule.activity.getString(R.string.reading_finished)
        scrollTo(readingFinished)
        rule.onNodeWithText(readingFinished).assertIsOff().performClick()
        rule.onNodeWithText(readingFinished).assertIsOn()
        val capture = InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("screencap -p /data/local/tmp/erthi-screenshots/lesson-prayer-reading.png")
        android.os.ParcelFileDescriptor.AutoCloseInputStream(capture).use { it.readBytes() }
        scrollTo(next)
        rule.onNodeWithText(next).performClick()

        val step3 = rule.activity.getString(R.string.lesson_step, 3, 3)
        waitForText(step3)
        scrollTo(activityFinished)
        rule.onNodeWithText(activityFinished).assertIsOff().performClick()
        rule.waitForIdle()

        val allDone = rule.activity.getString(R.string.lesson_all_done)
        scrollTo(allDone)
        rule.onNodeWithText(allDone).assertExists()
        scrollTo(prayerTitle)
        rule.onNodeWithText(prayerTitle).performClick()
        val unitComplete = rule.activity.getString(R.string.unit_complete, 3, 3)
        scrollTo(unitComplete)
        rule.onNodeWithText(unitComplete).assertExists()
    }

    @Test fun unitReviewOpensEarlierStepWithoutChangingResumePosition() {
        waitReady()
        rule.onNodeWithText(rule.activity.getString(R.string.library)).performClick()
        val prayer = rule.activity.getString(R.string.learn_prayer)
        scrollTo(prayer)
        rule.onNodeWithText(prayer).performClick()

        fun clickText(text: String) {
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(text) and hasClickAction())
            rule.onNode(hasText(text) and hasClickAction()).assertIsDisplayed().performClick()
        }

        val start = rule.activity.getString(R.string.lesson_start)
        val next = rule.activity.getString(R.string.next)
        clickText(start)
        waitForText(rule.activity.getString(R.string.lesson_step, 1, 3))
        clickText(next)
        waitForText(rule.activity.getString(R.string.lesson_step, 2, 3))
        clickText(next)
        waitForText(rule.activity.getString(R.string.lesson_step, 3, 3))
        clickText(rule.activity.getString(R.string.back))

        val review = rule.activity.getString(R.string.unit_review)
        clickText(review)
        val reference = "2:43"
        val incomplete = rule.activity.getString(R.string.step_incomplete)
        rule.onNode(hasText(reference) and hasText(incomplete) and hasClickAction()).performClick()
        val readingFinished = rule.activity.getString(R.string.reading_finished)
        scrollTo(readingFinished)
        rule.onNodeWithText(readingFinished).assertIsOff().performClick().assertIsOn()
        clickText(rule.activity.getString(R.string.back))
        val completed = rule.activity.getString(R.string.step_complete)
        rule.onNode(hasText(reference) and hasText(completed) and hasClickAction()).assertIsDisplayed()
        captureGuideScreen("prayer-unit-review")
        clickText(rule.activity.getString(R.string.back))

        clickText(rule.activity.getString(R.string.lesson_resume))
        waitForText(rule.activity.getString(R.string.lesson_step, 3, 3))
    }

}
