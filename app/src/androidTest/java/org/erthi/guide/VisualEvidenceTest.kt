package org.erthi.guide

import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextLayoutResult
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Android CI runs these cases with explicit compact and tablet display settings. */
class VisualEvidenceTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun chooseSetting(label: String) {
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(label))
        rule.onNodeWithText(label).performClick()
        rule.waitForIdle()
    }

    private fun chooseDestination(destination: Int) {
        rule.onNodeWithText(rule.activity.getString(R.string.guide_navigation)).performClick()
        val target = hasText(rule.activity.getString(destination)) and hasClickAction()
        rule.onNode(target).performScrollTo().performClick()
        rule.waitForIdle()
    }

    private fun capture(name: String) {
        val capture = InstrumentationRegistry.getInstrumentation().uiAutomation
            .executeShellCommand("screencap -p /data/local/tmp/erthi-screenshots/$name.png")
        android.os.ParcelFileDescriptor.AutoCloseInputStream(capture).use { it.readBytes() }
    }

    @Test fun prayerAndSourcesRemainReachableAtDoubleFontScale() {
        assertEquals(2f, rule.activity.resources.configuration.fontScale, 0.05f)
        assertTrue(rule.activity.resources.configuration.screenWidthDp <= 340)
        for ((code, language, theme) in listOf(
            Triple("en", "English", R.string.light),
            Triple("ar", "العربية", R.string.dark)
        )) {
            chooseDestination(R.string.more)
            chooseSetting(language)
            rule.waitUntil(30000) { rule.activity.resources.configuration.locales[0].language == code }
            assertEquals(if (code == "ar") android.view.View.LAYOUT_DIRECTION_RTL else android.view.View.LAYOUT_DIRECTION_LTR,
                rule.activity.resources.configuration.layoutDirection)
            chooseSetting(rule.activity.getString(theme))
            chooseSetting(rule.activity.getString(R.string.back))

            chooseDestination(R.string.library)
            val sources = rule.activity.getString(R.string.sources)
            val sourceButton = hasText(sources) and hasClickAction()
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(sourceButton)
            rule.onNode(sourceButton).performClick()
            rule.onNodeWithText(sources).assertIsDisplayed()
            val locale = rule.activity.resources.configuration.locales[0]
            val sourceDate = LocalDate.parse(rule.activity.getString(R.string.quran_source_revision_date))
            val expectedDate = sourceDate.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale))
            val date = rule.activity.getString(R.string.quran_source_updated, expectedDate)
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(date))
            val layouts = mutableListOf<TextLayoutResult>()
            rule.onNodeWithText(date).performScrollTo().assertIsDisplayed()
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { action ->
                    assertTrue(action(layouts))
                }
            assertTrue(layouts.isNotEmpty() && layouts.none { it.hasVisualOverflow })
            capture("sources-${code}-200")
            chooseSetting(rule.activity.getString(R.string.back))

            val prayer = rule.activity.getString(R.string.learn_prayer)
            chooseSetting(prayer)
            val lessonButton = hasText(rule.activity.getString(R.string.lesson_start)) or
                hasText(rule.activity.getString(R.string.lesson_resume))
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(lessonButton)
            rule.onNode(lessonButton).performClick()
            val step = (1..3).map { rule.activity.getString(R.string.lesson_step, it, 3) }
                .map { hasText(it) }.reduce { first, second -> first or second }
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(step)
            rule.onNode(step).assertIsDisplayed()
            capture("lesson-prayer-${code}-200")
            chooseSetting(rule.activity.getString(R.string.back))

            val review = rule.activity.getString(R.string.unit_review)
            chooseSetting(review)
            rule.onNodeWithText(review).assertIsDisplayed()
            capture("unit-review-prayer-${code}-200")

            chooseDestination(R.string.home)
            val search = rule.onNode(hasSetTextAction())
            search.performTextReplacement("١٤:٤٠")
            search.performImeAction()
            rule.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
            val verseFilter = hasText(rule.activity.getString(R.string.search_verses)) and hasClickAction()
            rule.onNode(verseFilter).performScrollTo().performClick().assertIsSelected()
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText("14:40"))
            rule.onNodeWithText("14:40").assertIsDisplayed()
            capture("search-${code}-200")
        }
    }

    @Test fun tabletLibraryOpensAllElevenUnits() {
        assertTrue(rule.activity.resources.configuration.smallestScreenWidthDp >= 600)
        val library = rule.activity.getString(R.string.library)
        rule.onNode(hasText(library) and hasClickAction()).performClick()
        capture("library-tablet")

        for (module in modules) {
            val title = rule.activity.getString(module.title)
            val button = hasText(title) and hasClickAction()
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(button)
            rule.onNode(button).assertIsDisplayed().performClick()
            rule.onNodeWithText(title).assertIsDisplayed()
            rule.onNodeWithText(rule.activity.getString(R.string.lesson_objectives)).assertExists()
            rule.onNodeWithText(rule.activity.getString(R.string.lesson_objectives_read)).assertExists()
            rule.onNodeWithText(rule.activity.getString(R.string.lesson_objectives_practice)).assertExists()
            capture("unit-${module.id}-tablet")
            chooseSetting(rule.activity.getString(R.string.back))
        }
    }

}
