package com.timesup.app.domain

import com.timesup.app.domain.engine.WordSelector
import com.timesup.app.domain.model.WordCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class WordSelectorTest {

    private val selector = WordSelector()

    private fun buildDeck(size: Int): List<WordCard> =
        (1..size).map { index -> WordCard(id = "w$index", text = "Mot $index") }

    @Test
    fun selectsExactCountFromUnseenWordsFirst() {
        val allWords = buildDeck(25)
        val seenIds = (1..10).map { "w$it" }.toSet()

        val result = selector.selectWords(
            allWords = allWords,
            seenWordIds = seenIds,
            count = 10,
            random = Random(42),
        )

        val selectedIds = result.selectedWords.map { it.id }.toSet()
        assertEquals(10, result.selectedWords.size)
        assertEquals(10, selectedIds.size)
        assertTrue(selectedIds.none { it in seenIds })
        assertFalse(result.historyWasReset)
        assertEquals(seenIds + selectedIds, result.updatedSeenIds)
    }

    @Test
    fun resetsHistoryWithoutDuplicatesWhenUnseenPoolExhausted() {
        val allWords = buildDeck(15)
        val seenIds = (1..12).map { "w$it" }.toSet()
        val unseenIds = setOf("w13", "w14", "w15")

        val result = selector.selectWords(
            allWords = allWords,
            seenWordIds = seenIds,
            count = 10,
            random = Random(99),
        )

        val selectedIds = result.selectedWords.map { it.id }.toSet()
        assertEquals(10, result.selectedWords.size)
        assertEquals(10, result.selectedWords.distinctBy { it.id }.size)
        assertTrue(selectedIds.containsAll(unseenIds))
        assertTrue(result.historyWasReset)
        assertEquals(selectedIds, result.updatedSeenIds)
    }

    @Test
    fun rejectsCountOutOfBoundsOrExceedingPool() {
        val poolOf120 = buildDeck(120)
        val poolOf12 = buildDeck(12)

        val belowMin = runCatching {
            selector.selectWords(poolOf120, emptySet(), count = 9, random = Random(1))
        }
        assertTrue(belowMin.exceptionOrNull() is IllegalArgumentException)

        val aboveMax = runCatching {
            selector.selectWords(poolOf120, emptySet(), count = 101, random = Random(1))
        }
        assertTrue(aboveMax.exceptionOrNull() is IllegalArgumentException)

        val exceedsPool = runCatching {
            selector.selectWords(poolOf12, emptySet(), count = 15, random = Random(1))
        }
        assertTrue(exceedsPool.exceptionOrNull() is IllegalArgumentException)
    }
}
