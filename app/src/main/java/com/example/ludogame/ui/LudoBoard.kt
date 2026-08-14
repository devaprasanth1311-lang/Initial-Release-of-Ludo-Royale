package com.example.ludogame.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludogame.game.*
import com.example.ludogame.utils.BoardData
import com.example.ludogame.utils.Constants

@Composable
fun LudoBoard(
    gameState: GameState,
    onPieceClick: (Piece) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .shadow(12.dp, RoundedCornerShape(8.dp))
            .background(Color.White)
            .border(4.dp, Color.Black, RoundedCornerShape(8.dp))
    ) {
        val cellSize = maxWidth / 15

        // 1. Draw Grid
        Column {
            for (row in 0 until 15) {
                Row {
                    for (col in 0 until 15) {
                        LudoCell(
                            row = row,
                            col = col,
                            gameState = gameState,
                            modifier = Modifier.size(cellSize),
                            onClick = { /* Cell click could be used for other interactions */ }
                        )
                    }
                }
            }
        }

        // 2. Overlay Pieces
        val allPieces = gameState.players.flatMap { it.pieces }
        val piecesOnBoard = allPieces.filter { it.status != PieceStatus.FINISHED }

        val positionGroups = piecesOnBoard.groupBy { getPieceCoordinates(it) }

        positionGroups.forEach { (coords, pieces) ->
            if (coords != null) {
                val (row, col) = coords
                pieces.forEachIndexed { index, piece ->
                    val stackOffset = if (pieces.size > 1) {
                        val angle = (index * 360f / pieces.size).toDouble()
                        val radius = cellSize.value * 0.2f
                        Pair(
                            (Math.cos(Math.toRadians(angle)) * radius).dp,
                            (Math.sin(Math.toRadians(angle)) * radius).dp
                        )
                    } else {
                        Pair(0.dp, 0.dp)
                    }

                    val animX by animateDpAsState(
                        targetValue = cellSize * col + stackOffset.first,
                        animationSpec = tween(durationMillis = 300)
                    )
                    val animY by animateDpAsState(
                        targetValue = cellSize * row + stackOffset.second,
                        animationSpec = tween(durationMillis = 300)
                    )

                    val isMovable = gameState.isDiceRolled && 
                                    piece.color == gameState.currentTurnColor && 
                                    GameLogic.canMove(piece, gameState.diceValue)

                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .offset(x = animX, y = animY),
                        contentAlignment = Alignment.Center
                    ) {
                        PieceView(
                            piece = piece,
                            isMovable = isMovable,
                            onClick = { onPieceClick(piece) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LudoCell(
    row: Int,
    col: Int,
    gameState: GameState,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val backgroundColor = getCellBackgroundColor(row, col)
    val isSafe = BoardData.isSafeCell(row, col)

    Box(
        modifier = modifier
            .background(backgroundColor)
            .border(0.5.dp, Color.Gray.copy(alpha = 0.3f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isSafe) {
            Text(
                text = "🛡️", // Shield for safe cells
                fontSize = 10.sp,
                color = Color.Black.copy(alpha = 0.5f)
            )
        }
        
        if (row in 6..8 && col in 6..8) {
             FinishCell(row, col, gameState)
        }
    }
}

@Composable
fun FinishCell(row: Int, col: Int, gameState: GameState) {
    val color = when {
        row == 6 && col == 7 -> Constants.GreenPrimary
        row == 7 && col == 8 -> Constants.YellowAccent
        row == 8 && col == 7 -> Constants.BlueAccent
        row == 7 && col == 6 -> Constants.RedPrimary
        row == 7 && col == 7 -> Color.White
        else -> Color.Transparent
    }
    
    val finishedCount = when {
        row == 6 && col == 7 -> gameState.players.find { it.color == PlayerColor.GREEN }?.pieces?.count { it.status == PieceStatus.FINISHED } ?: 0
        row == 7 && col == 8 -> gameState.players.find { it.color == PlayerColor.YELLOW }?.pieces?.count { it.status == PieceStatus.FINISHED } ?: 0
        row == 8 && col == 7 -> gameState.players.find { it.color == PlayerColor.BLUE }?.pieces?.count { it.status == PieceStatus.FINISHED } ?: 0
        row == 7 && col == 6 -> gameState.players.find { it.color == PlayerColor.RED }?.pieces?.count { it.status == PieceStatus.FINISHED } ?: 0
        else -> -1
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color),
        contentAlignment = Alignment.Center
    ) {
        if (finishedCount >= 0) {
            Text(
                text = "$finishedCount/4",
                fontSize = 8.sp,
                fontWeight = FontWeight.Black,
                color = if (finishedCount > 0) Color.White else Color.Black.copy(alpha = 0.3f)
            )
        } else if (row == 7 && col == 7) {
            Text("🏆", fontSize = 12.sp)
        }
    }
}

fun getCellBackgroundColor(row: Int, col: Int): Color {
    // Home Areas - More opaque and vibrant
    if (row in 0..5 && col in 0..5) return Constants.RedPrimary
    if (row in 0..5 && col in 9..14) return Constants.GreenPrimary
    if (row in 9..14 && col in 9..14) return Constants.YellowAccent
    if (row in 9..14 && col in 0..5) return Constants.BlueAccent

    // Center area (Home stretches and finish)
    if (row == 7 && col in 1..5) return Constants.RedPrimary
    if (col == 7 && row in 1..5) return Constants.GreenPrimary
    if (row == 7 && col in 9..13) return Constants.YellowAccent
    if (col == 7 && row in 9..13) return Constants.BlueAccent

    // Start Cells
    if (row == 6 && col == 1) return Constants.RedPrimary
    if (row == 1 && col == 8) return Constants.GreenPrimary
    if (row == 8 && col == 13) return Constants.YellowAccent
    if (row == 13 && col == 6) return Constants.BlueAccent

    return Color.White
}

fun getPieceCoordinates(piece: Piece): Pair<Int, Int>? {
    return when (piece.status) {
        PieceStatus.HOME -> {
            val base = when (piece.color) {
                PlayerColor.RED -> Pair(1, 1)
                PlayerColor.GREEN -> Pair(1, 10)
                PlayerColor.YELLOW -> Pair(10, 10)
                PlayerColor.BLUE -> Pair(10, 1)
            }
            val offset = when (piece.id) {
                0 -> Pair(1, 1)
                1 -> Pair(1, 3)
                2 -> Pair(3, 1)
                3 -> Pair(3, 3)
                else -> Pair(0, 0)
            }
            Pair(base.first + offset.first, base.second + offset.second)
        }
        PieceStatus.ACTIVE, PieceStatus.SAFE -> {
            BoardData.commonPath.getOrNull(piece.positionIndex)
        }
        PieceStatus.FINAL_PATH -> {
            BoardData.getHomeStretch(piece.color).getOrNull(piece.positionIndex)
        }
        else -> null
    }
}
