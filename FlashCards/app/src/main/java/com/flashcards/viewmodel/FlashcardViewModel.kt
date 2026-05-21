package com.flashcards.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.flashcards.data.Flashcard
import com.flashcards.data.VocabularyRepository

data class SyllableTile(val id: Int, val text: String)

enum class CardPhase {
    REVIEW,
    CHALLENGE,
    RESULT
}

class FlashcardViewModel(application: Application) : AndroidViewModel(application) {

    private val allCards: List<Flashcard> = VocabularyRepository.load(application.applicationContext).shuffled()
    private val deck: MutableList<Flashcard> = allCards.toMutableList()

    var currentCard by mutableStateOf<Flashcard?>(null)
        private set

    var revealedSyllables by mutableIntStateOf(0)
        private set

    var showDefinition by mutableStateOf(false)
        private set

    var score by mutableIntStateOf(0)
        private set

    var cardsStudied by mutableIntStateOf(0)
        private set

    // Challenge state
    var phase by mutableStateOf(CardPhase.REVIEW)
        private set

    var challengeOptions by mutableStateOf<List<SyllableTile>>(emptyList())
        private set

    var selectedTiles by mutableStateOf<List<SyllableTile>>(emptyList())
        private set

    var challengeMistakes by mutableIntStateOf(0)
        private set

    var lastWrongTileId by mutableIntStateOf(-1)
        private set

    var lastCorrectTileId by mutableIntStateOf(-1)
        private set

    val challengeScore: Int
        get() = maxOf(0, 60 - challengeMistakes * 20)

    init {
        drawNextCard()
    }

    fun drawNextCard() {
        if (deck.isEmpty()) {
            deck.addAll(allCards.shuffled())
        }
        currentCard = deck.removeFirst()
        revealedSyllables = 0
        showDefinition = false
        cardsStudied++
        resetChallenge()
    }

    private fun resetChallenge() {
        phase = CardPhase.REVIEW
        challengeOptions = emptyList()
        selectedTiles = emptyList()
        challengeMistakes = 0
    }

    fun revealNextSyllable() {
        currentCard?.let { card ->
            if (revealedSyllables < card.syllables.size) {
                revealedSyllables++
                score += 10
            }
        }
    }

    fun revealAllSyllables() {
        currentCard?.let { card ->
            revealedSyllables = card.syllables.size
            score += 5
        }
    }

    fun toggleDefinition() {
        showDefinition = !showDefinition
        if (showDefinition) score += 5
    }

    fun getRevealedText(): String {
        val card = currentCard ?: return ""
        return card.syllables.take(revealedSyllables).joinToString("-")
    }

    fun getHiddenText(): String {
        val card = currentCard ?: return ""
        val hiddenCount = card.syllables.size - revealedSyllables
        return List(hiddenCount) { "?" }.joinToString("-")
    }

    fun startChallenge() {
        phase = CardPhase.CHALLENGE
        challengeMistakes = 0
        selectedTiles = emptyList()
        challengeOptions = generateChallengeOptions()
    }

    private fun generateChallengeOptions(): List<SyllableTile> {
        val card = currentCard ?: return emptyList()
        val correct = card.syllables.mapIndexed { index, s -> SyllableTile(index, s) }

        // Try to find distractors that are clearly different from the target syllables
        val pool = allCards
            .asSequence()
            .filter { it.word != card.word }
            .flatMap { it.syllables }
            .distinct()
            .filter { it !in card.syllables }
            .shuffled()
            .take(card.syllables.size)
            .toMutableList()

        // Fallback if we ran out of unique distractors
        if (pool.size < card.syllables.size) {
            val needed = card.syllables.size - pool.size
            val extras = allCards
                .asSequence()
                .filter { it.word != card.word }
                .flatMap { it.syllables }
                .filter { it !in pool }
                .shuffled()
                .take(needed)
            pool.addAll(extras)
        }

        val distractors = pool.mapIndexed { index, s -> SyllableTile(1000 + index, s) }
        return (correct + distractors).shuffled()
    }

    fun selectChallengeTile(tile: SyllableTile) {
        val card = currentCard ?: return
        val nextIndex = selectedTiles.size
        if (nextIndex >= card.syllables.size) return

        if (tile.text == card.syllables[nextIndex]) {
            lastCorrectTileId = tile.id
            lastWrongTileId = -1
            selectedTiles = selectedTiles + tile
            if (selectedTiles.size == card.syllables.size) {
                score += challengeScore
                phase = CardPhase.RESULT
            }
        } else {
            lastWrongTileId = tile.id
            lastCorrectTileId = -1
            challengeMistakes++
            if (challengeMistakes >= 3) {
                phase = CardPhase.RESULT
            }
        }
    }

    fun clearTileFeedback() {
        lastWrongTileId = -1
        lastCorrectTileId = -1
    }

    fun nextCardFromResult() {
        drawNextCard()
    }

    fun abandonChallenge() {
        phase = CardPhase.RESULT
    }
}
