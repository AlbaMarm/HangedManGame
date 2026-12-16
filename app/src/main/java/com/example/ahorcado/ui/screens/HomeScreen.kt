package com.example.ahorcado.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ahorcado.R
import com.example.ahorcado.data.model.Category
import com.example.ahorcado.data.model.Difficulty
import com.example.ahorcado.ui.theme.Crema
import com.example.ahorcado.ui.theme.Marron
import com.example.ahorcado.ui.theme.Naranja
import com.example.ahorcado.ui.theme.NaranjaOscuro

@Composable
fun HomeScreen(
    onStart: (String, Category, Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    // El estado vive aquí y sobrevive a la rotación
    var playerName by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf(Category.PAISES) }
    var difficulty by rememberSaveable { mutableStateOf(Difficulty.NORMAL) }
    var showError by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Crema)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(R.string.app_title),
            fontSize = 36.sp,
            color = Marron,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        PlayerNameField(
            name = playerName,
            isError = showError && playerName.isBlank(),
            onNameChange = {
                // La barra "/" rompería la ruta de navegación
                playerName = it.filter { c -> c != '/' }
                showError = false
            }
        )

        CategorySelector(
            selected = category,
            onSelect = { category = it }
        )

        DifficultyDropdown(
            selected = difficulty,
            onSelect = { difficulty = it }
        )

        Button(
            onClick = {
                if (playerName.isBlank()) {
                    showError = true
                } else {
                    onStart(playerName.trim(), category, difficulty)
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Naranja, contentColor = Marron),
            border = BorderStroke(3.dp, Marron),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.play))
        }
    }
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
            focusedBorderColor = NaranjaOscuro,
            unfocusedBorderColor = Marron,
            focusedLabelColor = NaranjaOscuro,
            unfocusedLabelColor = Marron,
            focusedTextColor = Marron,
            unfocusedTextColor = Marron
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
        colors = CardDefaults.cardColors(containerColor = Crema),
        border = BorderStroke(3.dp, Marron)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = stringResource(R.string.category),
                color = Marron,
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
                            selectedColor = NaranjaOscuro,
                            unselectedColor = Marron
                        )
                    )
                    Text(
                        text = stringResource(categoryLabel(option)),
                        color = Marron,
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
                focusedBorderColor = NaranjaOscuro,
                unfocusedBorderColor = Marron,
                focusedLabelColor = NaranjaOscuro,
                unfocusedLabelColor = Marron,
                focusedTextColor = Marron,
                unfocusedTextColor = Marron
            ),
            modifier = Modifier
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = Crema
        ) {
            Difficulty.entries.forEach { option ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(difficultyLabel(option)),
                            color = Marron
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
    MaterialTheme {
        HomeScreen(onStart = { _, _, _ -> })
    }
}