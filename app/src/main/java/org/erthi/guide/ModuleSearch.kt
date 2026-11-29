package org.erthi.guide

import java.text.Normalizer

private val marks = Regex("[\\p{M}ـ]+")

internal fun indexSearchText(text: String): String {
    val trimmed = text.trim()
    if (trimmed.all { it <= '\u007f' }) return trimmed
    val unmarked = Normalizer.normalize(trimmed, Normalizer.Form.NFD).replace(marks, "")
    val firstReplacement = unmarked.indexOfFirst { indexedSearchCharacter(it) != it }
    if (firstReplacement < 0) return unmarked
    return buildString(unmarked.length) {
        append(unmarked, 0, firstReplacement)
        for (index in firstReplacement until unmarked.length) {
            append(indexedSearchCharacter(unmarked[index]))
        }
    }
}

private fun indexedSearchCharacter(character: Char): Char = when {
    character <= '\u007f' -> character
    character == 'ٱ' -> 'ا'
    else -> character.digitToIntOrNull()?.digitToChar() ?: character
}

// Keep both common searches for Ottoman text with superscript alifs.
internal fun indexVerseText(text: String): String {
    val withoutMarks = indexSearchText(text)
    return if ('ٰ' in text) "$withoutMarks\n${indexSearchText(text.replace('ٰ', 'ا'))}" else withoutMarks
}

internal fun matchesIndexedQuery(indexedText: String, indexedQuery: String): Boolean =
    indexedQuery.isNotEmpty() && indexedText.contains(indexedQuery, ignoreCase = true)

internal class IndexedText(private val text: String) {
    // BMP case folding follows String.regionMatches(ignoreCase = true). Keep the platform
    // comparison for UTF-16 surrogate pairs, which can have platform-specific case mapping.
    private val folded = text.takeUnless { value -> value.any(Char::isSurrogate) }?.let { value ->
        val first = value.indexOfFirst { it.uppercaseChar().lowercaseChar() != it }
        if (first < 0) value else buildString(value.length) {
            append(value, 0, first)
            for (index in first until value.length) append(value[index].uppercaseChar().lowercaseChar())
        }
    }

    fun matches(query: IndexedText): Boolean {
        if (query.text.isEmpty()) return false
        val needle = query.folded
        val haystack = folded
        return if (needle != null && haystack != null) needle in haystack
        else matchesIndexedQuery(text, query.text)
    }
}

internal enum class SearchFilter(val label: Int) {
    All(R.string.search_all), Modules(R.string.search_modules), Activities(R.string.search_activities),
    Verses(R.string.search_verses)
}

internal data class VerseMatch(val module: LearningModule, val verse: QuranVerse)
internal fun GuideContentRepository.moduleVerses(modules: Collection<LearningModule>): List<VerseMatch> =
    modules.flatMap { module -> versesInModule(module.id).map { VerseMatch(module, it) } }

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
    private val modules = titles.keys.toList()
    private val moduleIndex = titles.map { (module, title) -> module to IndexedText(indexSearchText(title)) }

    private data class IndexedActivity(val hit: ActivityMatch, val title: IndexedText, val body: IndexedText)
    private val activityIndex = titles.keys.flatMap { module ->
        activities.getValue(module.id).mapIndexed { index, activity ->
            IndexedActivity(
                ActivityMatch(module, index, activity),
                IndexedText(indexSearchText(activity.title)),
                IndexedText(indexSearchText(activity.body))
            )
        }
    }
    private data class IndexedVerse(val hit: VerseMatch, val reference: IndexedText, val text: IndexedText)

    val verses = content.moduleVerses(titles.keys)
    private val verseIndex = verses.map {
        IndexedVerse(it, IndexedText(it.verse.reference), IndexedText(indexVerseText(it.verse.text)))
    }

    fun find(query: String, filter: SearchFilter): GuideSearchResults {
        if (query.isBlank()) return GuideSearchResults(modules)
        val normalized = indexSearchText(query)
        if (normalized.isEmpty()) return GuideSearchResults(emptyList())
        val needle = IndexedText(normalized)
        val matchedModules = if (filter == SearchFilter.All || filter == SearchFilter.Modules) {
            moduleIndex.mapNotNull { (module, title) ->
                module.takeIf { title.matches(needle) }
            }
        } else emptyList()
        val matchedActivities = if (filter == SearchFilter.All || filter == SearchFilter.Activities) {
            activityIndex.mapNotNull { (hit, title, body) ->
                hit.takeIf { title.matches(needle) || body.matches(needle) }
            }
        } else emptyList()
        val matchedVerses = if (filter == SearchFilter.All || filter == SearchFilter.Verses) {
            verseIndex.mapNotNull { (hit, reference, text) ->
                hit.takeIf { reference.matches(needle) || text.matches(needle) }
            }
        } else emptyList()
        return GuideSearchResults(matchedModules, matchedActivities, matchedVerses)
    }
}
