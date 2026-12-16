# El Ahorcado

Aplicación Android del juego del ahorcado, realizada con:
- Kotlin 
- Jetpack Compose.

Proyecto 1º trimestre --> Programación Multimedia y Dispositivos Móviles (2º DAM).

## Cómo se juega

1. Escribe el nombre del jugador, elige una categoría (Países, Comida o Tecnología) y una dificultad (Fácil 8, Normal 6, Difícil 4).
2. Después, adivina la palabra letra a letra antes de agotar los intentos.
3. Cada fallo resta intentos y añade partes del ahorcado.
4. Si las pistas están activadas, la lupa revela una letra a cambio de uno de los intentos.
5. Al terminar las palabras de la partida se mostrará el resultado.

## Pantallas

- **Inicio**: nombre, categoría y dificultad.
- **Juego**: palabra oculta, teclado , intentos y puntuación.
- **Resultado**: puntuación y lista de palabras jugadas.
- **Ajustes**: tema oscuro, palabras por partida, pistas y mostrar categoría.

## Tecnologías

- Kotlin
- Jetpack Compose y Material 3
- Navigation Compose
- ViewModel y StateFlow

## Estructura del proyecto

    com.example.ahorcado
    ├── data/            constantes y palabras por categoría
    ├── data/model       Category y Difficulty
    ├── state            GameUiState y SettingsUiState
    ├── ui/navigation    AhorcadoScreen y AhorcadoApp
    ├── ui/screens       pantallas de la app
    ├── ui/theme         colores y tema claro/oscuro
    └── viewmodel        GameViewModel y SettingsViewModel

## Cómo ejecutarlo

1. Clona el repositorio:

        git clone https://github.com/AlbaMarm/HangedManGame.git

2. Abre la carpeta `HangedManGame` con Android Studio.
3. Espera a que Gradle sincronice.
4. Ejecuta la app (Run) en un emulador o en un móvil con la depuración USB activada.

## Autora

Alba Marmolejo Ramos ([@AlbaMarm](https://github.com/AlbaMarm))