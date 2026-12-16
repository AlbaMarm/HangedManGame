package com.example.ahorcado.state

import com.example.ahorcado.data.WORDS_PER_GAME

data class SettingsUiState(
    val darkTheme: Boolean = false,
    val wordsPerGame: Int = WORDS_PER_GAME,
    val hintsEnabled: Boolean = true,
    val showCategory: Boolean = true
)