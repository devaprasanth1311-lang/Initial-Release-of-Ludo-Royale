package com.example.ludogame.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Menu : Screen("menu")
    object Lobby : Screen("lobby")
    object Game : Screen("game")
    object GameOver : Screen("game_over")
}
