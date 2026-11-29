package org.erthi.guide

import android.util.JsonReader
import android.util.JsonToken
import androidx.core.util.AtomicFile
import java.io.FileNotFoundException
import java.io.IOException
import java.io.StringReader
import org.json.JSONArray
import org.json.JSONObject

private const val SESSION_SCHEMA = 1

/** Keeps a private, versioned review record separate from the existing learning backup schema. */
internal class AssessmentSessionStore(private val session: AssessmentSession, private val file: AtomicFile) {
    private val optionsByQuestion = session.questions.map { question -> question.options.map { it.id }.sorted() }
    fun load(): AssessmentSessionState = synchronized(diskLock) { read() }

    fun save(previous: AssessmentSessionState, next: AssessmentSessionState): Boolean = synchronized(diskLock) {
        if (!session.accepts(next)) return@synchronized false
        try {
            if (read() != previous) return@synchronized false
            if (next != previous) {
                val bytes = encode(next).encodeToByteArray()
                if (bytes.size > MAX_BACKUP_BYTES) return@synchronized false
                file.writeSnapshot(bytes)
            }
            read() == next
        } catch (_: IOException) {
            false
        }
    }

    private fun read(): AssessmentSessionState {
        val input = try {
            file.openRead()
        } catch (error: FileNotFoundException) {
            if (file.baseFile.exists()) throw error
            return session.initial()
        }
        return try {
            val text = input.use { it.readBounded(MAX_BACKUP_BYTES).decodeToString(throwOnInvalidSequence = true) }
            decode(text)
        } catch (error: RuntimeException) {
            throw IOException("Invalid private assessment session", error)
        }
    }

    private fun encode(state: AssessmentSessionState) = JSONObject()
        .put("schema", SESSION_SCHEMA)
        .put("session", session.id)
        .put("version", session.version)
        .put("questions", JSONArray(session.questionIds))
        .put("position", state.position)
        .put("reviewing", state.reviewing)
        .put("draft", encodeRound(state.draft))
        .put("history", JSONArray(state.history.map(::encodeRound)))
        .toString()

    private fun encodeRound(round: List<AssessmentAttempt>) = JSONArray(round.mapIndexed { question, attempt ->
        JSONArray(attempt.answers.map { answer -> optionsByQuestion[question].indexOf(answer) })
    })

    private fun decode(text: String): AssessmentSessionState = JsonReader(StringReader(text)).use { reader ->
        reader.beginObject()
        reader.expect("schema")
        require(reader.exactInt() == SESSION_SCHEMA)
        reader.expect("session")
        require(reader.exactString() == session.id)
        reader.expect("version")
        require(reader.exactInt() == session.version)
        reader.expect("questions")
        require(reader.readArray(session.questions.size) { exactString() } == session.questionIds)
        reader.expect("position")
        val position = reader.exactInt()
        reader.expect("reviewing")
        val reviewing = reader.nextBoolean()
        reader.expect("draft")
        val draft = reader.readRound(submitted = false)
        reader.expect("history")
        val history = reader.readArray(MAX_REVIEW_HISTORY) { readRound(submitted = true) }
        reader.endObject()
        require(reader.peek() == JsonToken.END_DOCUMENT)
        AssessmentSessionState(position, draft, history, reviewing).also { require(session.accepts(it)) }
    }

    private fun JsonReader.readRound(submitted: Boolean): List<AssessmentAttempt> {
        var question = 0
        return readArray(session.questions.size) {
            val options = optionsByQuestion[question++]
            val answers = readArray(MAX_ASSESSMENT_OPTIONS) {
                val option = exactInt()
                if (option == -1) "" else requireNotNull(options.getOrNull(option))
            }
            AssessmentAttempt(answers, submitted)
        }
    }

    private fun JsonReader.expect(name: String) { require(nextName() == name) }

    private fun JsonReader.exactString(): String {
        require(peek() == JsonToken.STRING)
        return nextString()
    }

    private fun JsonReader.exactInt(): Int {
        require(peek() == JsonToken.NUMBER)
        return nextString().toInt()
    }

    private fun <T> JsonReader.readArray(limit: Int, readItem: JsonReader.() -> T): List<T> {
        beginArray()
        val items = buildList {
            while (hasNext()) {
                require(size < limit)
                add(readItem())
            }
        }
        endArray()
        return items
    }

    private companion object {
        val diskLock = Any()
    }
}
