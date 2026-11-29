package org.erthi.guide

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ModuleSearchTest {
    @Test fun unaccentedQueryFindsLocalizedTitles() {
        assertTrue(matchesModuleQuery("Éthique", "  ethique "))
        assertTrue(matchesModuleQuery("الصَّلَاة", "الصلاة"))
    }

    @Test fun findsLocalizedVerseReferencesAndArabicText() {
        assertTrue(matchesModuleQuery("14:40", "١٤:٤٠"))
        val verse = indexVerseText("ٱلسَّمَـٰوَٰتِ")
        assertTrue(matchesIndexedQuery(verse, indexSearchText("السماوات")))
        assertTrue(matchesIndexedQuery(verse, indexSearchText("السموت")))
        assertFalse(matchesModuleQuery("14:40", "ً"))
    }

    @Test fun unrelatedQueryDoesNotMatch() {
        assertFalse(matchesModuleQuery("Éthique", "zakat"))
    }
}
