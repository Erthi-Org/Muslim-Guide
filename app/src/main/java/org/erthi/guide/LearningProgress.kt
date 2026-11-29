package org.erthi.guide

import android.content.Context
import androidx.core.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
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

internal const val MAX_BACKUP_BYTES = 32 * 1024

internal fun readLearningBackup(input: java.io.InputStream, paths: Map<String, List<LessonStep>>): LearningProgress =
    input.use { LearningProgress.fromBackup(it.readBounded(MAX_BACKUP_BYTES).decodeToString(throwOnInvalidSequence = true), paths) }

internal class LearningProgressStore(
    private val context: Context,
    private val file: AtomicFile = AtomicFile(File(context.filesDir, "learning-progress-v1.json")),
    private val legacyName: String = "guide-learning-v1"
) {
    fun load(paths: Map<String, List<LessonStep>>): LearningProgress = synchronized(diskLock) {
        readSnapshot(paths) ?: loadLegacy(paths)
    }

    fun save(progress: LearningProgress, paths: Map<String, List<LessonStep>>): Boolean = synchronized(diskLock) {
        try {
            // Preserve the old state on disk before dropping the legacy copy.
            val legacy = loadLegacy(paths)
            if (legacy != LearningProgress() && readSnapshot(paths) == null) {
                writeSnapshot(legacy, paths)
            }
            if (!context.deleteSharedPreferences(legacyName)) return@synchronized false
            writeSnapshot(progress, paths)
            true
        } catch (_: IOException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        } catch (_: NoSuchElementException) {
            false
        }
    }

    private fun readSnapshot(paths: Map<String, List<LessonStep>>): LearningProgress? {
        val input = try {
            file.openRead()
        } catch (error: FileNotFoundException) {
            if (file.baseFile.exists()) throw error
            return null
        }
        return try {
            readLearningBackup(input, paths)
        } catch (error: RuntimeException) {
            throw IOException("Invalid private learning snapshot", error)
        }
    }

    private fun writeSnapshot(progress: LearningProgress, paths: Map<String, List<LessonStep>>) {
        val document = progress.toBackup()
        val bytes = document.encodeToByteArray()
        if (bytes.size > MAX_BACKUP_BYTES) throw IOException("Learning snapshot exceeds the supported size")
        if (LearningProgress.fromBackup(document, paths) != progress) throw IOException("Invalid learning snapshot")
        file.writeSnapshot(bytes)
        if (readSnapshot(paths) != progress) throw IOException("Learning snapshot was not committed")
    }

    private fun loadLegacy(paths: Map<String, List<LessonStep>>): LearningProgress {
        val preferences = context.getSharedPreferences(legacyName, Context.MODE_PRIVATE)
        fun ids(key: String) = preferences.getStringSet(key, emptySet()).orEmpty().toSet()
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

    companion object {
        private val diskLock = Any()
    }
}
