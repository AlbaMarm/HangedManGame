package com.example.ahorcado.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ahorcado.ui.screens.GameScreen
import com.example.ahorcado.ui.screens.HomeScreen
import com.example.ahorcado.ui.screens.ResultScreen
import com.example.ahorcado.ui.screens.SettingsScreen
import com.example.ahorcado.viewmodel.GameViewModel
import com.example.ahorcado.viewmodel.SettingsViewModel
import com.example.ahorcado.R
import com.example.ahorcado.ui.theme.TitleFont

@OptIn(ExperimentalMaterial3Api::class) // aviso para el compilador
@Composable
fun AhorcadoApp(
    settingsViewModel: SettingsViewModel,
    viewModel: GameViewModel = viewModel(),
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val settings by settingsViewModel.uiState.collectAsState()
    var pendingDestination by rememberSaveable { mutableStateOf<String?>(null) }
    val inGame = currentRoute?.startsWith(AhorcadoScreen.Juego.name) == true

    val titleRes = when {
        currentRoute == AhorcadoScreen.Ajustes.name -> R.string.settings_title
        currentRoute?.startsWith(AhorcadoScreen.Juego.name) == true -> R.string.game_title
        currentRoute?.startsWith(AhorcadoScreen.Resultado.name) == true -> R.string.result_title
        else -> R.string.home_title
    }

    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.background,
        unselectedIconColor = MaterialTheme.colorScheme.onBackground,
        indicatorColor = MaterialTheme.colorScheme.primary
    )

    // si salir mientras juego, aviso previo
    pendingDestination?.let { destination ->
        AlertDialog(
            onDismissRequest = { pendingDestination = null },
            title = { Text(stringResource(R.string.leave_title)) },
            text = { Text(stringResource(R.string.leave_text)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDestination = null
                    if (destination == AhorcadoScreen.Inicio.name) {
                        navController.popBackStack(AhorcadoScreen.Inicio.name, inclusive = false)
                    } else {
                        navController.navigate(destination)
                    }
                }) { Text(stringResource(R.string.leave_yes)) }
            },
            dismissButton = {
                TextButton(onClick = { pendingDestination = null }) {
                    Text(stringResource(R.string.leave_no))
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(titleRes),
                        fontFamily = TitleFont
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    titleContentColor = MaterialTheme.colorScheme.onBackground
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.secondary) {
                NavigationBarItem(
                    selected = currentRoute != AhorcadoScreen.Ajustes.name,
                    onClick = {
                        // Volver a Inicio -->
                        if (inGame) {
                            pendingDestination = AhorcadoScreen.Inicio.name
                        } else {
                            navController.popBackStack(AhorcadoScreen.Inicio.name, inclusive = false)
                        }
                    },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = stringResource(R.string.play)) },
                    colors = itemColors
                )
                NavigationBarItem(
                    selected = currentRoute == AhorcadoScreen.Ajustes.name,
                    onClick = {
                        if (inGame) {
                            pendingDestination = AhorcadoScreen.Ajustes.name
                        } else if (currentRoute != AhorcadoScreen.Ajustes.name) {
                            navController.navigate(AhorcadoScreen.Ajustes.name)
                        }
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.settings_title)) },
                    colors = itemColors
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AhorcadoScreen.Inicio.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(route = AhorcadoScreen.Inicio.name) {
                HomeScreen(
                    onStart = { nombre, categoria, dificultad ->
                        // Como en Cupcake: primero se le pasan los datos al ViewModel...
                        viewModel.startGame(categoria, dificultad, settings.wordsPerGame)
                        // ...y luego se navega, con los argumentos en la ruta
                        navController.navigate(
                            "${AhorcadoScreen.Juego.name}/$nombre/${categoria.name}/${dificultad.name}"
                        )
                    }
                )
            }
            composable(
                route = "${AhorcadoScreen.Juego.name}/{jugador}/{categoria}/{dificultad}",
                arguments = listOf(
                    navArgument("jugador") { type = NavType.StringType },
                    navArgument("categoria") { type = NavType.StringType },
                    navArgument("dificultad") { type = NavType.StringType }
                )
            ) { entry ->
                val jugador = entry.arguments?.getString("jugador") ?: ""
                GameScreen(
                    showCategory = settings.showCategory,
                    hintsEnabled = settings.hintsEnabled,
                    onGameOver = { score ->
                        navController.navigate("${AhorcadoScreen.Resultado.name}/$jugador/$score") {
                            popUpTo(AhorcadoScreen.Inicio.name) // al volver atrás no regresas a la partida terminada
                        }
                    },
                    onAbandon = {
                        navController.popBackStack(AhorcadoScreen.Inicio.name, inclusive = false)
                    },
                    gameViewModel = viewModel
                )
            }
            composable(
                route = "${AhorcadoScreen.Resultado.name}/{jugador}/{puntuacion}",
                arguments = listOf(
                    navArgument("jugador") { type = NavType.StringType },
                    navArgument("puntuacion") { type = NavType.IntType }
                )
            ) { entry ->
                val jugador = entry.arguments?.getString("jugador") ?: ""
                val puntuacion = entry.arguments?.getInt("puntuacion") ?: 0
                val gameState by viewModel.uiState.collectAsState()

                ResultScreen(
                    playerName = jugador,
                    score = puntuacion,
                    playedWords = gameState.playedWords,
                    onPlayAgain = {
                        navController.popBackStack(AhorcadoScreen.Inicio.name, inclusive = false)
                    }
                )
            }
            composable(route = AhorcadoScreen.Ajustes.name) {
                SettingsScreen(settingsViewModel = settingsViewModel)
            }
        }
    }
}