package com.example.ludogame.game

import com.example.ludogame.utils.BoardData

object GameLogic {
    
    fun rollDice(player: Player): Int {
        // Pity system: Guarantee a 6 if the player hasn't rolled one in 9 consecutive tries
        return if (player.consecutiveNonSixRolls >= 9) {
            6
        } else {
            (1..6).random()
        }
    }

    fun getNextTurn(currentColor: PlayerColor, players: List<Player>): PlayerColor {
        val colors = players.map { it.color }
        val currentIndex = colors.indexOf(currentColor)
        val nextIndex = (currentIndex + 1) % colors.size
        return colors[nextIndex]
    }

    fun canMove(piece: Piece, diceValue: Int): Boolean {
        if (piece.status == PieceStatus.FINISHED) return false
        if (piece.status == PieceStatus.HOME) return diceValue == 6
        return piece.stepsTaken + diceValue <= 58
    }

    fun getMovablePieces(player: Player, diceValue: Int): List<Piece> {
        return player.pieces.filter { canMove(it, diceValue) }
    }

    fun movePiece(gameState: GameState, piece: Piece, diceValue: Int): GameState {
        if (piece.color != gameState.currentTurnColor || !gameState.isDiceRolled) return gameState
        if (!canMove(piece, diceValue)) return gameState

        var nextStepsTaken = piece.stepsTaken
        var nextStatus = piece.status
        var nextPositionIndex = piece.positionIndex
        var extraTurn = diceValue == 6
        var captured = false
        var reachedFinish = false

        if (piece.status == PieceStatus.HOME) {
            if (diceValue == 6) {
                nextStatus = PieceStatus.SAFE
                nextStepsTaken = 1
                nextPositionIndex = BoardData.getStartPointIndex(piece.color)
            }
        } else {
            val totalSteps = piece.stepsTaken + diceValue
            if (totalSteps == 58) {
                nextStatus = PieceStatus.FINISHED
                nextStepsTaken = 58
                nextPositionIndex = -1
                extraTurn = true
                reachedFinish = true
            } else {
                nextStepsTaken = totalSteps
                if (nextStepsTaken <= 52) {
                    nextPositionIndex = (BoardData.getStartPointIndex(piece.color) + nextStepsTaken - 1) % 52
                    val coords = BoardData.commonPath[nextPositionIndex]
                    nextStatus = if (BoardData.isSafeCell(coords.first, coords.second)) PieceStatus.SAFE else PieceStatus.ACTIVE
                } else {
                    nextStatus = PieceStatus.FINAL_PATH
                    nextPositionIndex = nextStepsTaken - 53
                }
            }
        }

        var updatedPlayers = gameState.players.map { player ->
            if (player.color == piece.color) {
                val updatedPieces = player.pieces.map { p ->
                    if (p.id == piece.id) p.copy(status = nextStatus, stepsTaken = nextStepsTaken, positionIndex = nextPositionIndex)
                    else p
                }
                player.copy(pieces = updatedPieces)
            } else {
                // Check for capture (only if landing in ACTIVE cell)
                if (nextStatus == PieceStatus.ACTIVE) {
                    val updatedPieces = player.pieces.map { p ->
                        if (p.status == PieceStatus.ACTIVE && p.positionIndex == nextPositionIndex) {
                            captured = true
                            p.copy(status = PieceStatus.HOME, stepsTaken = 0, positionIndex = -1)
                        } else p
                    }
                    player.copy(pieces = updatedPieces)
                } else player
            }
        }

        if (captured) extraTurn = true
        
        val currentPlayer = updatedPlayers.find { it.color == piece.color }!!
        val isWinner = currentPlayer.pieces.all { it.status == PieceStatus.FINISHED }
        if (isWinner) {
            updatedPlayers = updatedPlayers.map { if (it.color == piece.color) it.copy(isWinner = true) else it }
        }

        val nextTurn = if ((extraTurn || captured) && !isWinner) gameState.currentTurnColor 
                       else getNextTurn(gameState.currentTurnColor, updatedPlayers)

        return gameState.copy(
            players = updatedPlayers,
            currentTurnColor = nextTurn,
            isDiceRolled = false,
            status = if (isWinner) GameStatus.FINISHED else GameStatus.PLAYING,
            winner = if (isWinner) currentPlayer else null,
            message = when {
                captured -> "Captured! Extra Turn"
                isWinner -> "${currentPlayer.name} Wins!"
                reachedFinish -> "Token Finished! Extra Turn"
                extraTurn -> "Roll Again!"
                else -> ""
            }
        )
    }

    fun getComputerMove(player: Player, diceValue: Int): Piece? {
        val movablePieces = player.pieces.filter { canMove(it, diceValue) }
        if (movablePieces.isEmpty()) return null
        
        // Simple AI priority: Capture > Move Active > Get out of Home
        return movablePieces.find { it.status == PieceStatus.ACTIVE } // Simple heuristic
            ?: movablePieces.find { it.status == PieceStatus.HOME }
            ?: movablePieces.random()
    }
}
