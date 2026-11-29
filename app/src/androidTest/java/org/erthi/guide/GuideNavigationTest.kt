package org.erthi.guide

import android.content.ClipboardManager
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GuideNavigationTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun scrollTo(label: String) {
        val content = hasText(label) and !hasSetTextAction()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(content)
        rule.onNode(content).performScrollTo()
    }

    private fun waitForText(text: String, timeoutMs: Long = 20000) {
        rule.waitUntil(timeoutMs) {
            rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test fun bookmarkOpensTheSavedVerseAfterActivityRecreation() {
        val search = rule.onNode(hasSetTextAction())
        search.performTextInput("2:43")
        search.performImeAction()
        val result = hasText("2:43") and hasClickAction() and !hasSetTextAction()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(result)
        rule.onNode(result).performClick()
        val bookmark = rule.activity.getString(R.string.bookmark_verse)
        scrollTo(bookmark)
        rule.onNodeWithText(bookmark).assertIsOff().performClick().assertIsOn()
        rule.activityRule.scenario.recreate()

        rule.onNodeWithText(rule.activity.getString(R.string.favorites)).performClick()
        val row = hasText("2:43", substring = true) and hasClickAction()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(row)
        rule.onNode(row).performClick()
        scrollTo(bookmark)
        rule.onNodeWithText(bookmark).assertIsOn()
        captureGuideScreen("saved-verse", rule.activity.resources.configuration)
        rule.onNodeWithText(bookmark).performClick().assertIsOff()
    }

    @Test fun searchDoesNotHideFavoritesAfterReturningFromDetail() {
        rule.onNodeWithText(rule.activity.getString(R.string.app_name)).assertIsDisplayed()
        runCatching {
            captureGuideScreen("guide-home", rule.activity.resources.configuration)
        }.onFailure { android.util.Log.w("ErthiUiTest", "Home screenshot capture failed", it) }
        val title = rule.activity.getString(R.string.child)
        rule.onNode(hasSetTextAction()).assertIsDisplayed().performTextInput(title)
        val moduleButton = hasText(title) and hasClickAction() and !hasSetTextAction()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(moduleButton)
        rule.onNode(moduleButton).performClick()
        val activityTitle = if (rule.activity.resources.configuration.locales[0].language == "ar")
            "أمانة في المدرسة" else "Honesty at school"
        scrollTo(activityTitle)
        rule.onNodeWithText(activityTitle).assertIsDisplayed()
        val goal = rule.activity.getString(R.string.goal)
        scrollTo(goal)
        rule.onNodeWithText(goal).performClick()
        val finished = rule.activity.getString(R.string.goal_finished)
        scrollTo(finished)
        rule.onNodeWithText(finished).performClick()
        rule.onNodeWithText(finished).assertIsOn()
        val favorite = rule.activity.getString(R.string.add_favorite)
        scrollTo(favorite)
        rule.onNodeWithText(favorite).performClick()
        rule.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }
        rule.waitUntil(30000) {
            rule.activity.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        }
        // Wait for Compose to finish re-rendering the recreated Activity after rotation.
        // On API 26 the layout pass after Activity recreation can lag behind the
        // orientation-change configuration update, so assertIsDisplayed would fail on
        // an empty tree without this guard.
        val remove = rule.activity.getString(R.string.remove_favorite)
        waitForText(remove, 20000)
        scrollTo(remove)
        rule.onNodeWithText(remove).assertIsDisplayed()
        val back = rule.activity.getString(R.string.back)
        scrollTo(back)
        rule.onNodeWithText(back).performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("zz-nonexistent")
        val favorites = rule.activity.getString(R.string.favorites)
        rule.onNodeWithText(favorites).performClick()
        scrollTo(title)
        rule.onNodeWithText(title).assertIsDisplayed()
        scrollTo(remove)
        rule.onNodeWithText(remove).performClick()
        rule.onNodeWithText(rule.activity.getString(R.string.progress)).performClick()
        scrollTo(finished)
        rule.onNodeWithText(finished).assertIsOn()
        rule.onNodeWithText(rule.activity.resources.getQuantityString(R.plurals.goal_progress, 1, 1, 1)).assertExists()
    }

    @Test fun searchFindsActivityByBodyAndOpensItDirectly() {
        val arabic = rule.activity.resources.configuration.locales[0].language == "ar"
        val query = if (arabic) "سلّمه للمعلم" else "Give it to your teacher"
        val title = if (arabic) "أمانة في المدرسة" else "Honesty at school"
        val otherTitle = if (arabic) "كلمة طيبة" else "A kind word"

        val searchField = rule.onNode(hasSetTextAction())
        searchField.performTextInput(query)
        searchField.performImeAction()
        scrollTo(title)
        rule.onNodeWithText(title).assertIsDisplayed().performClick()
        rule.onNodeWithText(query, substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(otherTitle).assertDoesNotExist()
        val completed = rule.activity.getString(R.string.activity_finished)
        scrollTo(completed)
        rule.onNodeWithText(completed).assertIsOff().performClick()
        rule.onNodeWithText(completed).assertIsOn()
        scrollTo(rule.activity.getString(R.string.back))
        rule.onNodeWithText(rule.activity.getString(R.string.back)).performClick()
        scrollTo(title)
        rule.onNodeWithText(title).assertIsDisplayed()
        searchField.performTextReplacement(title)
        searchField.performImeAction()
        scrollTo(title)
        val result = rule.onNode(hasText(title) and hasClickAction() and !hasSetTextAction())
        rule.waitUntil(15000) { result.isDisplayed() }
        result.assertIsDisplayed()
        rule.onNodeWithText(rule.activity.getString(R.string.progress)).performClick()
        val total = rule.activity.getString(R.string.activity_progress, 1, 22)
        scrollTo(total)
        rule.onNodeWithText(total).assertIsDisplayed()
    }

    @Test fun verseSearchCanFilterAndOpenAnExactReference() {
        val search = rule.onNode(hasSetTextAction())
        search.performTextInput("١٤:٤٠")
        search.performImeAction()
        val filter = rule.activity.getString(R.string.search_verses)
        rule.onNodeWithText(filter).performClick().assertIsSelected()
        scrollTo("14:40")
        rule.onNodeWithText("14:40").performClick()
        scrollTo("14:40")
        rule.onNodeWithText("14:40").assertIsDisplayed()
        rule.onNodeWithText("2:201").assertDoesNotExist()
        val source = "Tanzil Project · https://tanzil.net"
        scrollTo(source)
        rule.onNodeWithText(source).assertIsDisplayed()
        val expected = rule.activity.assets.open("quran/dua-uthmani-1.1.txt").bufferedReader().useLines { lines ->
            lines.single { it.startsWith("14|40|") }.split('|', limit = 3).last()
        }
        val copy = rule.activity.getString(R.string.copy_verse)
        scrollTo(copy)
        rule.onNodeWithText(copy).assertIsDisplayed().performClick()
        rule.runOnIdle {
            val clipboard = rule.activity.getSystemService(ClipboardManager::class.java)
            assertEquals(expected, clipboard.primaryClip?.getItemAt(0)?.text?.toString())
        }
    }

    @Test fun allRegisteredVersesRenderExactTextWithIndependentReferenceDirection() {
        val verses = rule.activity.assets.open("quran/dua-uthmani-1.1.txt").bufferedReader().useLines { lines ->
            lines.filter { it.firstOrNull()?.isDigit() == true }.map { line ->
                val (surah, ayah, text) = line.split('|', limit = 3)
                "$surah:$ayah" to text
            }.toList()
        }
        assertEquals(16, verses.size)

        fun assertParagraphDirection(text: String, direction: ResolvedTextDirection) {
            val layout = mutableListOf<TextLayoutResult>()
            val textNode = rule.onNodeWithText(text)
            textNode.assertIsDisplayed().performSemanticsAction(SemanticsActions.GetTextLayoutResult) { read ->
                assertTrue(read(layout))
            }
            assertEquals(text, direction, layout.single().getParagraphDirection(0))
        }

        for ((reference, text) in verses) {
            val search = rule.onNode(hasSetTextAction())
            search.performTextReplacement(reference)
            search.performImeAction()
            val result = hasText(reference) and hasClickAction() and !hasSetTextAction()
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(result)
            rule.onNode(result).performClick()

            scrollTo(text)
            assertParagraphDirection(text, ResolvedTextDirection.Rtl)
            scrollTo(reference)
            assertParagraphDirection(reference, ResolvedTextDirection.Ltr)
            val back = rule.activity.getString(R.string.back)
            scrollTo(back)
            rule.onNodeWithText(back).performClick()
        }
    }

    @Test fun settingsOpensOfflinePrivacyHelpAndErthiContact() {
        rule.onNodeWithText(rule.activity.getString(R.string.more)).performClick()
        val privacy = rule.activity.getString(R.string.guide_privacy)
        scrollTo(privacy)
        rule.onNodeWithText(privacy).performClick()
        val privacyCopy = rule.activity.getString(R.string.guide_privacy_device)
        scrollTo(privacyCopy)
        rule.onNodeWithText(privacyCopy).assertIsDisplayed()
        captureGuideScreen("privacy", rule.activity.resources.configuration)

        val back = rule.activity.getString(R.string.back)
        scrollTo(back)
        rule.onNodeWithText(back).performClick()
        val help = rule.activity.getString(R.string.guide_help)
        scrollTo(help)
        rule.onNodeWithText(help).performClick()
        val searchInstructions = rule.activity.getString(R.string.guide_help_search)
        scrollTo(searchInstructions)
        rule.onNodeWithText(searchInstructions).assertIsDisplayed()
        captureGuideScreen("help", rule.activity.resources.configuration)

        scrollTo(back)
        rule.onNodeWithText(back).performClick()
        val about = rule.activity.getString(R.string.guide_about)
        scrollTo(about)
        rule.onNodeWithText(about).performClick()
        val contact = rule.activity.getString(R.string.guide_contact)
        scrollTo(contact)
        rule.onNodeWithText(contact).assertIsDisplayed()
        scrollTo("admin@erthi.org")
        rule.onNodeWithText("admin@erthi.org").assertIsDisplayed()
        captureGuideScreen("about-contact", rule.activity.resources.configuration)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test fun keyboardActivatesTheLibraryAndOfflineSources() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val originalTouchMode = rule.runOnIdle { rule.activity.window.decorView.isInTouchMode }
        instrumentation.setInTouchMode(false)
        try {
            val keyboard = GuideTestKeyboard(rule)
            rule.runOnUiThread {
                rule.activity.window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
            }
            rule.waitUntil(20000) { rule.activity.hasWindowFocus() }
            fun activate(label: Int) = keyboard.activate(hasText(rule.activity.getString(label)))
            if (rule.activity.resources.configuration.fontScale >= 1.5f) activate(R.string.guide_navigation)
            activate(R.string.library)
            activate(R.string.sources)
            val credit = "CC BY 3.0 · Tanzil Project"
            scrollTo(credit)
            rule.onNodeWithText(credit).assertIsDisplayed()
        } finally {
            instrumentation.setInTouchMode(originalTouchMode)
        }
    }

    @Test fun libraryShowsOfflineSourceLicensesAndPendingReview() {
        rule.onNodeWithText(rule.activity.getString(R.string.library)).performClick()
        val sources = rule.activity.getString(R.string.sources)
        scrollTo(sources)
        rule.onNodeWithText(sources).performClick()
        rule.onNodeWithText("CC BY 3.0 · Tanzil Project").assertIsDisplayed()
        rule.onNodeWithText(rule.activity.getString(R.string.quran_scholarly_pending)).assertIsDisplayed()
        rule.onNodeWithText("Apache-2.0 · Erthi").assertIsDisplayed()
    }

    @Test fun libraryOpensOfflineQuranSupplications() {
        rule.onNodeWithText(rule.activity.getString(R.string.library)).performClick()
        val title = rule.activity.getString(R.string.supplications)
        scrollTo(title)
        rule.onNodeWithText(title).performClick()
        val heading = rule.activity.getString(R.string.quran_supplications)
        scrollTo(heading)
        rule.onNodeWithText(heading).assertIsDisplayed()
        scrollTo("14:40")
        rule.onNodeWithText("14:40").assertIsDisplayed()
    }

}
