package com.timesup.app.data

import com.timesup.app.domain.model.WordCard
import java.io.File
import java.text.Normalizer
import java.util.Locale
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WordBankIntegrityTest {

    private val json = Json { ignoreUnknownKeys = false }

    private val profanityBlocklist = setOf(
        "baise", "baiser", "bite", "bites", "bordel", "branler", "branlette",
        "chatte", "chier", "chiotte", "con", "conne", "connard", "connasse",
        "couille", "couilles", "cul", "encule", "enculer", "fdp", "foutre",
        "merde", "nique", "niquer", "pd", "pede", "petasse", "putain", "pute",
        "salope", "salopard", "suce", "sucer", "taffiole", "zob",
    )

    private val safeNormalizedPhrases = setOf(
        "chili con carne",
        "pique-nique",
    )

    private val tokenSplitRegex = Regex("[^\\p{L}\\p{Nd}]+")
    private val combiningMarksRegex = Regex("\\p{Mn}+")
    private val whitespaceCollapseRegex = Regex("\\s+")
    private val idPatternRegex = Regex("^w_\\d{4,}$")

    private fun resolveWordBankFile(): File {
        val candidates = listOf(
            File("src/main/assets/words_fr.json"),
            File("app/src/main/assets/words_fr.json"),
            File("../app/src/main/assets/words_fr.json"),
        )
        return candidates.firstOrNull { it.isFile }
            ?: error("Could not locate words_fr.json from working directory: ${File(".").absolutePath}")
    }

    private fun normalizeForDedup(text: String): String {
        val folded = text
            .replace("\u0153", "oe")
            .replace("\u0152", "oe")
            .replace("\u00e6", "ae")
            .replace("\u00c6", "ae")
        val nfd = Normalizer.normalize(folded, Normalizer.Form.NFD)
        val withoutAccents = combiningMarksRegex.replace(nfd, "")
        return whitespaceCollapseRegex.replace(withoutAccents.lowercase(Locale.ROOT), " ").trim()
    }

    private fun loadWords(): List<WordCard> {
        val raw = resolveWordBankFile().readText(Charsets.UTF_8)
        return json.decodeFromString<List<WordCard>>(raw)
    }

    @Test
    fun wordBankMeetsMinimumSizeAndSchema() {
        val words = loadWords()
        assertTrue(
            "Expected at least $MIN_WORD_COUNT curated words, found ${words.size}",
            words.size >= MIN_WORD_COUNT,
        )
        val badIds = words.filterNot { idPatternRegex.matches(it.id) }
        assertTrue(
            "Found malformed IDs: ${badIds.take(5).map { it.id }}",
            badIds.isEmpty(),
        )
        val expectedIds = (1..words.size).map { index -> "w_%04d".format(index) }
        assertEquals(
            "Word IDs must be sequential from w_0001 to w_%04d".format(words.size),
            expectedIds,
            words.map { it.id },
        )
    }

    @Test
    fun wordBankHasNoDuplicateIdsOrNormalizedTexts() {
        val words = loadWords()
        assertEquals(
            "Duplicate IDs found in word bank",
            words.size,
            words.distinctBy { it.id }.size,
        )

        val seenNormalized = mutableMapOf<String, String>()
        val duplicates = mutableListOf<String>()
        words.forEach { card ->
            val key = normalizeForDedup(card.text)
            val existing = seenNormalized.putIfAbsent(key, card.text)
            if (existing != null) {
                duplicates.add("'$existing' vs '${card.text}'")
            }
        }
        assertTrue(
            "Duplicate normalized texts found: ${duplicates.take(10)}",
            duplicates.isEmpty(),
        )
    }

    @Test
    fun wordBankEntriesAreCleanTrimmedSafeAndPlayable() {
        val words = loadWords()
        val violations = mutableListOf<String>()

        words.forEach { card ->
            val text = card.text
            if (text != text.trim()) {
                violations.add("${card.id}: untrimmed '$text'")
            }
            if (whitespaceCollapseRegex.replace(text, " ") != text) {
                violations.add("${card.id}: uncollapsed whitespace '$text'")
            }
            if (Normalizer.normalize(text, Normalizer.Form.NFC) != text) {
                violations.add("${card.id}: non-NFC normalization '$text'")
            }
            if (text.length !in 2..32) {
                violations.add("${card.id}: invalid length ${text.length} for '$text'")
            }
            if (text.any { it.isISOControl() }) {
                violations.add("${card.id}: contains control character '$text'")
            }
            val normalized = normalizeForDedup(text)
            if (normalized !in safeNormalizedPhrases) {
                val normalizedTokens = tokenSplitRegex.split(normalized).filter { it.isNotEmpty() }
                val matchedProfanity = normalizedTokens.firstOrNull { it in profanityBlocklist }
                if (matchedProfanity != null) {
                    violations.add("${card.id}: matched blocklist token '$matchedProfanity' in '$text'")
                }
            }
        }

        assertTrue(
            "Word bank integrity violations (${violations.size}): ${violations.take(10)}",
            violations.isEmpty(),
        )
    }

    private companion object {
        const val MIN_WORD_COUNT = 1800
    }
}
