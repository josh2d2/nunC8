package com.flashcards.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.flashcards.data.Flashcard
import com.flashcards.data.VocabularyRepository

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
}
