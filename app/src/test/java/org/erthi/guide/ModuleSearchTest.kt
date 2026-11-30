package org.erthi.guide

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleSearchTest {
    private fun matchesText(text: String, query: String) =
        matchesIndexedQuery(indexSearchText(text), indexSearchText(query))

    @Test fun unaccentedQueryFindsLocalizedTitles() {
        assertTrue(matchesText("Éthique", "  ethique "))
        assertTrue(matchesText("الصَّلَاة", "الصلاة"))
    }

    @Test fun findsLocalizedVerseReferencesAndArabicText() {
        assertTrue(matchesText("14:40", "١٤:٤٠"))
        val verse = indexVerseText("ٱلسَّمَـٰوَٰتِ")
        assertTrue(matchesIndexedQuery(verse, indexSearchText("السماوات")))
        assertTrue(matchesIndexedQuery(verse, indexSearchText("السموت")))
        assertFalse(matchesText("14:40", "ً"))
    }

    @Test fun normalizesMixedScriptsWithoutChangingWhitespaceOrSupplementaryCharacters() {
        assertEquals("ASCII  42!", indexSearchText("  ASCII  42!  "))
        assertEquals("Ethique الصلاه 234 5 𝟞 😀", indexSearchText(" Éthique ٱلصَّلَـاه ٢۳４ ५ 𝟞 😀 "))
        assertEquals("ab", indexSearchText("a\uD834\uDD67b"))
    }

    @Test fun caseFoldedLookupMatchesPlatformComparison() {
        val samples = listOf("Éthique", "İstanbul", "ı", "ΟΣ", "ος", "الصلاة", "14:40", "𐐀", "𐐨", "😀")
        val terms = samples + listOf("", "I", "i", "σ", "ς", "٤٠")
        for (text in samples.map(::indexSearchText)) {
            val indexed = IndexedText(text)
            for (term in terms.map(::indexSearchText)) {
                assertEquals("text=$text term=$term", matchesIndexedQuery(text, term), indexed.matches(IndexedText(term)))
            }
        }
    }

    @Test fun unrelatedQueryDoesNotMatch() {
        assertFalse(matchesText("Éthique", "zakat"))
    }
}
