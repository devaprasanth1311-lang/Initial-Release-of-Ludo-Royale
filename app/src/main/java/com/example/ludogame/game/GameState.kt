package com.example.ludogame.game

enum class GameStatus {
    SETUP,
    PLAYING,
    FINISHED
}

data class GameState(
    val players: List<Player> = emptyList(),
    val currentTurnColor: PlayerColor = PlayerColor.RED,
    val diceValue: Int = 1,
    val isDiceRolled: Boolean = false,
    val isDiceRolling: Boolean = false,
    val status: GameStatus = GameStatus.SETUP,
    val winner: Player? = null,
    val message: String = ""
)
