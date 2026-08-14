package com.example.ludogame.game

enum class PlayerColor {
    RED, GREEN, YELLOW, BLUE
}

data class Player(
    val name: String,
    val color: PlayerColor,
    val pieces: List<Piece> = List(4) { Piece(it, color) },
    val isWinner: Boolean = false,
    val captures: Int = 0,
    val sixesRolled: Int = 0,
    val consecutiveNonSixRolls: Int = 0,
    val consecutiveSixes: Int = 0,
    val isComputer: Boolean = false
)
