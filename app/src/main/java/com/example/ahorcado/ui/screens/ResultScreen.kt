package com.example.ahorcado.ui.screens

import android.content.Intent
import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ahorcado.R
import com.example.ahorcado.state.PlayedWord
import com.example.ahorcado.ui.theme.AhorcadoTheme

@Composable
fun ResultScreen(
    playerName: String,
    score: Int,
    playedWords: List<PlayedWord>,
    onPlayAgain: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val shareText = stringResource(R.string.share_text, playerName, score)
    val shareTitle = stringResource(R.string.share_title)

    LazyColumn( // lista con scroll
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = stringResource(R.string.result_title),
                fontSize = 32.sp,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item { ScoreCard(playerName = playerName, score = score) }

        item {
            Text(
                text = stringResource(R.string.played_words),
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // palabras jugadas
        items(playedWords) { played ->
            PlayedWordRow(played)
        }

        // Intent implícito --> comparte la puntuación
        item {
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, shareTitle))
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.onBackground
                ),
                border = BorderStroke(3.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.share))
            }
        }

        item {
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.background
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.play_again))
            }
        }
    }
}

@Composable
fun ScoreCard(
    playerName: String,
    score: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = playerName,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = stringResource(R.string.score_points, score),
                fontSize = 36.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
fun PlayedWordRow(
    played: PlayedWord,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = played.word,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (played.guessed) Icons.Default.Check else Icons.Default.Close,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = stringResource(
                        if (played.guessed) R.string.word_guessed else R.string.word_missed
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
    }
}

private val sampleWords = listOf(
    PlayedWord("ESPANA", true),
    PlayedWord("JAPON", false),
    PlayedWord("CHILE", true)
)

@Preview(showBackground = true)
@Composable
fun ResultScreenPreview() {
    AhorcadoTheme(darkTheme = false) {
        ResultScreen("Alba", 85, sampleWords, onPlayAgain = {})
    }
}

// Preview en modo oscuro (lo pide la rúbrica)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ResultScreenDarkPreview() {
    AhorcadoTheme(darkTheme = true) {
        ResultScreen("Alba", 85, sampleWords, onPlayAgain = {})
    }
}