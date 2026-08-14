package com.example.ludogame.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.ludogame.game.Piece
import com.example.ludogame.game.PlayerColor
import com.example.ludogame.utils.Constants

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.Alignment

@Composable
fun PieceView(
    piece: Piece,
    isMovable: Boolean = false,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val (primary, dark) = when (piece.color) {
        PlayerColor.RED -> Constants.RedPrimary to Constants.RedDark
        PlayerColor.GREEN -> Constants.GreenPrimary to Constants.GreenDark
        PlayerColor.YELLOW -> Constants.YellowAccent to Constants.YellowDark
        PlayerColor.BLUE -> Constants.BlueAccent to Constants.BlueDark
    }

    val borderStroke = if (isMovable) 3.dp else 1.dp
    val borderColor = if (isMovable) Color.White else Color.Black.copy(alpha = 0.4f)

    Box(
        modifier = modifier
            .size(24.dp)
            .shadow(if (isMovable) 8.dp else 4.dp, CircleShape)
            .clip(CircleShape)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(primary, dark)
                )
            )
            .border(borderStroke, borderColor, CircleShape)
            .clickable(enabled = isMovable) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        // Inner circle for 3D effect
        Box(
            modifier = Modifier
                .size(12.dp)
                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
        )
    }
}
