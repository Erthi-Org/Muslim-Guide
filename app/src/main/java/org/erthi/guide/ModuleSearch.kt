package org.erthi.guide

import java.text.Normalizer

private val marks = Regex("[\\p{M}ـ]+")

internal fun indexSearchText(text: String): String =
    Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
        .replace(marks, "")
        .replace('ٱ', 'ا')
        .map { character ->
            val digit = character.digitToIntOrNull()
            digit?.digitToChar() ?: character
        }
        .joinToString("")

// Keep both common searches for Ottoman text with superscript alifs.
internal fun indexVerseText(text: String): String {
    val withoutMarks = indexSearchText(text)
    return if ('ٰ' in text) "$withoutMarks\n${indexSearchText(text.replace('ٰ', 'ا'))}" else withoutMarks
}

internal fun matchesIndexedQuery(indexedText: String, indexedQuery: String): Boolean =
    indexedQuery.isNotEmpty() && indexedText.contains(indexedQuery, ignoreCase = true)

internal enum class SearchFilter(val label: Int) {
    All(R.string.search_all), Modules(R.string.search_modules), Activities(R.string.search_activities),
    Verses(R.string.search_verses)
}

internal data class VerseMatch(val module: LearningModule, val verse: QuranVerse)
internal data class ActivityMatch(val module: LearningModule, val index: Int, val activity: LearningActivity)
internal data class GuideSearchResults(
    val modules: List<LearningModule>,
    val activities: List<ActivityMatch> = emptyList(),
    val verses: List<VerseMatch> = emptyList()
)

internal class GuideSearchIndex(
    titles: Map<LearningModule, String>,
    activities: Map<String, List<LearningActivity>>,
    content: GuideContentRepository
) {
    private val moduleIndex = titles.mapValues { indexSearchText(it.value) }
    private val activityIndex = titles.keys.flatMap { module ->
        activities.getValue(module.id).mapIndexed { index, activity ->
            ActivityMatch(module, index, activity) to listOf(indexSearchText(activity.title), indexSearchText(activity.body))
        }
    }
    val verses = titles.keys.flatMap { module ->
        content.versesInModule(module.id).map { VerseMatch(module, it) }
    }
    private val verseIndex = verses.map { it to indexVerseText(it.verse.text) }

    fun find(query: String, filter: SearchFilter): GuideSearchResults {
        if (query.isBlank()) return GuideSearchResults(moduleIndex.keys.toList())
        val normalized = indexSearchText(query)
        val matchedModules = if (filter == SearchFilter.All || filter == SearchFilter.Modules) {
            moduleIndex.filterValues { matchesIndexedQuery(it, normalized) }.keys.toList()
        } else emptyList()
        val matchedActivities = if (filter == SearchFilter.All || filter == SearchFilter.Activities) {
            activityIndex.mapNotNull { (hit, indexed) ->
                if (indexed.any { matchesIndexedQuery(it, normalized) }) hit else null
            }
        } else emptyList()
        val matchedVerses = if (filter == SearchFilter.All || filter == SearchFilter.Verses) {
            verseIndex.mapNotNull { (hit, indexed) ->
                if (matchesIndexedQuery(hit.verse.reference, normalized) || matchesIndexedQuery(indexed, normalized)) hit else null
            }
        } else emptyList()
        return GuideSearchResults(matchedModules, matchedActivities, matchedVerses)
    }
}
