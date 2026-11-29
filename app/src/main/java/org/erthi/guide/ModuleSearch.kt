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

internal fun matchesModuleQuery(title: String, query: String): Boolean =
    query.isBlank() || matchesIndexedQuery(indexSearchText(title), indexSearchText(query))
