package com.example.ahorcado.ui.screens

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ahorcado.R
import com.example.ahorcado.data.model.Category
import com.example.ahorcado.data.model.Difficulty
import com.example.ahorcado.ui.theme.AhorcadoTheme
import com.example.ahorcado.ui.theme.TitleFont

@Composable
fun HomeScreen(
    onStart: (String, Category, Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    // Estado
    var playerName by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.PAISES) }
    var difficulty by rememberSaveable { mutableStateOf(Difficulty.NORMAL) }
    var showError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cabecera
        GameTitle()

        // Datos de la partida
        PlayerNameField(
            name = playerName,
            isError = showError && playerName.isBlank(),
            onNameChange = {
                // Caracteres que romperían las rutas
                playerName = it.filter { c -> c !in "/?#" }
                showError = false
            }
        )
        DifficultyDropdown(
            selected = difficulty,
            onSelect = { difficulty = it }
        )

        HomeImage()

        CategorySelector(
            selected = category,
            onSelect = { category = it }
        )
        Button(
            onClick = {
                if (playerName.isBlank()) {
                    showError = true
                } else {
                    onStart(playerName.trim(), category, difficulty)
                }
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onBackground
            ),
            border = BorderStroke(3.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width(160.dp)
        ) {
            Text(stringResource(R.string.play))
        }
    }
}

// Título con iconos
@Composable
fun GameTitle(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.AccountCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = stringResource(R.string.app_title),
            fontFamily = TitleFont,
            fontSize = 34.sp,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
    }
}

// Imagen decorativa
@Composable
fun HomeImage(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.iconhm2),
        contentDescription = stringResource(R.string.hangman_image),
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun PlayerNameField(
    name: String,
    isError: Boolean,
    onNameChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = name,
        onValueChange = onNameChange,
        singleLine = true,
        isError = isError,
        label = { Text(stringResource(R.string.player_name)) },
        supportingText = {
            if (isError) Text(stringResource(R.string.name_required))
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = MaterialTheme.colorScheme.onBackground,
            focusedTextColor = MaterialTheme.colorScheme.onBackground,
            unfocusedTextColor = MaterialTheme.colorScheme.onBackground
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun CategorySelector(
    selected: Category,
    onSelect: (Category) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background),
        border = BorderStroke(3.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.category),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp
            )
            Category.entries.forEach { option ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = option == selected,
                            onClick = { onSelect(option) },
                            role = Role.RadioButton
                        )
                ) {
                    RadioButton(
                        selected = option == selected,
                        onClick = null,
                        colors = RadioButtonDefaults.colors(
                            selectedColor = MaterialTheme.colorScheme.primary,
                            unselectedColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                    Text(
                        text = stringResource(categoryLabel(option)),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DifficultyDropdown(
    selected: Difficulty,
    onSelect: (Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = stringResource(difficultyLabel(selected)),
            onValueChange = { },
            readOnly = true,
            label = { Text(stringResource(R.string.difficulty)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onBackground,
                focusedTextColor = MaterialTheme.colorScheme.onBackground,
                unfocusedTextColor = MaterialTheme.colorScheme.onBackground
            ),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Difficulty.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(difficultyLabel(option)),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

// Textos de cada valor de los enum (así van en strings.xml y se traducen)
@StringRes
fun categoryLabel(category: Category): Int = when (category) {
    Category.PAISES -> R.string.category_countries
    Category.COMIDA -> R.string.category_food
    Category.TECNOLOGIA -> R.string.category_tech
}

@StringRes
fun difficultyLabel(difficulty: Difficulty): Int = when (difficulty) {
    Difficulty.FACIL -> R.string.difficulty_easy
    Difficulty.NORMAL -> R.string.difficulty_normal
    Difficulty.DIFICIL -> R.string.difficulty_hard
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AhorcadoTheme(darkTheme = false) {
        HomeScreen(onStart = { _, _, _ -> })
    }
}

// Preview en modo oscuro
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenDarkPreview() {
    AhorcadoTheme(darkTheme = true) {
        HomeScreen(onStart = { _, _, _ -> })
    }
}