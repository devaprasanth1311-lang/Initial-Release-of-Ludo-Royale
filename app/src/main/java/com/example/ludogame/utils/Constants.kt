package com.example.ludogame.utils

import androidx.compose.ui.graphics.Color

object Constants {
    // Player Colors - More vibrant like Ludo King
    val RedPrimary = Color(0xFFFF4B2B)
    val RedDark = Color(0xFFB22222)
    val GreenPrimary = Color(0xFF00C853)
    val GreenDark = Color(0xFF006400)
    val YellowAccent = Color(0xFFFFD600)
    val YellowDark = Color(0xFFFFA000)
    val BlueAccent = Color(0xFF2979FF)
    val BlueDark = Color(0xFF00008B)
    
    val BoardBackground = Color(0xFFEFEFEF)
    val DarkText = Color(0xFF1A1A1A)
    val PrimaryBackground = Color(0xFF1A237E) // Deeper blue for professional feel
    val CardBackground = Color(0xFF283593)
    val GoldWinner = Color(0xFFFFD700)

    // Board Dimensions
    const val BOARD_SIZE = 15
    const val HOME_SIZE = 6
    const val PATH_LENGTH = 52
    
    // Game Rules
    const val MIN_USERNAME_LENGTH = 2
    const val MAX_USERNAME_LENGTH = 15
}
