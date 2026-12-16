package com.example.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ahorcado.data.POINTS_PER_ATTEMPT
import com.example.ahorcado.data.SCORE_INCREASE
import com.example.ahorcado.data.WORDS_PER_GAME
import com.example.ahorcado.data.model.Category
import com.example.ahorcado.data.model.Difficulty
import com.example.ahorcado.data.words.countryWords
import com.example.ahorcado.data.words.foodWords
import com.example.ahorcado.data.words.techWords
import com.example.ahorcado.state.GameUiState
import com.example.ahorcado.state.PlayedWord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var usedWords: MutableSet<String> = mutableSetOf()
    private lateinit var currentWord: String

    init {
        resetGame()
    }

    /*
     * Reinicia los datos para jugar
     */
    fun resetGame() {
        val category = _uiState.value.category
        val difficulty = _uiState.value.difficulty
        val wordsPerGame =_uiState.value.wordsPerGame

        usedWords.clear()
        pickRandomWord()
        _uiState.value = GameUiState(
            category = category,
            difficulty = difficulty,
            wordsPerGame = wordsPerGame,
            attemptsLeft = difficulty.attempts,
            hiddenWord = hideWord("")
        )
    }

    fun startGame(category: Category, difficulty: Difficulty, wordsPerGame: Int) {
        _uiState.value = GameUiState(
            category = category,
            difficulty = difficulty,
            wordsPerGame = wordsPerGame
        )
        resetGame()
    }

    // palabra aleatoria de la lista elegida
    private fun pickRandomWord(){
        val words = when (_uiState.value.category) {
            Category.PAISES -> countryWords
            Category.COMIDA -> foodWords
            Category.TECNOLOGIA -> techWords
        }
        currentWord = words.random()
        if (usedWords.contains(currentWord)) {
            pickRandomWord() // ya había salido: elige otra
        } else {
            usedWords.add(currentWord)
        }
    }

    private fun hideWord(usedLetters: String): String{
        var result = ""
        for(letter in currentWord){
            if (usedLetters.contains(letter)){
                result += "$letter " // letra visualizada
            } else {
                result += "_ " // no se ha visto
            }
        }
        return result
    }

    fun checkLetter(letter: String){
        if (letter.isEmpty()) return // si letra vacia, nada
        if (_uiState.value.lostWord != null) return // mientras dialogo abierto, bloquear
        val state = _uiState.value
        if (state.usedLetters.contains(letter)) { // letra repetida
            _uiState.update { it.copy(isLetterUsed = true) }
            return
        }

        val newUsed = state.usedLetters + letter
        val newHidden = hideWord(newUsed)

        if (currentWord.contains(letter)) {
            if(!newHidden.contains("_")){
                val points = SCORE_INCREASE + state.attemptsLeft * POINTS_PER_ATTEMPT
                _uiState.update {
                    it.copy(
                        score = it.score + points,
                        playedWords = it.playedWords + PlayedWord(currentWord, true)
                    )
                }
                nextWord()
            } else {
                _uiState.update { // acierto pero hay letras que faltan
                    it.copy(hiddenWord = newHidden, usedLetters = newUsed, isLetterUsed = false)
                }
            }
        } else {
            val attempts = state.attemptsLeft - 1
            if (attempts == 0) { // no mas intentos
                _uiState.update {
                    it.copy(
                        usedLetters = newUsed,
                        attemptsLeft = 0,
                        mistakes = it.mistakes + 1, // ahorcado completo
                        isLetterUsed = false,
                        lostWord = currentWord,
                        playedWords = it.playedWords + PlayedWord(currentWord, false)
                    )
                }
            } else { // sino, fallo
                _uiState.update {
                    it.copy(
                        usedLetters = newUsed,
                        attemptsLeft = attempts,
                        mistakes = it.mistakes + 1,
                        isLetterUsed = false
                    )
                }
            }
        }

    }

    fun useHint() {
        val state = _uiState.value
        if (state.attemptsLeft <= 1) return
        val letter = currentWord.firstOrNull { !state.usedLetters.contains(it) } ?: return

        val newUsed = state.usedLetters + letter
        val newHidden = hideWord(newUsed)
        val attempts = state.attemptsLeft - 1

        if (!newHidden.contains("_")) {
            // la pista completó la palabra
            val points = SCORE_INCREASE + attempts * POINTS_PER_ATTEMPT
            _uiState.update {
                it.copy(
                    score = it.score + points,
                    playedWords = it.playedWords + PlayedWord(currentWord, true)
                )
            }
            nextWord()
        } else {
            _uiState.update {
                it.copy(
                    hiddenWord = newHidden,
                    usedLetters = newUsed,
                    attemptsLeft = attempts,
                    mistakes = it.mistakes + 1, // avance el ahorcado
                    isLetterUsed = false
                )
            }
        }
    }

    // palabra perdida visualizada, siguiente palabra
    fun dismissLostWord() {
        if (_uiState.value.lostWord == null) return
        _uiState.update { it.copy(lostWord = null) }
        nextWord()
    }


    private fun nextWord() {
        if (_uiState.value.wordCount >= _uiState.value.wordsPerGame) {
            _uiState.update { it.copy(isGameOver = true) }
        } else {
            pickRandomWord()
            _uiState.update {
                it.copy(
                    hiddenWord = hideWord(""),
                    usedLetters = "",
                    isLetterUsed = false,
                    mistakes = 0,
                    attemptsLeft = it.difficulty.attempts,
                    wordCount = it.wordCount + 1
                )
            }
        }
    }


}