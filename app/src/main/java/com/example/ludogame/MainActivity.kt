package com.example.ludogame

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ludogame.game.*
import com.example.ludogame.navigation.Screen
import com.example.ludogame.ui.*
import com.example.ludogame.ui.components.ConfettiEffect
import com.example.ludogame.ui.theme.LudoGameTheme
import kotlinx.coroutines.delay
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LudoGameTheme {
                val navController = rememberNavController()
                val haptic = LocalHapticFeedback.current
                val scope = rememberCoroutineScope()
                var gameState by remember { mutableStateOf(GameState()) }
                
                // Settings State
                var soundEnabled by remember { mutableStateOf(true) }
                var vibrationEnabled by remember { mutableStateOf(true) }

                NavHost(navController = navController, startDestination = Screen.Splash.route) {
                    composable(Screen.Splash.route) {
                        SplashScreen(onTimeout = {
                            navController.navigate(Screen.Menu.route) {
                                popUpTo(Screen.Splash.route) { inclusive = true }
                            }
                        })
                    }
                    composable(Screen.Menu.route) {
                        MenuScreen(
                            onLocalPlayClick = { navController.navigate(Screen.Lobby.route) },
                            onQuickPlayClick = { 
                                val players = listOf(
                                    Player(name = "You", color = PlayerColor.RED),
                                    Player(name = "Computer", color = PlayerColor.GREEN, isComputer = true)
                                )
                                gameState = GameState(players = players, status = GameStatus.PLAYING)
                                navController.navigate(Screen.Game.route)
                            },
                            onSettingsClick = { navController.navigate("settings") }
                        )
                    }
                    composable("settings") {
                        SettingsScreen(
                            onBack = { navController.popBackStack() },
                            soundEnabled = soundEnabled,
                            onSoundToggle = { soundEnabled = it },
                            vibrationEnabled = vibrationEnabled,
                            onVibrationToggle = { vibrationEnabled = it }
                        )
                    }
                    composable(Screen.Lobby.route) {
                        LobbyScreen(
                            onStartGame = { p1Name, p2Name ->
                                val players = listOf(
                                    Player(name = p1Name, color = PlayerColor.RED),
                                    Player(name = p2Name, color = PlayerColor.GREEN)
                                )
                                gameState = GameState(
                                    players = players,
                                    status = GameStatus.PLAYING,
                                    currentTurnColor = PlayerColor.RED
                                )
                                navController.navigate(Screen.Game.route)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(Screen.Game.route) {
                        val currentPlayer = gameState.players.find { it.color == gameState.currentTurnColor }!!
                        
                        // Computer Logic
                        LaunchedEffect(gameState.currentTurnColor, gameState.status) {
                            if (currentPlayer.isComputer && gameState.status == GameStatus.PLAYING) {
                                delay(1000)
                                if (!gameState.isDiceRolled && !gameState.isDiceRolling) {
                                    handleDiceRollWithAnimation(gameState, { gameState = it }, scope)
                                } else if (gameState.isDiceRolled) {
                                    delay(1000)
                                    GameLogic.getComputerMove(currentPlayer, gameState.diceValue)?.let { piece ->
                                        gameState = GameLogic.movePiece(gameState, piece, gameState.diceValue)
                                    }
                                }
                            }
                        }

                        GameScreen(
                            gameState = gameState,
                            onRollClick = { 
                                handleDiceRollWithAnimation(gameState, { gameState = it }, scope)
                            },
                            onPieceClick = { piece ->
                                gameState = GameLogic.movePiece(gameState, piece, gameState.diceValue)
                                if (gameState.status == GameStatus.FINISHED) {
                                    navController.navigate(Screen.GameOver.route)
                                }
                            },
                            onMenuClick = {
                                navController.navigate(Screen.Menu.route) {
                                    popUpTo(Screen.Menu.route) { inclusive = true }
                                }
                            }
                        )
                        
                        if (gameState.message.contains("Finished") || gameState.status == GameStatus.FINISHED) {
                            ConfettiEffect()
                        }
                    }
                    composable(Screen.GameOver.route) {
                        gameState.winner?.let { winner ->
                            GameOverScreen(
                                winner = winner,
                                players = gameState.players,
                                onPlayAgain = {
                                    val resetPlayers = gameState.players.map { 
                                        it.copy(
                                            pieces = List(4) { id -> Piece(id, it.color) },
                                            isWinner = false,
                                            consecutiveSixes = 0
                                        )
                                    }
                                    gameState = GameState(
                                        players = resetPlayers,
                                        status = GameStatus.PLAYING,
                                        currentTurnColor = PlayerColor.RED
                                    )
                                    navController.navigate(Screen.Game.route) {
                                        popUpTo(Screen.Menu.route)
                                    }
                                },
                                onMainMenu = {
                                    navController.navigate(Screen.Menu.route) {
                                        popUpTo(Screen.Menu.route) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    private fun handleDiceRollWithAnimation(
        currentGameState: GameState, 
        onStateUpdate: (GameState) -> Unit,
        scope: kotlinx.coroutines.CoroutineScope
    ) {
        if (currentGameState.isDiceRolling || currentGameState.isDiceRolled) return
        
        scope.launch {
            onStateUpdate(currentGameState.copy(isDiceRolling = true))
            delay(600) // Match the Dice component's animation delay
            
            val currentPlayer = currentGameState.players.find { it.color == currentGameState.currentTurnColor }!!
            val roll = GameLogic.rollDice(currentPlayer)
            
            // 3-Sixes Rule
            val newConsecutiveSixes = if (roll == 6) currentPlayer.consecutiveSixes + 1 else 0
            
            if (newConsecutiveSixes == 3) {
                val nextTurn = GameLogic.getNextTurn(currentGameState.currentTurnColor, currentGameState.players)
                val updatedPlayers = currentGameState.players.map { 
                    if (it.color == currentGameState.currentTurnColor) it.copy(consecutiveSixes = 0, consecutiveNonSixRolls = 0) 
                    else it 
                }
                onStateUpdate(currentGameState.copy(
                    players = updatedPlayers,
                    diceValue = 6,
                    isDiceRolled = false,
                    isDiceRolling = false,
                    currentTurnColor = nextTurn,
                    message = "Three 6s! Turn skipped."
                ))
            } else {
                val updatedPlayers = currentGameState.players.map { p ->
                    if (p.color == currentGameState.currentTurnColor) {
                        p.copy(
                            consecutiveSixes = newConsecutiveSixes,
                            consecutiveNonSixRolls = if (roll == 6) 0 else p.consecutiveNonSixRolls + 1
                        )
                    } else p
                }
                
                val movablePieces = GameLogic.getMovablePieces(currentPlayer, roll)
                
                if (movablePieces.isEmpty()) {
                    val nextTurn = GameLogic.getNextTurn(currentGameState.currentTurnColor, updatedPlayers)
                    onStateUpdate(currentGameState.copy(
                        players = updatedPlayers,
                        diceValue = roll,
                        isDiceRolled = false,
                        isDiceRolling = false,
                        currentTurnColor = nextTurn,
                        message = "Rolled a $roll. No moves possible!"
                    ))
                } else if (movablePieces.size == 1) {
                    val tempState = currentGameState.copy(
                        players = updatedPlayers,
                        diceValue = roll,
                        isDiceRolled = true,
                        isDiceRolling = false
                    )
                    onStateUpdate(GameLogic.movePiece(tempState, movablePieces[0], roll))
                } else {
                    onStateUpdate(currentGameState.copy(
                        players = updatedPlayers,
                        diceValue = roll,
                        isDiceRolled = true,
                        isDiceRolling = false,
                        message = "Rolled a $roll! Select a piece."
                    ))
                }
            }
        }
    }
}
