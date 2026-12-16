package com.example.ahorcado.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ahorcado.state.SettingsUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SettingsViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun setDarkTheme(value: Boolean) { _uiState.update { it.copy(darkTheme = value) } }
    fun setWordsPerGame(value: Int) { _uiState.update { it.copy(wordsPerGame = value) } }
    fun setHintsEnabled(value: Boolean) { _uiState.update { it.copy(hintsEnabled = value) } }
    fun setShowCategory(value: Boolean) { _uiState.update { it.copy(showCategory = value) } }
}