package org.erthi.guide

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import android.util.JsonReader
import android.util.JsonToken
import java.io.StringReader

internal data class LearningProgress(
    val favorites: Set<String> = emptySet(),
    val goals: Set<String> = emptySet(),
    val finishedGoals: Set<String> = emptySet(),
    val completedActivities: Set<String> = emptySet(),
    val completedReadings: Set<String> = emptySet(),
    val passedAssessments: Set<String> = emptySet(),
    val bookmarks: Set<String> = emptySet(),
    val positions: Map<String, String> = emptyMap()
) {
    fun toBackup(): String = JSONObject()
        .put("schema", 1)
        .put("favorites", JSONArray(favorites.sorted()))
        .put("goals", JSONArray(goals.sorted()))
        .put("finishedGoals", JSONArray(finishedGoals.sorted()))
        .put("completedActivities", JSONArray(completedActivities.sorted()))
        .put("completedReadings", JSONArray(completedReadings.sorted()))
        .put("passedAssessments", JSONArray(passedAssessments.sorted()))
        .put("bookmarks", JSONArray(bookmarks.sorted()))
        .put("positions", JSONObject(positions.toSortedMap()))
        .toString(2)

    companion object {
        fun fromBackup(text: String, paths: Map<String, List<LessonStep>>): LearningProgress {
            val fields = mutableMapOf<String, Set<String>>()
            val positions = mutableMapOf<String, String>()
            var hasSchema = false
            var hasPositions = false
            val steps = paths.values.flatten()
            val activities = steps.filterIsInstance<LessonStep.Activity>().map { it.id }.toSet()
            val readings = steps.filterIsInstance<LessonStep.Reading>()
            val allowed = mapOf(
                "favorites" to paths.keys,
                "goals" to paths.keys,
                "finishedGoals" to paths.keys,
                "completedActivities" to activities,
                "completedReadings" to readings.map { it.id }.toSet(),
                "passedAssessments" to steps.filterIsInstance<LessonStep.Assessment>().map { it.id }.toSet(),
                "bookmarks" to readings.flatMap { it.references }.toSet()
            )
            JsonReader(StringReader(text)).use { input ->
                input.beginObject()
                while (input.hasNext()) {
                    when (val key = input.nextName()) {
                        "schema" -> {
                            require(!hasSchema && input.peek() == JsonToken.NUMBER && input.nextString() == "1")
                            hasSchema = true
                        }
                        "positions" -> {
                            require(!hasPositions)
                            hasPositions = true
                            input.beginObject()
                            while (input.hasNext()) {
                                val moduleId = input.nextName()
                                require(moduleId !in positions && input.peek() == JsonToken.STRING)
                                val id = input.nextString()
                                require(paths[moduleId]?.any { it.id == id } == true)
                                positions[moduleId] = id
                            }
                            input.endObject()
                        }
                        else -> {
                            val ids = allowed.getValue(key)
                            require(key !in fields)
                            input.beginArray()
                            fields[key] = buildSet {
                                while (input.hasNext()) {
                                    require(input.peek() == JsonToken.STRING)
                                    val id = input.nextString()
                                    require(id in ids && add(id))
                                }
                            }
                            input.endArray()
                        }
                    }
                }
                input.endObject()
                require(hasSchema && hasPositions && input.peek() == JsonToken.END_DOCUMENT)
            }
            val goals = fields.getValue("goals")
            val finishedGoals = fields.getValue("finishedGoals")
            require(goals.containsAll(finishedGoals))
            return LearningProgress(
                favorites = fields.getValue("favorites"),
                goals = goals,
                finishedGoals = finishedGoals,
                completedActivities = fields.getValue("completedActivities"),
                completedReadings = fields.getValue("completedReadings"),
                passedAssessments = fields["passedAssessments"].orEmpty(),
                bookmarks = fields.getValue("bookmarks"),
                positions = positions
            )
        }
    }
}

internal class LearningProgressStore(private val preferences: SharedPreferences) {
    fun load(paths: Map<String, List<LessonStep>>): LearningProgress {
        val positions = paths.mapNotNull { (moduleId, path) ->
            val id = preferences.getString("lesson-position:$moduleId", null)
            if (id != null && path.any { it.id == id }) moduleId to id else null
        }.toMap()
        return LearningProgress(
            favorites = ids("favorites"),
            goals = ids("goals"),
            finishedGoals = ids("finished"),
            completedActivities = ids("completed-activities"),
            completedReadings = ids("read-steps"),
            passedAssessments = ids("passed-assessments"),
            bookmarks = ids("bookmarks"),
            positions = positions
        )
    }

    fun save(progress: LearningProgress, moduleIds: Set<String>): Boolean {
        val update = preferences.edit()
            .putStringSet("favorites", progress.favorites)
            .putStringSet("goals", progress.goals)
            .putStringSet("finished", progress.finishedGoals)
            .putStringSet("completed-activities", progress.completedActivities)
            .putStringSet("read-steps", progress.completedReadings)
            .putStringSet("passed-assessments", progress.passedAssessments)
            .putStringSet("bookmarks", progress.bookmarks)
        for (moduleId in moduleIds) {
            update.putString("lesson-position:$moduleId", progress.positions[moduleId])
        }
        return update.commit()
    }

    private fun ids(key: String): Set<String> = preferences.getStringSet(key, emptySet()).orEmpty().toSet()
}
