package org.erthi.guide

import android.content.pm.PackageManager
import android.os.Process
import android.system.Os
import androidx.core.util.AtomicFile
import java.io.File
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.Assert.*
import org.junit.runner.RunWith

/** Emulator evidence is not a TalkBack user study or physical-device approval. */
@RunWith(AndroidJUnit4::class)
class FoundationUiTest {
    @get:Rule val rule=createAndroidComposeRule<MainActivity>()
    private fun waitReady() { rule.waitUntil(30000) { rule.onAllNodesWithContentDescription(rule.activity.getString(R.string.settings)).fetchSemanticsNodes().isNotEmpty() } }
    @Test fun languageChangePreservesAppearanceAndDirection() {
        waitReady()
        val prefs=rule.activity.getSharedPreferences("appearance",0)
        rule.onNodeWithContentDescription(rule.activity.getString(R.string.settings)).performClick()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(rule.activity.getString(R.string.high_contrast)))
        val before=prefs.getBoolean("contrast",false)
        rule.onNode(isToggleable()).performClick()
        rule.waitForIdle()
        assertEquals(!before,prefs.getBoolean("contrast",false))
        val locales = listOf(
            "en" to "English", "fr" to "Français", "tr" to "Türkçe", "ur" to "اردو",
            "id" to "Bahasa Indonesia", "de" to "Deutsch", "es" to "Español", "ar" to "العربية"
        )
        for ((code, label) in locales) {
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(label))
            rule.onNodeWithText(label).performClick()
            rule.waitUntil(30000) {
                rule.activity.resources.configuration.locales[0].toLanguageTag().substringBefore('-') == code
            }
            rule.waitForIdle()
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(label))
            rule.onNodeWithText(label).assertIsSelected()
            val direction=rule.activity.resources.configuration.layoutDirection
            assertEquals(if(code in listOf("ar","ur")) 1 else 0,direction)
            val title = rule.activity.getString(R.string.settings)
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(title))
            rule.onNodeWithText(title).assertIsDisplayed()
            val resources = rule.activity.resources
            listOf(R.plurals.unit_activities, R.plurals.unit_verses).forEach { resource ->
                val counts = listOf(0, 1, 2, 3, 11, 100, 1_000_000)
                val values = counts.map { resources.getQuantityString(resource, it, it) }
                assertTrue(values.all { it.isNotBlank() && "%" !in it })
                if (code == "ar") assertEquals(3, values.take(3).distinct().size)
                if (code == "en") {
                    assertNotEquals(
                        resources.getQuantityString(resource, 1, 1),
                        resources.getQuantityString(resource, 2, 1)
                    )
                }
            }
            // The shell owns this capture and its directory, independently of app uninstall.
            runCatching {
                val output = InstrumentationRegistry.getInstrumentation().uiAutomation
                    .executeShellCommand("screencap -p /data/local/tmp/erthi-screenshots/settings-$code.png")
                android.os.ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
            }.onFailure { android.util.Log.w("ErthiUiTest", "Screenshot capture failed", it) }
        }
        assertEquals(!before,prefs.getBoolean("contrast",false))
    }
    @Test fun frenchSearchAndReadingDiscloseTheActualContentLanguage() {
        val original = AppCompatDelegate.getApplicationLocales()
        try {
            rule.runOnUiThread {
                AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("fr"))
            }
            rule.waitUntil(30000) { rule.activity.resources.configuration.locales[0].language == "fr" }

            val fallback = rule.activity.getString(R.string.english_content)
            val language = rule.activity.getString(R.string.quran_language)
            val search = rule.onNode(hasSetTextAction())
            search.performTextReplacement("Honesty at school")
            search.performImeAction()
            val activityResult = hasText("Honesty at school") and hasClickAction() and !hasSetTextAction()
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(activityResult)
            rule.onNode(activityResult).assert(hasText(fallback)).performClick()
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(fallback))
            rule.onNodeWithText(fallback).assertExists()

            val back = rule.activity.getString(R.string.back)
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(back))
            rule.onNodeWithText(back).performClick()
            search.performTextReplacement("14:40")
            search.performImeAction()
            val verse = hasText("14:40") and hasClickAction() and !hasSetTextAction()
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(verse)
            rule.onNode(verse).performClick()
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(language))
            rule.onNodeWithText(language).assertExists()
            rule.onNodeWithText(fallback).assertDoesNotExist()
        } finally {
            rule.runOnUiThread { AppCompatDelegate.setApplicationLocales(original) }
        }
    }

    @Test fun appHasNoSensitivePermissionsOrBackup() {
        val app=rule.activity.applicationInfo
        assertEquals(0,app.flags and android.content.pm.ApplicationInfo.FLAG_ALLOW_BACKUP)
        val info=rule.activity.packageManager.getPackageInfo(rule.activity.packageName,android.content.pm.PackageManager.GET_PERMISSIONS)
        assertTrue(info.requestedPermissions.orEmpty().all { it == rule.activity.packageName+".DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION" })
    }

    @Test fun progressSnapshotIsOwnedByTheAppAndOutsideSharedStorage() {
        val context = rule.activity.applicationContext
        val probe = File.createTempFile("sandbox-audit", ".json", context.filesDir)
        val snapshot = AtomicFile(probe).apply { delete() }
        try {
            val paths = GuideContentRepository(context.assets).paths
            val store = LearningProgressStore(context, snapshot, "sandbox-audit-legacy")
            val progress = LearningProgress(bookmarks = setOf("2:43"))
            assertTrue(store.save(progress, paths))
            assertEquals(progress, store.load(paths))
            assertEquals(context.filesDir.canonicalFile, snapshot.baseFile.canonicalFile.parentFile)
            val file = Os.stat(snapshot.baseFile.absolutePath)
            assertEquals(Process.myUid(), file.st_uid)
            assertEquals(0, file.st_mode and 0x7)
        } finally {
            snapshot.delete()
        }
    }

    @Test fun mergedManifestExposesOnlyLauncherAndProtectedProfileReceiver() {
        val manager = rule.activity.packageManager
        val flags = PackageManager.GET_ACTIVITIES or PackageManager.GET_SERVICES or
            PackageManager.GET_RECEIVERS or PackageManager.GET_PROVIDERS
        val app = manager.getPackageInfo(rule.activity.packageName, flags)
        assertEquals(listOf(MainActivity::class.java.name),
            app.activities.orEmpty().filter { it.exported }.map { it.name })
        assertTrue(app.services.orEmpty().none { it.exported })
        assertTrue(app.providers.orEmpty().none { it.exported })
        assertTrue(app.receivers.orEmpty().filter { it.exported }.all {
            it.name == "androidx.profileinstaller.ProfileInstallReceiver" &&
                it.permission == "android.permission.DUMP"
        })
    }

}
