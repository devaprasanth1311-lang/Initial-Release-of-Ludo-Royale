package com.example.ludogame.game

enum class PieceStatus {
    HOME,
    ACTIVE,
    SAFE,
    FINAL_PATH,
    FINISHED
}

data class Piece(
    val id: Int,
    val color: PlayerColor,
    val positionIndex: Int = -1, // -1 means in HOME
    val stepsTaken: Int = 0,
    val status: PieceStatus = PieceStatus.HOME
)
