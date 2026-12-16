package com.example.ahorcado.ui.screens

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ahorcado.R
import com.example.ahorcado.viewmodel.GameViewModel

@Composable
fun GameScreen(
    showCategory: Boolean,
    hintsEnabled: Boolean,
    onGameOver: (Int) -> Unit,
    onAbandon: () -> Unit,
    modifier: Modifier = Modifier,
    gameViewModel: GameViewModel = viewModel()
) {
    val uiState by gameViewModel.uiState.collectAsState()
    var letter by rememberSaveable { mutableStateOf("") }
    var showExitDialog by rememberSaveable { mutableStateOf(false) }

    // preguntar si salir en mitad de la partida
    BackHandler { showExitDialog = true }

    // si partida acabada
    LaunchedEffect(uiState.isGameOver) {
        if (uiState.isGameOver) onGameOver(uiState.score)
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text(stringResource(R.string.leave_title)) },
            text = { Text(stringResource(R.string.leave_text)) },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    onAbandon()
                }) { Text(stringResource(R.string.leave_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(stringResource(R.string.leave_no))
                }
            }
        )
    }

    uiState.lostWord?.let { word -> // Dialogo de perder
        val isLast = uiState.wordCount >= uiState.wordsPerGame
        AlertDialog(
            onDismissRequest = { }, // no se cierra tocando fuera
            title = { Text(stringResource(R.string.word_lost_title)) },
            text = { Text(stringResource(R.string.word_lost_text, word)) },
            confirmButton = {
                TextButton(onClick = { gameViewModel.dismissLostWord() }) {
                    Text(
                        stringResource(
                            if (isLast) R.string.see_result else R.string.next_word
                        )
                    )
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        GameTopRow(
            category = stringResource(categoryLabel(uiState.category)),
            showCategory = showCategory,
            hintsEnabled = hintsEnabled,
            onHint = { gameViewModel.useHint() }
        )
        HangmanCard(
            attemptsLeft = uiState.attemptsLeft,
            imageRes = hangmanImage(uiState.mistakes, uiState.difficulty.attempts)
        )
        // Barra de progreso: intentos que quedan
        LinearProgressIndicator(
            progress = { uiState.attemptsLeft.toFloat() / uiState.difficulty.attempts },
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.secondary,
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
        )
        HiddenWord(word = uiState.hiddenWord)
        LetterInput(
            letter = letter,
            isError = uiState.isLetterUsed,
            usedLetters = uiState.usedLetters,
            onLetterChange = { if (it.length <= 1) letter = it.uppercase() },
            onTry = {
                gameViewModel.checkLetter(letter)
                letter = ""
            }
        )
    }
}

// Imagen del ahorcado
@DrawableRes
private fun hangmanImage(mistakes: Int, maxAttempts: Int): Int {
    val images = listOf(
        R.drawable.hangedman0,
        R.drawable.hangedman1,
        R.drawable.hangedman2,
        R.drawable.hangedman3,
        R.drawable.hangedman4,
        R.drawable.hangedman5,
        R.drawable.hangedman6,
        R.drawable.hangedman7,
        R.drawable.hangedman8
    )
    val index = mistakes * (images.size - 1) / maxAttempts
    // coarce para que no pase del ultimo nunca
    return images[index.coerceAtMost(images.size - 1)]
}

@Composable
fun GameTopRow(
    category: String,
    showCategory: Boolean,
    hintsEnabled: Boolean,
    onHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (hintsEnabled) {
            IconButton(onClick = onHint) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = stringResource(R.string.hint),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        } else {
            Spacer(modifier = Modifier.size(48.dp)) // mantiene la categoría a la derecha
        }
        if (showCategory) {
            Text(
                text = category,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.secondary)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun HangmanCard(
    attemptsLeft: Int,
    @DrawableRes imageRes: Int,
    modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.outline)
    ) {
        Box {
            Image(
                painter = painterResource(imageRes),
                contentDescription = stringResource(R.string.hangman_image),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(275.dp),
                contentScale = ContentScale.Crop
            )
            Text(
                text = attemptsLeft.toString(),
                fontSize = 28.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            )
        }
    }
}

@Composable
fun HiddenWord(word: String, modifier: Modifier = Modifier) {
    Text(
        text = word,
        fontSize = 32.sp,
        letterSpacing = 4.sp,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun LetterInput(
    letter: String,
    isError: Boolean,
    usedLetters: String,
    onLetterChange: (String) -> Unit,
    onTry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = letter,
            onValueChange = onLetterChange,
            singleLine = true,
            isError = isError,
            label = {
                if (isError) {
                    Text(stringResource(R.string.letter_used))
                } else {
                    Text(stringResource(R.string.enter_letter))
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onTry() }),
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onTry,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onBackground
            ),
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.try_letter))
        }
        Text(
            text = stringResource(R.string.used_letters, usedLetters),
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}