package org.erthi.guide

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel

class GuideModel internal constructor(
    app: Application,
    private val store: LearningProgressStore,
    internal val content: GuideContentRepository = GuideContentRepository(app.assets)
) : AndroidViewModel(app) {
    constructor(app: Application) : this(app, LearningProgressStore(app))

    internal var saveError by mutableStateOf(false)
        private set
    private var loadedSuccessfully = true
    internal var progress by mutableStateOf(
        try {
            store.load(content.paths)
        } catch (_: java.io.IOException) {
            loadedSuccessfully = false
            saveError = true
            LearningProgress()
        }
    )
        private set
    val favorites: Set<String> get() = progress.favorites
    val goals: Set<String> get() = progress.goals
    val finished: Set<String> get() = progress.finishedGoals
    val completedActivities: Set<String> get() = progress.completedActivities
    internal val readSteps: Set<String> get() = progress.completedReadings

    internal fun replaceProgress(updated: LearningProgress): Boolean {
        if (updated == progress && loadedSuccessfully) return true
        saveError = !store.save(updated, content.paths)
        if (!saveError) {
            progress = updated
            loadedSuccessfully = true
        }
        return !saveError
    }

    internal fun dismissSaveError() { saveError = false }

    internal fun lessonPosition(moduleId: String): String? = progress.positions[moduleId]

    internal fun saveLessonPosition(moduleId: String, step: LessonStep) {
        replaceProgress(progress.copy(positions = progress.positions + (moduleId to step.id)))
    }

    internal fun toggleReading(step: LessonStep.Reading) {
        replaceProgress(progress.copy(completedReadings = readSteps.toggled(step.id)))
    }

    internal fun toggleBookmark(reference: String) {
        replaceProgress(progress.copy(bookmarks = progress.bookmarks.toggled(reference)))
    }

    internal fun saveAssessmentAttempt(question: AssessmentQuestion, attempt: AssessmentAttempt) {
        require(question.accepts(attempt))
        val attempts = if (attempt.answers.any(String::isNotEmpty)) {
            progress.assessmentAttempts + (question.id to attempt)
        } else {
            progress.assessmentAttempts - question.id
        }
        val passed = if (attempt.submitted && question.isCorrect(attempt.answers)) {
            progress.passedAssessments + question.id
        } else {
            progress.passedAssessments
        }
        replaceProgress(progress.copy(assessmentAttempts = attempts, passedAssessments = passed))
    }

    internal fun isCompleted(step: LessonStep): Boolean = when (step) {
        is LessonStep.Activity -> step.id in completedActivities
        is LessonStep.Reading -> step.id in readSteps
        is LessonStep.Assessment -> step.id in progress.passedAssessments
    }

    fun toggleActivity(id: String) {
        replaceProgress(progress.copy(completedActivities = completedActivities.toggled(id)))
    }

    fun toggleFinished(id: String) {
        if (id in goals) replaceProgress(progress.copy(finishedGoals = finished.toggled(id)))
    }

    fun favorite(id: String) {
        if (id in content.paths) replaceProgress(progress.copy(favorites = favorites.toggled(id)))
    }

    fun goal(id: String) {
        if (id in content.paths) replaceProgress(progress.copy(goals = goals + id))
    }
}

private fun Set<String>.toggled(id: String): Set<String> = if (id in this) this - id else this + id
