package com.example.ahorcado.state

import com.example.ahorcado.data.WORDS_PER_GAME
import com.example.ahorcado.data.model.Category
import com.example.ahorcado.data.model.Difficulty

data class GameUiState(
    val hiddenWord: String = "", // palabra oculta
    val attemptsLeft: Int = 6, // intentos
    val usedLetters: String = "", // letras YA usadas
    val isLetterUsed: Boolean = false,
    val mistakes: Int = 0, // errores
    val score: Int = 0, // puntuacion
    val wordCount: Int = 1,
    val isGameOver: Boolean = false,
    val category: Category = Category.PAISES,
    val difficulty: Difficulty = Difficulty.NORMAL,
    val wordsPerGame: Int = WORDS_PER_GAME,
    val playedWords: List<PlayedWord> = emptyList(),
    val lostWord: String? = null, // palabra cuando pierdes
)

// Palabra jugada
data class PlayedWord(
    val word: String,
    val guessed: Boolean // si adivinada o no
)

