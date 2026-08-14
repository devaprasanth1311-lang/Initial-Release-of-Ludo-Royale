package com.example.ludogame.game

enum class CellType {
    HOME,       // Inside the starting house
    START,      // The first cell outside home
    NORMAL,     // Regular path cells
    SAFE,       // Star/Safe cells
    FINAL_PATH, // Color-specific lane leading to finish
    FINISH      // The center home
}

data class BoardPosition(
    val x: Int,
    val y: Int,
    val type: CellType = CellType.NORMAL
)
