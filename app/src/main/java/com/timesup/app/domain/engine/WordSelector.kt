package com.timesup.app.domain.engine

import com.timesup.app.domain.model.WordCard
import kotlin.random.Random

data class WordSelectionResult(
    val selectedWords: List<WordCard>,
    val updatedSeenIds: Set<String>,
    val historyWasReset: Boolean,
)

class WordSelector {
    fun selectWords(
        allWords: List<WordCard>,
        seenWordIds: Set<String>,
        count: Int,
        random: Random = Random.Default,
    ): WordSelectionResult {
        require(count in MIN_WORD_COUNT..MAX_WORD_COUNT) {
            "Word count must be between $MIN_WORD_COUNT and $MAX_WORD_COUNT, got $count"
        }
        val uniqueWords = allWords.distinctBy { it.id }
        require(count <= uniqueWords.size) {
            "Requested $count words, but pool only contains ${uniqueWords.size} unique words"
        }

        val (unseen, seen) = uniqueWords.partition { it.id !in seenWordIds }

        return if (unseen.size >= count) {
            val selected = unseen.shuffled(random).take(count)
            WordSelectionResult(
                selectedWords = selected,
                updatedSeenIds = seenWordIds + selected.map { it.id },
                historyWasReset = false,
            )
        } else {
            val remainingNeeded = count - unseen.size
            val selected = (unseen.shuffled(random) + seen.shuffled(random).take(remainingNeeded))
                .shuffled(random)
            WordSelectionResult(
                selectedWords = selected,
                updatedSeenIds = selected.map { it.id }.toSet(),
                historyWasReset = true,
            )
        }
    }

    companion object {
        const val MIN_WORD_COUNT = 10
        const val MAX_WORD_COUNT = 100
    }
}
