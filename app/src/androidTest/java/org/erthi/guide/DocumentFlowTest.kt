package org.erthi.guide

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.ResultReceiver
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.core.app.ActivityOptionsCompat
import androidx.core.util.AtomicFile
import java.io.File
import java.nio.file.Files
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class DocumentFlowTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()

    private class DocumentRegistry(private val context: Activity) : ActivityResultRegistry(), ActivityResultRegistryOwner {
        override val activityResultRegistry get() = this
        var selected: File? = null
        var selectedUri: Uri? = null
        var action: String? = null
            private set
        var launches = 0
            private set

        override fun <I, O> onLaunch(
            requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?
        ) {
            val intent = contract.createIntent(context, input)
            action = intent.action
            launches++
            val uri = selectedUri ?: selected?.let(Uri::fromFile)
            dispatchResult(requestCode, if (uri != null) Activity.RESULT_OK else Activity.RESULT_CANCELED,
                uri?.let { Intent().setData(it) })
        }
    }

    private fun changeReadGrant(fixture: BackupFixture, revoke: Boolean = false) {
        val acknowledged = CountDownLatch(1)
        val reply = object : ResultReceiver(null) {
            override fun onReceiveResult(resultCode: Int, resultData: Bundle?) {
                if (resultCode == Activity.RESULT_OK) acknowledged.countDown()
            }
        }
        val host = rule.activity
        host.startActivity(Intent().setClassName("${host.packageName}.test", BackupFixtureGrantActivity::class.java.name)
            .putExtra("fixture", fixture.name).putExtra("revoke", revoke).putExtra("reply", reply))
        assertTrue("Provider grant callback for $fixture", acknowledged.await(20, TimeUnit.SECONDS))
        rule.waitForIdle()
    }

    @Test fun documentProviderGrantsAndBrokenTransfersPreserveTheCommittedBackup() {
        val file = AtomicFile(File.createTempFile("provider-backup", ".json", rule.activity.cacheDir))
        file.delete()
        val app = rule.activity.application as Application
        val store = LearningProgressStore(app, file, "provider-backup-legacy")
        val guide = GuideModel(app, store)
        val previous = LearningProgress(favorites = setOf("prayer"))
        val documents = DocumentRegistry(rule.activity)
        try {
            rule.runOnUiThread { check(guide.replaceProgress(previous)) }
            rule.setContent {
                MaterialTheme {
                    CompositionLocalProvider(LocalActivityResultRegistryOwner provides documents) {
                        LearningDataScreen(guide) {}
                    }
                }
            }
            val committed = file.readFully()
            fun choose(fixture: BackupFixture) {
                val expectedLaunch = rule.runOnIdle {
                    documents.selectedUri = fixture.uri
                    documents.launches + 1
                }
                click(R.string.backup_import)
                rule.runOnIdle {
                    assertEquals(Intent.ACTION_OPEN_DOCUMENT, documents.action)
                    assertEquals(expectedLaunch, documents.launches)
                }
            }
            fun assertPreserved() {
                await(R.string.backup_error)
                rule.onNode(isDialog()).assertDoesNotExist()
                rule.runOnIdle { assertEquals(previous, guide.progress) }
                assertTrue(committed.contentEquals(file.readFully()))
            }
            changeReadGrant(BackupFixture.Valid)
            val resolver = rule.activity.contentResolver
            resolver.openInputStream(BackupFixture.Valid.uri)!!.use { assertTrue(it.read() >= 0) }
            changeReadGrant(BackupFixture.Valid, revoke = true)
            assertThrows(SecurityException::class.java) { resolver.openInputStream(BackupFixture.Valid.uri)?.close() }
            choose(BackupFixture.Valid)
            assertPreserved()

            for (fixture in BackupFixture.entries - setOf(BackupFixture.Valid, BackupFixture.Export)) {
                changeReadGrant(fixture)
                choose(fixture)
                assertPreserved()
                if (fixture == BackupFixture.Interrupted) {
                    assertThrows(SecurityException::class.java) { resolver.openInputStream(fixture.uri)?.close() }
                }
                changeReadGrant(fixture, revoke = true)
            }

            changeReadGrant(BackupFixture.Valid)
            choose(BackupFixture.Valid)
            await(R.string.backup_replace_confirm)
            assertTrue(committed.contentEquals(file.readFully()))
            rule.onNode(hasText(text(R.string.backup_replace)) and hasClickAction()).performClick()
            await(R.string.backup_imported)
            assertEquals(setOf("2:43"), store.load(guide.content.paths).bookmarks)
            captureGuideScreen("provider-restore-synthetic", rule.activity.resources.configuration)
            changeReadGrant(BackupFixture.Valid, revoke = true)

            val export = BackupFixture.Export
            changeReadGrant(export)
            try {
                rule.runOnIdle { documents.selectedUri = export.uri }
                click(R.string.backup_export)
                await(R.string.backup_exported)
                rule.runOnIdle { assertEquals(Intent.ACTION_CREATE_DOCUMENT, documents.action) }
                val exported = readLearningBackup(requireNotNull(resolver.openInputStream(export.uri)), guide.content.paths)
                assertEquals(store.load(guide.content.paths), exported)
                captureGuideScreen("provider-export-synthetic", rule.activity.resources.configuration)
            } finally {
                changeReadGrant(export, revoke = true)
            }
            assertThrows(SecurityException::class.java) { resolver.openOutputStream(export.uri)?.close() }
        } finally {
            file.delete()
        }
    }

    private fun text(id: Int): String = rule.activity.getString(id)

    private fun click(id: Int) {
        val button = hasText(text(id)) and hasClickAction()
        rule.onNode(hasScrollToIndexAction()).performScrollToNode(button)
        rule.onNode(button).performClick()
    }

    private fun await(id: Int) {
        val message = text(id)
        try {
            rule.waitUntil(10000) {
                rule.onAllNodesWithText(message).fetchSemanticsNodes().isNotEmpty()
            }
        } catch (error: ComposeTimeoutException) {
            throw AssertionError("Missing document status: $message", error)
        }
    }

    private fun pickPack(documents: DocumentRegistry, file: File?) {
        val expectedLaunches = rule.runOnIdle {
            documents.selected = file
            documents.launches + 1
        }
        click(R.string.pack_import)
        rule.runOnIdle {
            assertEquals(Intent.ACTION_OPEN_DOCUMENT, documents.action)
            assertEquals(expectedLaunches, documents.launches)
        }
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

            documents.selected = File(directory, "unavailable.json")
            click(R.string.backup_import)
            await(R.string.backup_error)
            rule.runOnIdle { assertEquals(original, guide.progress) }
            assertEquals(original, store.load(guide.content.paths))

            documents.selected = File(directory, "restore.json").apply { writeText(restored.toBackup()) }
            click(R.string.backup_import)
            await(R.string.backup_replace_confirm)
            rule.runOnIdle { assertEquals(original, guide.progress) }
            rule.onNode(isDialog()).assertExists()
            rule.onNode(hasText(text(R.string.backup_replace)) and hasClickAction()).performClick()
            await(R.string.backup_imported)
            rule.runOnIdle { assertEquals(restored, guide.progress) }
            captureGuideScreen("learning-data-synthetic", rule.activity.resources.configuration)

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
            val firstFile = File(directory, "first.zip").apply { writeBytes(first) }
            val secondFile = File(directory, "second.zip").apply { writeBytes(second) }
            val emptyMessage = hasText(text(R.string.pack_empty))
            val importButton = hasText(text(R.string.pack_import)) and hasClickAction()
            val packList = rule.onNode(hasScrollToIndexAction())
            packList.performScrollToNode(importButton)
            rule.waitUntil(10000) {
                rule.onAllNodes(importButton and isEnabled()).fetchSemanticsNodes().isNotEmpty()
            }
            packList.performScrollToNode(emptyMessage)
            rule.onNode(emptyMessage).assertIsDisplayed()
            pickPack(documents, firstFile)
            await(R.string.pack_installed)
            assertEquals(1, store.installed().single().version)
            val language = rule.activity.getString(R.string.pack_version, 1, "en")
            rule.onNode(hasScrollToIndexAction()).performScrollToNode(hasText(language))
            rule.onNodeWithText(language).assertExists()

            pickPack(documents, null)
            rule.onNodeWithText(text(R.string.pack_error)).assertDoesNotExist()
            assertEquals(1, store.installed().single().version)

            pickPack(documents, firstFile)
            await(R.string.pack_error)
            rule.onNodeWithText(text(R.string.pack_error))
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.LiveRegion, LiveRegionMode.Polite))
            assertEquals(1, store.installed().single().version)

            pickPack(documents, secondFile)
            await(R.string.pack_installed)
            assertEquals(2, store.installed().single().version)
            captureGuideScreen("content-pack-synthetic", rule.activity.resources.configuration)

            click(R.string.pack_remove)
            rule.onNode(hasText(text(R.string.pack_remove)) and hasClickAction() and hasAnyAncestor(isDialog())).performClick()
            rule.onNode(hasScrollToIndexAction()).performScrollToIndex(0)
            await(R.string.pack_removed)
            assertEquals(emptyList<ContentPack>(), store.installed())
        } finally {
            directory.deleteRecursively()
        }
    }
}
