package org.erthi.guide

import android.content.res.AssetManager
import org.json.JSONObject

internal data class LearningActivity(val id: String, val title: String, val body: String)
internal data class QuranVerse(val reference: String, val text: String)

internal sealed interface LessonStep {
    val id: String

    data class Activity(override val id: String) : LessonStep
    data class Reading(override val id: String, val references: List<String>) : LessonStep
    data class Assessment(override val id: String, val prerequisites: Set<String>) : LessonStep
}

internal class GuideContentRepository(
    assets: AssetManager,
    private val lessons: LessonCatalog = AssetLessonCatalog(assets)
) {
    val paths: Map<String, List<LessonStep>> get() = lessons.paths
    private val activityData = assets.readJson("learning-activities.json")
    private val verses = assets.open("quran/dua-uthmani-1.1.txt").bufferedReader().useLines { lines ->
        lines.filter { it.firstOrNull()?.isDigit() == true }.associate { line ->
            val (surah, ayah, text) = line.split('|', limit = 3)
            val reference = "$surah:$ayah"
            reference to QuranVerse(reference, text)
        }
    }

    fun activities(moduleId: String, language: String): List<LearningActivity> {
        val entries = activityData.getJSONArray(moduleId)
        val offset = if (language == "ar") 0 else 2
        return List(entries.length()) { index ->
            val entry = entries.getJSONArray(index)
            // These identifiers are persisted by foundation builds.
            LearningActivity("$moduleId:$index", entry.getString(offset), entry.getString(offset + 1))
        }
    }

    fun verses(references: List<String>): List<QuranVerse> = references.map(verses::getValue)

    fun versesInModule(moduleId: String): List<QuranVerse> = verses(
        paths.getValue(moduleId).filterIsInstance<LessonStep.Reading>().flatMap { it.references }
    )

    fun assessment(id: String, language: String): AssessmentQuestion = lessons.assessment(id, language)

    fun assessmentLanguage(id: String, language: String): String = lessons.assessmentLanguage(id, language)
}

internal interface LessonCatalog {
    val paths: Map<String, List<LessonStep>>
    fun assessment(id: String, language: String): AssessmentQuestion
    fun assessmentLanguage(id: String, language: String): String
}

internal class AssetLessonCatalog(assets: AssetManager) : LessonCatalog {
    private val catalog = assets.readJson("lesson-paths.json").also { require(it.getInt("schema") == 1) }
    private val assessmentData = assets.readJson("lesson-assessments.json").let { catalog ->
        require(catalog.getInt("schema") == 1)
        val entries = catalog.getJSONArray("entries")
        List(entries.length(), entries::getJSONObject).associateBy { it.getString("id") }
    }
    override val paths = catalog.getJSONObject("modules").let { modules ->
        modules.keys().asSequence().associateWith { moduleId ->
            val steps = modules.getJSONArray(moduleId)
            List(steps.length()) { index ->
                val step = steps.getJSONObject(index)
                val id = step.getString("id")
                when (val type = step.getString("type")) {
                    "activity" -> LessonStep.Activity(id)
                    "reading" -> {
                        val references = step.getJSONArray("references")
                        LessonStep.Reading(id, List(references.length(), references::getString))
                    }
                    "assessment" -> {
                        val prerequisites = step.getJSONArray("prerequisites")
                        LessonStep.Assessment(id, List(prerequisites.length(), prerequisites::getString).toSet())
                    }
                    else -> error("Unknown lesson step type: $type")
                }
            }
        }
    }

    override fun assessment(id: String, language: String): AssessmentQuestion {
        val entry = assessmentData.getValue(id)
        require(listOf("scholarlyReview", "languageReview", "rightsReview").all {
            entry.getString(it) == "approved"
        })
        require(listOf("source", "license", "reviewReference").all { entry.getString(it).isNotBlank() })
        val copy = entry.getJSONObject("content").let { it.optJSONObject(language) ?: it.getJSONObject("en") }
        val labels = copy.getJSONObject("options")
        val answers = entry.getJSONArray("correctAnswers")
        val matching = copy.optJSONArray("matchingPrompts")
        return AssessmentQuestion(
            id = id,
            type = AssessmentType.valueOf(entry.getString("type")),
            prompt = copy.getString("prompt"),
            options = labels.keys().asSequence().map { AnswerOption(it, labels.getString(it)) }.sortedBy { it.id }.toList(),
            matchingPrompts = matching?.let { List(it.length(), it::getString) }.orEmpty(),
            correctAnswers = List(answers.length(), answers::getString),
            source = entry.getString("source"),
            feedback = copy.optJSONObject("feedback")?.let {
                AssessmentFeedback(it.getString("correct"), it.getString("incorrect"))
            }
        )
    }

    override fun assessmentLanguage(id: String, language: String): String =
        if (assessmentData.getValue(id).getJSONObject("content").has(language)) language else "en"
}

private fun AssetManager.readJson(path: String): JSONObject =
    open(path).bufferedReader().use { JSONObject(it.readText()) }
