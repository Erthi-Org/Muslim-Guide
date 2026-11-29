package org.erthi.guide

import java.text.Normalizer

private val marks = Regex("[\\p{M}ـ]+")

internal fun indexSearchText(text: String): String =
    Normalizer.normalize(text.trim(), Normalizer.Form.NFD)
        .replace(marks, "")
        .map { character ->
            val digit = character.digitToIntOrNull()
            digit?.digitToChar() ?: character
        }
        .joinToString("")

internal fun matchesIndexedQuery(indexedText: String, indexedQuery: String): Boolean =
    indexedQuery.isNotEmpty() && indexedText.contains(indexedQuery, ignoreCase = true)

internal fun matchesModuleQuery(title: String, query: String): Boolean =
    query.isBlank() || matchesIndexedQuery(indexSearchText(title), indexSearchText(query))
