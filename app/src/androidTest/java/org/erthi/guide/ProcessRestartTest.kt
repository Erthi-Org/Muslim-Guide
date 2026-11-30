package org.erthi.guide

import android.app.Application
import androidx.core.util.AtomicFile
import java.io.File
import java.util.concurrent.CountDownLatch
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Each phase runs in a separate instrumentation invocation on a disposable emulator. */
class ProcessRestartTest {
    @Test fun persistAcrossRestart() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val phase = InstrumentationRegistry.getArguments().getString("restartPhase")
        val app = instrumentation.targetContext.applicationContext as Application
        if (phase == "assessment-seed" || phase == "assessment-verify") {
            val assessment = LessonStep.Assessment("prayer:quiz:fixture-restart", emptySet())
            val paths = GuideContentRepository(app.assets).paths.toMutableMap().apply {
                this["prayer"] = getValue("prayer") + assessment
            }
            val snapshot = AtomicFile(File(app.cacheDir, "synthetic-assessment-restart.json"))
            val store = LearningProgressStore(app, snapshot, "synthetic-assessment-legacy")
            val expected = LearningProgress(
                positions = mapOf("prayer" to assessment.id),
                assessmentAttempts = mapOf(assessment.id to AssessmentAttempt(listOf("red", "")))
            )
            if (phase == "assessment-seed") {
                snapshot.delete()
                assertTrue(store.save(expected, paths))
            } else {
                try {
                    assertEquals(expected, store.load(paths))
                    assertTrue(store.load(paths).passedAssessments.isEmpty())
                } finally {
                    snapshot.delete()
                }
            }
            return
        }
        val base = File(app.filesDir, "learning-progress-v1.json")
        val marker = File(app.filesDir, "progress-write-staged")
        val packDirectory = File(app.cacheDir, "interrupted-pack-test")
        val firstPack = contentPackFixture(1)
        val packStore = ContentPackStore(packDirectory, fixturePackVerifier(firstPack, contentPackFixture(2)))
        when (phase) {
            "seed" -> {
                app.deleteSharedPreferences("guide-learning-v1")
                AtomicFile(base).delete()
                marker.delete()
                packDirectory.deleteRecursively()
                packStore.install(firstPack)
                instrumentation.runOnMainSync {
                    GuideModel(app).apply {
                        favorite("prayer")
                        goal("fasting")
                        toggleFinished("fasting")
                        toggleActivity("prayer:0")
                        val reading = content.paths.getValue("prayer").filterIsInstance<LessonStep.Reading>().single()
                        saveLessonPosition("prayer", reading)
                        toggleReading(reading)
                        toggleBookmark("2:43")
                    }
                }
            }
            "interrupt" -> {
                val file = AtomicFile(base)
                file.startWrite().use { output ->
                    output.write("{".encodeToByteArray())
                    output.fd.sync()
                }
                AtomicFile(File(packDirectory, "course-fixture.zip")).startWrite().use { output ->
                    output.write(byteArrayOf(0))
                    output.fd.sync()
                }
                marker.writeText("pending")
                check(!CountDownLatch(1).await(45, java.util.concurrent.TimeUnit.SECONDS))
                error("The shell did not stop the app during the write")
            }
            "verify", "upgrade" -> {
                val model = GuideModel(app)
                assertEquals(setOf("prayer"), model.favorites)
                assertEquals(setOf("fasting"), model.goals)
                assertEquals(setOf("fasting"), model.finished)
                assertEquals(setOf("prayer:0"), model.completedActivities)
                assertEquals("prayer:read:2:43", model.lessonPosition("prayer"))
                assertEquals(setOf("prayer:read:2:43"), model.readSteps)
                if (phase == "upgrade") {
                    val appearance = AppearanceModel(app)
                    assertEquals("dark", appearance.appearance)
                    assertTrue(appearance.contrast)
                    assertTrue(model.replaceProgress(model.progress.copy(bookmarks = setOf("2:43"))))
                    assertTrue(app.getSharedPreferences("guide-learning-v1", 0).all.isEmpty())
                    assertEquals(model.progress, GuideModel(app).progress)
                }
                assertEquals(setOf("2:43"), model.progress.bookmarks)
                if (marker.exists()) {
                    assertEquals(1, packStore.installed().single().version)
                    assertTrue(!File(packDirectory, "course-fixture.zip.new").exists())
                }
            }
            else -> error("Missing restart phase")
        }
    }
}
