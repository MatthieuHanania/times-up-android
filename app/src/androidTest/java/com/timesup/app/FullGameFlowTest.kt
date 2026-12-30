package com.timesup.app

import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.datastore.preferences.core.edit
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.timesup.app.data.timesUpDataStore
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runner.RunWith
import org.junit.runners.model.Statement

@RunWith(AndroidJUnit4::class)
class FullGameFlowTest {

    private val clearPrefsRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                val context = InstrumentationRegistry.getInstrumentation().targetContext
                runBlocking {
                    context.timesUpDataStore.edit { it.clear() }
                }
                base.evaluate()
            }
        }
    }

    private val composeTestRule = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val ruleChain: RuleChain = RuleChain
        .outerRule(clearPrefsRule)
        .around(composeTestRule)

    @Test
    fun completeThreeRoundMatch_withPausePassAndTenGuessesPerRound_reachesWinner() {
        // 1. HomeScreen -> SetupScreen
        waitForTag("home_start_button")
        composeTestRule.onNodeWithTag("home_start_button").performClick()

        // 2. SetupScreen: select 20, decrement twice to 10 cards, start match
        waitForTag("setup_word_count_20")
        composeTestRule.onNodeWithTag("setup_word_count_20").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("setup_word_count_minus").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("setup_word_count_minus").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("setup_start_button").performClick()

        // 3. RoundHubScreen (Round 1 active; Rounds 2 & 3 locked)
        waitForTag("round_button_1", timeoutMillis = 10_000L)
        composeTestRule.onNodeWithTag("round_button_1").assertIsEnabled()
        composeTestRule.onNodeWithTag("round_button_2").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("round_button_3").assertIsNotEnabled()

        // 4. Round 1 -> TurnHandoff (no word card visible) -> TurnPlay
        composeTestRule.onNodeWithTag("round_button_1").performClick()
        waitForTag("handoff_start_button")
        composeTestRule.onNodeWithTag("turn_word_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("handoff_start_button").performClick()

        // 5. Pause obscures card -> Resume -> Free pass -> 10 guesses -> RoundSummary
        waitForTag("turn_word_card")
        composeTestRule.onNodeWithTag("turn_pause_button").performClick()
        waitForTag("pause_overlay")
        composeTestRule.onNodeWithTag("pause_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithTag("turn_word_card").assertDoesNotExist()

        composeTestRule.onNodeWithText("Reprendre").performClick()
        waitForTag("turn_word_card")
        composeTestRule.onNodeWithTag("pause_overlay").assertDoesNotExist()

        playRoundCards(
            cardsCount = 10,
            passFirst = true,
            completionTag = "summary_continue_button",
        )

        // 6. RoundSummary -> RoundHub (Round 2 active)
        composeTestRule.onNodeWithTag("summary_continue_button").assertIsDisplayed().performClick()
        waitForTag("round_button_2")
        composeTestRule.onNodeWithTag("round_button_1").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("round_button_2").assertIsEnabled()
        composeTestRule.onNodeWithTag("round_button_3").assertIsNotEnabled()

        // 7. Round 2 -> TurnHandoff -> 10 guesses -> RoundSummary
        composeTestRule.onNodeWithTag("round_button_2").performClick()
        waitForTag("handoff_start_button")
        composeTestRule.onNodeWithTag("turn_word_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("handoff_start_button").performClick()

        waitForTag("turn_word_card")
        playRoundCards(
            cardsCount = 10,
            passFirst = false,
            completionTag = "summary_continue_button",
        )

        composeTestRule.onNodeWithTag("summary_continue_button").assertIsDisplayed().performClick()
        waitForTag("round_button_3")
        composeTestRule.onNodeWithTag("round_button_1").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("round_button_2").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("round_button_3").assertIsEnabled()

        // 8. Round 3 -> TurnHandoff -> 10 guesses -> WinnerScreen
        composeTestRule.onNodeWithTag("round_button_3").performClick()
        waitForTag("handoff_start_button")
        composeTestRule.onNodeWithTag("turn_word_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("handoff_start_button").performClick()

        waitForTag("turn_word_card")
        playRoundCards(
            cardsCount = 10,
            passFirst = false,
            completionTag = "winner_banner",
        )

        // 9. Verify WinnerScreen
        composeTestRule.onNodeWithTag("winner_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("winner_replay_button").assertIsDisplayed()
    }

    @Test
    fun rulesDialogOpensFromHomeAndExplainsAllThreeRounds() {
        waitForTag("home_rules_button")
        composeTestRule.onNodeWithTag("home_rules_button").assertIsDisplayed().performClick()

        waitForTag("rules_dialog")
        composeTestRule.onNodeWithTag("rules_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Manche 1 · Description libre").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Manche 2 · Un seul mot").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Manche 3 · Mime").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("rules_close_button").performClick()
        composeTestRule.onNodeWithTag("rules_dialog").assertDoesNotExist()
        composeTestRule.onNodeWithTag("home_start_button").assertIsDisplayed()
    }

    private fun playRoundCards(
        cardsCount: Int,
        passFirst: Boolean,
        completionTag: String,
    ) {
        if (passFirst) {
            val wordBeforePass = currentCardWord()
            composeTestRule.onNodeWithTag("turn_pass_button").performClick()
            waitForWordChange(wordBeforePass)
        }

        for (index in 0 until cardsCount) {
            val isLastCard = index == cardsCount - 1
            val wordBeforeGuess = currentCardWord()
            composeTestRule.onNodeWithTag("turn_guessed_button").performClick()
            if (isLastCard) {
                waitForTag(completionTag, timeoutMillis = 6_000L)
            } else {
                waitForWordChange(wordBeforeGuess)
            }
        }
    }

    private fun waitForTag(tag: String, timeoutMillis: Long = 5_000L) {
        composeTestRule.waitUntil(timeoutMillis = timeoutMillis) {
            composeTestRule
                .onAllNodesWithTag(tag, useUnmergedTree = true)
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun waitForWordChange(previousWord: String, timeoutMillis: Long = 5_000L) {
        composeTestRule.waitUntil(timeoutMillis = timeoutMillis) {
            val nextWord = currentCardWordOrNull()
            nextWord != null && nextWord != previousWord
        }
    }

    private fun currentCardWord(): String {
        val word = currentCardWordOrNull()
        check(!word.isNullOrBlank()) { "Expected an active word card on TurnPlayScreen." }
        return word
    }

    private fun currentCardWordOrNull(): String? {
        val cardNodes = composeTestRule
            .onAllNodes(hasTestTag("turn_word_card"), useUnmergedTree = true)
            .fetchSemanticsNodes()
        val cardRoot = cardNodes.firstOrNull() ?: return null
        val collected = mutableListOf<String>()
        collectTexts(cardRoot, collected)
        return collected.firstOrNull { text ->
            text !in IGNORED_CARD_LABELS
        }
    }

    private fun collectTexts(node: SemanticsNode, out: MutableList<String>) {
        node.config.getOrNull(SemanticsProperties.Text)?.forEach { annotated ->
            if (annotated.text.isNotBlank()) {
                out.add(annotated.text)
            }
        }
        node.children.forEach { child ->
            collectTexts(child, out)
        }
    }

    private companion object {
        val IGNORED_CARD_LABELS = setOf(
            "TROUVÉ !",
            "PASSER",
            "Dernière carte de la manche !",
        )
    }
}
