package org.erthi.guide

import android.content.Context
import androidx.core.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.io.InputStream
import java.util.UUID
import org.json.JSONArray
import org.json.JSONObject

internal enum class LearnerLevel { Child, Youth, Adult, Beginner }

internal data class LocalLearnerProfile(val id: UUID, val level: LearnerLevel)

private data class ProfileRecord(val profile: LocalLearnerProfile, val progress: LearningProgress)

/** Private, optional learning snapshots. There is no user-facing profile selector. */
internal class LocalLearnerProfiles(
    private val paths: Map<String, List<LessonStep>>,
    private val snapshot: AtomicFile
) {
    constructor(context: Context, paths: Map<String, List<LessonStep>>) :
        this(paths, AtomicFile(File(context.noBackupFilesDir, "learner-profiles-v1.json")))

    fun list(): List<LocalLearnerProfile> = synchronized(lock) {
        read().map { it.profile }
    }

    fun create(level: LearnerLevel): LocalLearnerProfile = synchronized(lock) {
        val records = read()
        check(records.size < MAX_PROFILES)
        val profile = LocalLearnerProfile(UUID.randomUUID(), level)
        write(records + ProfileRecord(profile, LearningProgress()))
        profile
    }

    fun progress(id: UUID): LearningProgress? = synchronized(lock) {
        read().firstOrNull { it.profile.id == id }?.progress
    }

    fun save(id: UUID, progress: LearningProgress): Boolean = synchronized(lock) {
        val records = read().toMutableList()
        val index = records.indexOfFirst { it.profile.id == id }
        if (index < 0) return@synchronized false
        val updated = records[index].copy(progress = progress)
        records[index] = updated
        write(records)
        true
    }

    fun exportProgress(id: UUID): String? = progress(id)?.toBackup()

    fun restoreProgress(id: UUID, input: InputStream): Boolean =
        save(id, readLearningBackup(input, paths))

    fun delete(id: UUID): Boolean = synchronized(lock) {
        val records = read()
        val remaining = records.filterNot { it.profile.id == id }
        if (remaining.size == records.size) return@synchronized false
        write(remaining)
        true
    }

    private fun read(): List<ProfileRecord> {
        val input = try {
            snapshot.openRead()
        } catch (error: FileNotFoundException) {
            if (snapshot.baseFile.exists()) throw error
            return emptyList()
        }
        val bytes = input.use { it.readBounded(MAX_CATALOG_BYTES) }
        val document = JSONObject(bytes.decodeToString(throwOnInvalidSequence = true))
        require(document.getInt("schema") == 1)
        val entries = document.getJSONArray("profiles")
        require(entries.length() <= MAX_PROFILES)
        val ids = mutableSetOf<UUID>()
        return List(entries.length()) { index ->
            val entry = entries.getJSONObject(index)
            val id = UUID.fromString(entry.getString("id"))
            require(ids.add(id))
            val level = LearnerLevel.valueOf(entry.getString("level"))
            val progress = readLearningBackup(entry.getString("progress").byteInputStream(), paths)
            ProfileRecord(LocalLearnerProfile(id, level), progress)
        }
    }

    private fun write(records: List<ProfileRecord>) {
        val entries = JSONArray()
        for ((profile, progress) in records) {
            val text = progress.toBackup()
            require(readLearningBackup(text.byteInputStream(), paths) == progress)
            entries.put(JSONObject().put("id", profile.id.toString())
                .put("level", profile.level.name).put("progress", text))
        }
        val bytes = JSONObject().put("schema", 1).put("profiles", entries).toString().encodeToByteArray()
        require(bytes.size <= MAX_CATALOG_BYTES)
        snapshot.writeSnapshot(bytes)
        check(read() == records) { "Learning profiles were not committed" }
    }

    private companion object {
        val lock = Any()
        const val MAX_PROFILES = 8
        const val MAX_CATALOG_BYTES = MAX_PROFILES * (MAX_BACKUP_BYTES * 6 + 256)
    }
}
