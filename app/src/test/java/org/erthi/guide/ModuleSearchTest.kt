package org.erthi.guide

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

    @Test fun unrelatedQueryDoesNotMatch() {
        assertFalse(matchesText("Éthique", "zakat"))
    }
}
