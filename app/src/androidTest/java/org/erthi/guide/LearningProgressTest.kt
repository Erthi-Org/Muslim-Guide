package org.erthi.guide

import android.app.Application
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
        val store = LearningProgressStore(preferences)
        assertEquals(LearningProgress(favorites = setOf("prayer"), completedActivities = setOf("prayer:0")),
            store.load(paths))
        assertTrue(store.save(LearningProgress(), paths.keys))
        assertEquals(LearningProgress(), store.load(paths))
    }
}
