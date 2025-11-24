package com.example.memoriaguarani.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.memoriaguarani.model.MemoryCard
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GameViewModel : ViewModel() {

    private val _cards = MutableStateFlow<List<MemoryCard>>(emptyList())
    val cards: StateFlow<List<MemoryCard>> = _cards.asStateFlow()

    private val _moves = MutableStateFlow(0)
    val moves: StateFlow<Int> = _moves.asStateFlow()

    private var firstSelectedCard: MemoryCard? = null
    private var secondSelectedCard: MemoryCard? = null
    private var canFlip = true

    init {
        initializeGame()
    }

    private fun initializeGame() {
        val cardPairs = listOf(
            Pair("Y", "Agua"),
            Pair("Kuarahy", "Sol"),
            Pair("Yvoty", "Flor"),
            Pair("Mba'e", "Cosa"),
            Pair("Avati", "Maíz"),
            Pair("Jaguarete", "Jaguar")
        )

        val gameCards = mutableListOf<MemoryCard>()
        var id = 0

        cardPairs.forEach { (guarani, spanish) ->
            gameCards.add(MemoryCard(id = id, content = guarani, isGuarani = true, matchingId = id + 1))
            gameCards.add(MemoryCard(id = id + 1, content = spanish, isGuarani = false, matchingId = id))
            id += 2
        }

        _cards.value = gameCards.shuffled()
        _moves.value = 0
    }

    fun onCardClicked(card: MemoryCard) {
        if (!canFlip || card.isFaceUp || card.isMatched) return

        viewModelScope.launch {
            val updatedCards = _cards.value.toMutableList()
            val cardIndex = updatedCards.indexOfFirst { it.id == card.id }

            if (cardIndex != -1) {
                updatedCards[cardIndex] = updatedCards[cardIndex].copy(isFaceUp = true)
                _cards.value = updatedCards

                when {
                    firstSelectedCard == null -> {
                        firstSelectedCard = card
                    }
                    secondSelectedCard == null -> {
                        secondSelectedCard = card
                        _moves.value++
                        checkForMatch()
                    }
                }
            }
        }
    }

    private fun checkForMatch() {
        viewModelScope.launch {
            canFlip = false
            delay(1000)

            val firstCard = firstSelectedCard
            val secondCard = secondSelectedCard

            if (firstCard != null && secondCard != null) {
                val updatedCards = _cards.value.toMutableList()
                val firstIndex = updatedCards.indexOfFirst { it.id == firstCard.id }
                val secondIndex = updatedCards.indexOfFirst { it.id == secondCard.id }

                val isMatch = firstCard.matchingId == secondCard.id || secondCard.matchingId == firstCard.id

                if (isMatch) {
                    updatedCards[firstIndex] = updatedCards[firstIndex].copy(isMatched = true)
                    updatedCards[secondIndex] = updatedCards[secondIndex].copy(isMatched = true)
                } else {
                    updatedCards[firstIndex] = updatedCards[firstIndex].copy(isFaceUp = false)
                    updatedCards[secondIndex] = updatedCards[secondIndex].copy(isFaceUp = false)
                }

                _cards.value = updatedCards
            }

            firstSelectedCard = null
            secondSelectedCard = null
            canFlip = true
        }
    }

    fun resetGame() {
        initializeGame()
    }
}