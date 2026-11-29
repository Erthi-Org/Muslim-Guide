package org.erthi.guide

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.app.ActivityOptionsCompat
import androidx.core.util.AtomicFile
import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DocumentFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private class DocumentRegistry(private val context: Activity) : ActivityResultRegistry(), ActivityResultRegistryOwner {
        override val activityResultRegistry get() = this
        var selected: File? = null
        var action: String? = null

        override fun <I, O> onLaunch(
            requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?
        ) {
            val intent = contract.createIntent(context, input)
            action = intent.action
            val file = selected
            dispatchResult(requestCode, if (file != null) Activity.RESULT_OK else Activity.RESULT_CANCELED,
                file?.let { Intent().setData(Uri.fromFile(it)) })
        }
    }

    private fun text(id: Int): String = rule.activity.getString(id)

    private fun click(id: Int) {
        val button = hasText(text(id)) and hasClickAction()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(button)
        rule.onNode(button).performClick()
    }

    private fun await(id: Int) = rule.waitUntil(10000) {
        rule.onAllNodesWithText(text(id)).fetchSemanticsNodes().isNotEmpty()
    }

    @Test fun backupPickerCorruptionRestoreCancellationAndDeleteKeepDataPrivate() {
        val directory = Files.createTempDirectory(rule.activity.cacheDir.toPath(), "backup-ui").toFile()
        try {
            val app = rule.activity.application as Application
            val store = LearningProgressStore(app, AtomicFile(File(directory, "state.json")), "backup-ui-legacy")
            val guide = GuideModel(app, store)
            val original = LearningProgress(favorites = setOf("prayer"))
            val restored = LearningProgress(bookmarks = setOf("2:43"), positions = mapOf("prayer" to "prayer:read:2:43"))
            rule.runOnUiThread { check(guide.replaceProgress(original)) }
            val documents = DocumentRegistry(rule.activity)
            rule.setContent {
                MaterialTheme {
                    CompositionLocalProvider(LocalActivityResultRegistryOwner provides documents) {
                        LearningDataScreen(guide) {}
                    }
                }
            }
            val exported = File(directory, "export.json")
            documents.selected = exported
            click(R.string.backup_export)
            await(R.string.backup_exported)
            assertEquals(Intent.ACTION_CREATE_DOCUMENT, documents.action)
            assertEquals(original, readLearningBackup(exported.inputStream(), guide.content.paths))

            documents.selected = File(directory, "broken.json").apply { writeText("{") }
            click(R.string.backup_import)
            await(R.string.backup_error)
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, documents.action)
            rule.runOnIdle { assertEquals(original, guide.progress) }

            documents.selected = File(directory, "restore.json").apply { writeText(restored.toBackup()) }
            click(R.string.backup_import)
            await(R.string.backup_replace_confirm)
            rule.runOnIdle { assertEquals(original, guide.progress) }
            rule.onNode(isDialog()).assertExists()
            rule.onNode(hasText(text(R.string.backup_replace)) and hasClickAction()).performClick()
            await(R.string.backup_imported)
            rule.runOnIdle { assertEquals(restored, guide.progress) }
            captureGuideScreen("learning-data-synthetic")

            documents.selected = null
            click(R.string.backup_import)
            rule.runOnIdle { assertEquals(restored, guide.progress) }
            click(R.string.learning_delete)
            await(R.string.learning_delete_confirm)
            rule.onNode(hasText(text(R.string.back)) and hasClickAction() and hasAnyAncestor(isDialog())).performClick()
            rule.runOnIdle { assertEquals(restored, guide.progress) }
            click(R.string.learning_delete)
            rule.onNode(hasText(text(R.string.learning_delete)) and hasClickAction() and hasAnyAncestor(isDialog())).performClick()
            await(R.string.learning_deleted)
            assertEquals(LearningProgress(), store.load(guide.content.paths))
            assertEquals(original, readLearningBackup(exported.inputStream(), guide.content.paths))
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun packPickerInstallsUpdatesAndRemovesOnlyValidatedPackVersions() {
        val directory = Files.createTempDirectory(rule.activity.cacheDir.toPath(), "pack-ui").toFile()
        try {
            val first = contentPackFixture(version = 1)
            val second = contentPackFixture(version = 2)
            val store = ContentPackStore(File(directory, "installed"), fixturePackVerifier(first, second))
            val documents = DocumentRegistry(rule.activity)
            rule.setContent {
                MaterialTheme {
                    CompositionLocalProvider(LocalActivityResultRegistryOwner provides documents) {
                        ContentPacksScreen(store) {}
                    }
                }
            }
            documents.selected = File(directory, "first.zip").apply { writeBytes(first) }
            await(R.string.pack_empty)
            click(R.string.pack_import)
            await(R.string.pack_installed)
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, documents.action)
            assertEquals(1, store.installed().single().version)

            click(R.string.pack_import)
            await(R.string.pack_error)
            assertEquals(1, store.installed().single().version)
            documents.selected = File(directory, "second.zip").apply { writeBytes(second) }
            click(R.string.pack_import)
            await(R.string.pack_installed)
            assertEquals(2, store.installed().single().version)
            captureGuideScreen("content-pack-synthetic")

            click(R.string.pack_remove)
            rule.onNode(hasText(text(R.string.pack_remove)) and hasClickAction() and hasAnyAncestor(isDialog())).performClick()
            await(R.string.pack_removed)
            assertEquals(emptyList<ContentPack>(), store.installed())
        } finally {
            directory.deleteRecursively()
        }
    }
}
