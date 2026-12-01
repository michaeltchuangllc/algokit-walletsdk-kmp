package com.michaeltchuang.walletsdk.core.algosdk.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PassphraseKeywordUtilsTest {
    @Test
    fun `EXPECT word list to contain the 2048 BIP39 words`() {
        val words = PassphraseKeywordUtils.predefinedWords

        assertEquals(2048, words.size)
        assertEquals(2048, words.toSet().size)
        assertEquals("abandon", words.first())
        assertEquals("zoo", words.last())
    }

    @Test
    fun `EXPECT word list to be sorted WHEN binary search is used for lookups`() {
        val words = PassphraseKeywordUtils.predefinedWords

        assertEquals(words.sorted(), words)
    }

    @Test
    fun `EXPECT word to be found WHEN it is a keyword`() {
        assertTrue(PassphraseKeywordUtils.isWordInKeywords("abandon"))
        assertTrue(PassphraseKeywordUtils.isWordInKeywords("zoo"))
        assertTrue(PassphraseKeywordUtils.isWordInKeywords("legal"))
    }

    @Test
    fun `EXPECT word not to be found WHEN it is not a keyword`() {
        assertFalse(PassphraseKeywordUtils.isWordInKeywords("algorand"))
        assertFalse(PassphraseKeywordUtils.isWordInKeywords(""))
        assertFalse(PassphraseKeywordUtils.isWordInKeywords("Abandon"))
    }

    @Test
    fun `EXPECT suggestions in list order limited to word count WHEN prefix matches`() {
        val result = PassphraseKeywordUtils.getSuggestedWords(PassphraseKeywordUtils.SUGGESTED_WORD_COUNT, "ab")

        assertEquals(listOf("abandon", "ability", "able"), result)
    }

    @Test
    fun `EXPECT fewer suggestions WHEN fewer words match`() {
        val result = PassphraseKeywordUtils.getSuggestedWords(10, "zo")

        assertEquals(listOf("zone", "zoo"), result)
    }

    @Test
    fun `EXPECT no suggestions WHEN prefix is empty or does not match`() {
        assertTrue(PassphraseKeywordUtils.getSuggestedWords(3, "").isEmpty())
        assertTrue(PassphraseKeywordUtils.getSuggestedWords(3, "xyz").isEmpty())
    }
}
