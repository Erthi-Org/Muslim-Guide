package org.erthi.guide

import android.content.res.AssetManager
import org.json.JSONObject

internal data class LearningActivity(val id: String, val title: String, val body: String)
internal data class QuranVerse(val reference: String, val text: String)

internal sealed interface LessonStep {
    val id: String

    data class Activity(override val id: String) : LessonStep
    data class Reading(override val id: String, val references: List<String>) : LessonStep
}

internal class GuideContentRepository(assets: AssetManager) {
    private val activityData = assets.readJson("learning-activities.json")
    private val catalog = assets.readJson("lesson-paths.json")
    val paths = catalog.getJSONObject("modules").let { modules ->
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
                    else -> error("Unknown lesson step type: $type")
                }
            }
        }
    }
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
}

private fun AssetManager.readJson(path: String): JSONObject =
    open(path).bufferedReader().use { JSONObject(it.readText()) }
