package org.erthi.guide

import androidx.core.util.AtomicFile
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLearnerProfilesTest {
    @Test fun profileStorageIsIndependentAndDeletingOneErasesItsProgress() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val paths = GuideContentRepository(context.assets).paths
        val snapshot = AtomicFile(File(context.cacheDir, "synthetic-learner-profiles.json")).apply { delete() }
        try {
            val original = LocalLearnerProfiles(paths, snapshot)
            val child = original.create(LearnerLevel.Child)
            val adult = original.create(LearnerLevel.Adult)
            val childProgress = LearningProgress(favorites = setOf("prayer"), bookmarks = setOf("2:43"))
            val adultProgress = LearningProgress(goals = setOf("zakat"), positions = mapOf("zakat" to "zakat:0"))
            assertTrue(original.save(child.id, childProgress))
            assertTrue(original.save(adult.id, adultProgress))

            val reopened = LocalLearnerProfiles(paths, snapshot)
            assertEquals(listOf(child, adult), reopened.list())
            assertEquals(childProgress, reopened.progress(child.id))
            assertEquals(adultProgress, reopened.progress(adult.id))
            val exported = checkNotNull(reopened.exportProgress(child.id))
            assertTrue(reopened.save(child.id, LearningProgress()))
            assertTrue(reopened.restoreProgress(child.id, exported.byteInputStream()))
            assertEquals(childProgress, original.progress(child.id))
            assertEquals(adultProgress, reopened.progress(adult.id))
            val before = snapshot.baseFile.readBytes()
            val invalid = childProgress.copy(bookmarks = setOf("not-a-verse"))
            assertTrue(runCatching { reopened.save(child.id, invalid) }.isFailure)
            assertTrue(runCatching { reopened.restoreProgress(child.id, "invalid".byteInputStream()) }.isFailure)
            assertTrue(before.contentEquals(snapshot.baseFile.readBytes()))
            assertEquals(childProgress, reopened.progress(child.id))
            assertEquals(adultProgress, reopened.progress(adult.id))
            assertTrue(reopened.delete(child.id))
            assertFalse(reopened.save(child.id, childProgress))
            assertEquals(listOf(adult), original.list())
            assertNull(original.progress(child.id))
            assertNull(original.exportProgress(child.id))
            assertFalse(original.restoreProgress(child.id, exported.byteInputStream()))
            assertEquals(adultProgress, original.progress(adult.id))
            assertFalse(snapshot.baseFile.readText().contains(child.id.toString()))
        } finally {
            snapshot.delete()
        }
    }
}
