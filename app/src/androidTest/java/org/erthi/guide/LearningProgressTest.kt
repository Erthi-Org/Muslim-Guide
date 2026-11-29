package org.erthi.guide

import android.app.Application
import android.system.ErrnoException
import android.system.OsConstants
import androidx.core.util.AtomicFile
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import org.junit.Assert.assertFalse
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LearningProgressTest {
    private val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
    private val paths = GuideContentRepository(app.assets).paths

    @Test fun backupRoundTripsCursorReadingAndIndependentGoals() {
        val progress = LearningProgress(
            favorites = setOf("prayer"),
            goals = setOf("fasting"),
            finishedGoals = setOf("fasting"),
            completedActivities = setOf("prayer:0"),
            completedReadings = setOf("prayer:read:2:43"),
            bookmarks = setOf("2:43"),
            positions = mapOf("prayer" to "prayer:read:2:43")
        )
        assertEquals(progress, LearningProgress.fromBackup(progress.toBackup(), paths))
        val older = org.json.JSONObject(progress.toBackup()).apply { remove("passedAssessments") }
        assertEquals(progress, LearningProgress.fromBackup(older.toString(), paths))
    }

    @Test fun rejectsUnknownVersionsForeignIdsDuplicatesAndTrailingInput() {
        val valid = LearningProgress(favorites = setOf("prayer")).toBackup()
        for (invalid in listOf(
            valid.replace("\"schema\": 1", "\"schema\": 2"),
            valid.replace("\"prayer\"", "\"unknown\""),
            valid.replace("\"prayer\"", "\"prayer\", \"prayer\""),
            "$valid{}",
            LearningProgress(finishedGoals = setOf("fasting")).toBackup(),
            LearningProgress(positions = mapOf("prayer" to "fasting:0")).toBackup()
        )) {
            assertTrue(runCatching { LearningProgress.fromBackup(invalid, paths) }.isFailure)
        }
    }

    @Test fun storeReadsFoundationKeysAndClearsTheLearningSnapshot() {
        val preferences = app.getSharedPreferences("progress-store-test", 0)
        assertTrue(preferences.edit().clear()
            .putStringSet("favorites", setOf("prayer"))
            .putStringSet("completed-activities", setOf("prayer:0")).commit())
        val snapshot = AtomicFile(File(app.cacheDir, "progress-store-test.json")).apply { delete() }
        val store = LearningProgressStore(app, snapshot, "progress-store-test")
        val original = LearningProgress(favorites = setOf("prayer"), completedActivities = setOf("prayer:0"))
        assertEquals(original, store.load(paths))
        assertTrue(store.save(original.copy(bookmarks = setOf("2:43")), paths))
        assertTrue(app.getSharedPreferences("progress-store-test", 0).all.isEmpty())
        assertTrue(store.save(LearningProgress(), paths))
        assertEquals(LearningProgress(), store.load(paths))
        snapshot.delete()
    }

    @Test fun failedDiskWriteLeavesLastCommittedProgressAndCanBeRetried() {
        val base = File(app.cacheDir, "progress-failure-test.json")
        val storage = AtomicFile(base).apply { delete() }
        val store = LearningProgressStore(app, storage, "progress-failure-legacy")
        val original = LearningProgress(favorites = setOf("prayer"))
        val replacement = LearningProgress(bookmarks = setOf("2:43"))
        assertTrue(store.save(original, paths))
        val staging = File("${base.path}.new")
        assertTrue(staging.mkdir())
        File(staging, "occupied").writeText("fixture")
        try {
            val model = GuideModel(app, store)
            assertFalse(model.replaceProgress(replacement))
            assertTrue(model.saveError)
            assertEquals(original, model.progress)
            assertEquals(original, store.load(paths))
        } finally {
            staging.deleteRecursively()
        }
        assertTrue(store.save(replacement, paths))
        assertEquals(replacement, store.load(paths))
        storage.delete()
    }

    @Test fun oversizedValidSnapshotLeavesLastCommittedProgress() {
        val snapshot = AtomicFile(File(app.cacheDir, "oversized-progress-test.json")).apply { delete() }
        val store = LearningProgressStore(app, snapshot, "oversized-progress-legacy")
        val assessments = (1..40).map { index ->
            LessonStep.Assessment("prayer:quiz:fixture-$index-${"a".repeat(1024)}", emptySet())
        }
        val testPaths = paths + ("prayer" to (paths.getValue("prayer") + assessments))
        val original = LearningProgress(favorites = setOf("prayer"))
        val replacement = original.copy(passedAssessments = assessments.map { it.id }.toSet())
        assertTrue(replacement.toBackup().encodeToByteArray().size > MAX_BACKUP_BYTES)
        assertEquals(replacement, LearningProgress.fromBackup(replacement.toBackup(), testPaths))
        try {
            assertTrue(store.save(original, testPaths))
            assertFalse(store.save(replacement, testPaths))
            assertEquals(original, store.load(testPaths))
        } finally {
            snapshot.delete()
        }
    }

    @Test fun noSpaceAfterPartialWriteRollsBackAndAllowsRetry() {
        val base = File.createTempFile("progress-no-space", ".json", app.cacheDir)
        var injectNoSpace = false
        val snapshot = object : AtomicFile(base) {
            override fun startWrite(): FileOutputStream {
                val staged = super.startWrite()
                if (!injectNoSpace) return staged
                return object : FileOutputStream(staged.fd) {
                    override fun write(bytes: ByteArray) {
                        staged.write(bytes, 0, bytes.size / 2)
                        throw IOException(ErrnoException("write", OsConstants.ENOSPC))
                    }

                    override fun close() = staged.close()
                }
            }
        }
        snapshot.delete()
        val store = LearningProgressStore(app, snapshot, "no-space-progress-legacy")
        val previous = LearningProgress(favorites = setOf("prayer"))
        val replacement = LearningProgress(bookmarks = setOf("2:43"))
        try {
            assertTrue(store.save(previous, paths))
            val committed = snapshot.readFully()
            injectNoSpace = true
            assertFalse(store.save(replacement, paths))
            assertTrue(committed.contentEquals(snapshot.readFully()))
            assertFalse(File("${base.path}.new").exists())
            injectNoSpace = false
            assertTrue(store.save(replacement, paths))
            assertEquals(replacement, store.load(paths))
        } finally {
            snapshot.delete()
        }
    }

    @Test fun confirmedEmptyReplacementClearsUnreadablePrivateSnapshot() {
        val snapshot = AtomicFile(File(app.cacheDir, "unreadable-progress-test.json")).apply { delete() }
        snapshot.writeSnapshot("{".encodeToByteArray())
        val store = LearningProgressStore(app, snapshot, "unreadable-progress-legacy")
        val model = GuideModel(app, store)
        assertTrue(model.saveError)
        model.dismissSaveError()
        assertTrue(model.replaceProgress(LearningProgress()))
        assertEquals(LearningProgress(), store.load(paths))
        snapshot.delete()
    }

    @Test fun importRejectsOversizedInvalidUtf8AndTruncatedDocuments() {
        for (bytes in listOf(
            ByteArray(MAX_BACKUP_BYTES + 1),
            byteArrayOf(0xc3.toByte(), 0x28),
            LearningProgress().toBackup().dropLast(1).encodeToByteArray()
        )) {
            assertTrue(runCatching { readLearningBackup(bytes.inputStream(), paths) }.isFailure)
        }
        val text = LearningProgress().toBackup()
        val atLimit = (text + " ".repeat(MAX_BACKUP_BYTES - text.length)).encodeToByteArray()
        assertEquals(LearningProgress(), readLearningBackup(atLimit.inputStream(), paths))
    }

    @Test fun syntheticAssessmentSelectionAndSubmissionSurviveStorageAndBackup() {
        val assessment = LessonStep.Assessment("prayer:fixture-quiz", emptySet())
        val testPaths = paths + ("prayer" to (paths.getValue("prayer") + assessment))
        val snapshot = AtomicFile(File(app.cacheDir, "progress-quiz-test.json")).apply { delete() }
        val store = LearningProgressStore(app, snapshot, "progress-quiz-test")
        val position = mapOf("prayer" to assessment.id)
        val partial = LearningProgress(positions = position,
            assessmentAttempts = mapOf(assessment.id to AssessmentAttempt(listOf("red", ""))))
        val submitted = partial.copy(
            passedAssessments = setOf(assessment.id),
            assessmentAttempts = mapOf(assessment.id to AssessmentAttempt(listOf("red", "blue"), submitted = true))
        )
        try {
            for (progress in listOf(partial, submitted)) {
                assertTrue(store.save(progress, testPaths))
                val reopened = LearningProgressStore(app, snapshot, "progress-quiz-test")
                assertEquals(progress, reopened.load(testPaths))
                assertEquals(progress, readLearningBackup(progress.toBackup().byteInputStream(), testPaths))
            }
            for (invalid in listOf(
                AssessmentAttempt(listOf("red", "red")),
                AssessmentAttempt(listOf("red", ""), submitted = true),
                AssessmentAttempt(List(MAX_ASSESSMENT_OPTIONS + 1) { "choice-$it" })
            )) {
                assertFalse(store.save(partial.copy(assessmentAttempts = mapOf(assessment.id to invalid)), testPaths))
            }
            assertEquals(submitted, store.load(testPaths))
        } finally {
            snapshot.delete()
        }
    }
}
