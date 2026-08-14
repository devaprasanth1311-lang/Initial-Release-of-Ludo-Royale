package com.example.ludogame.utils

import com.example.ludogame.game.BoardPosition
import com.example.ludogame.game.CellType
import com.example.ludogame.game.PlayerColor

object BoardData {
    
    val commonPath = listOf(
        Pair(6, 0), Pair(6, 1), Pair(6, 2), Pair(6, 3), Pair(6, 4), Pair(6, 5),
        Pair(5, 6), Pair(4, 6), Pair(3, 6), Pair(2, 6), Pair(1, 6), Pair(0, 6),
        Pair(0, 7),
        Pair(0, 8), Pair(1, 8), Pair(2, 8), Pair(3, 8), Pair(4, 8), Pair(5, 8),
        Pair(6, 9), Pair(6, 10), Pair(6, 11), Pair(6, 12), Pair(6, 13), Pair(6, 14),
        Pair(7, 14),
        Pair(8, 14), Pair(8, 13), Pair(8, 12), Pair(8, 11), Pair(8, 10), Pair(8, 9),
        Pair(9, 8), Pair(10, 8), Pair(11, 8), Pair(12, 8), Pair(13, 8), Pair(14, 8),
        Pair(14, 7),
        Pair(14, 6), Pair(13, 6), Pair(12, 6), Pair(11, 6), Pair(10, 6), Pair(9, 6),
        Pair(8, 5), Pair(8, 4), Pair(8, 3), Pair(8, 2), Pair(8, 1), Pair(8, 0),
        Pair(7, 0)
    )

    fun getHomeStretch(color: PlayerColor): List<Pair<Int, Int>> {
        return when (color) {
            PlayerColor.RED -> (1..5).map { Pair(7, it) }
            PlayerColor.GREEN -> (1..5).map { Pair(it, 7) }
            PlayerColor.YELLOW -> (13 downTo 9).map { Pair(7, it) }
            PlayerColor.BLUE -> (13 downTo 9).map { Pair(it, 7) }
        }
    }

    fun getStartPointIndex(color: PlayerColor): Int {
        return when (color) {
            PlayerColor.RED -> 1    // (6, 1)
            PlayerColor.GREEN -> 14  // (1, 8)
            PlayerColor.YELLOW -> 27 // (8, 13)
            PlayerColor.BLUE -> 40  // (13, 6)
        }
    }

    fun isSafeCell(x: Int, y: Int): Boolean {
        val safePoints = listOf(
            Pair(6, 1), Pair(1, 8), Pair(8, 13), Pair(13, 6), // Start points
            Pair(8, 2), Pair(2, 6), Pair(6, 12), Pair(12, 8)  // Star points
        )
        return safePoints.contains(Pair(x, y))
    }
}
