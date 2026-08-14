package com.example.ludogame.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludogame.game.GameState
import com.example.ludogame.game.Piece
import com.example.ludogame.game.PlayerColor
import com.example.ludogame.utils.Constants
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer

@Composable
fun GameScreen(
    gameState: GameState = GameState(),
    onRollClick: () -> Unit = {},
    onPieceClick: (Piece) -> Unit = {},
    onMenuClick: () -> Unit = {}
) {
    var currentEmoji by remember { mutableStateOf<String?>(null) }
    var showMenu by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(currentEmoji) {
        if (currentEmoji != null) {
            delay(2000)
            currentEmoji = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Constants.PrimaryBackground, Color(0xFF0D1217))
                )
            )
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            topBar = { GameHeader() }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .padding(paddingValues)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // TOP DICE AREA (For Player 2 / Green)
                DiceArea(
                    playerColor = PlayerColor.GREEN,
                    currentTurnColor = gameState.currentTurnColor,
                    diceValue = gameState.diceValue,
                    isRolling = gameState.isDiceRolling && gameState.currentTurnColor == PlayerColor.GREEN,
                    isDiceRolled = gameState.isDiceRolled,
                    onRoll = onRollClick,
                    onEmojiSelected = { currentEmoji = it; haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                    currentEmoji = if (gameState.currentTurnColor == PlayerColor.GREEN) currentEmoji else null,
                    modifier = Modifier.graphicsLayer { rotationZ = 180f }
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { showMenu = true }) {
                            Text("⚙", color = Color.White, fontSize = 24.sp)
                        }
                        
                        TurnIndicator(
                            playerColor = gameState.currentTurnColor,
                            playerName = gameState.players.find { it.color == gameState.currentTurnColor }?.name ?: "Player"
                        )
                        
                        Spacer(modifier = Modifier.width(48.dp))
                    }
                    
                    if (gameState.message.isNotEmpty()) {
                        Text(
                            text = gameState.message,
                            color = Color.White.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }

                LudoBoard(
                    gameState = gameState,
                    onPieceClick = onPieceClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )

                // BOTTOM DICE AREA (For Player 1 / Red)
                DiceArea(
                    playerColor = PlayerColor.RED,
                    currentTurnColor = gameState.currentTurnColor,
                    diceValue = gameState.diceValue,
                    isRolling = gameState.isDiceRolling && gameState.currentTurnColor == PlayerColor.RED,
                    isDiceRolled = gameState.isDiceRolled,
                    onRoll = onRollClick,
                    onEmojiSelected = { currentEmoji = it; haptic.performHapticFeedback(HapticFeedbackType.LongPress) },
                    currentEmoji = if (gameState.currentTurnColor == PlayerColor.RED) currentEmoji else null
                )
            }
        }

        if (showMenu) {
            PauseDialog(
                onResume = { showMenu = false },
                onExit = onMenuClick
            )
        }
    }
}

@Composable
fun DiceArea(
    playerColor: PlayerColor,
    currentTurnColor: PlayerColor,
    diceValue: Int,
    isRolling: Boolean,
    isDiceRolled: Boolean,
    onRoll: () -> Unit,
    onEmojiSelected: (String) -> Unit,
    currentEmoji: String?,
    modifier: Modifier = Modifier
) {
    val isActive = playerColor == currentTurnColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.alpha(if (isActive) 1f else 0.3f)
        ) {
            EmojiPicker(onEmojiSelected = { if (isActive) onEmojiSelected(it) })
            
            Spacer(modifier = Modifier.width(32.dp))

            Dice(
                value = diceValue,
                isRolling = isRolling,
                onRoll = { 
                    if (isActive && !isDiceRolled && !isRolling) {
                        onRoll() 
                    }
                }
            )
            
            Spacer(modifier = Modifier.width(32.dp))
            
            AnimatedVisibility(
                visible = currentEmoji != null,
                enter = scaleIn() + fadeIn(),
                exit = scaleOut() + fadeOut()
            ) {
                Text(currentEmoji ?: "", fontSize = 40.sp)
            }
        }
    }
}

@Composable
fun EmojiPicker(onEmojiSelected: (String) -> Unit) {
    val emojis = listOf("😂", "🔥", "👏", "😱", "😡")
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Text("😊", fontSize = 24.sp)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            Row(modifier = Modifier.padding(8.dp)) {
                emojis.forEach { emoji ->
                    Text(
                        text = emoji,
                        fontSize = 24.sp,
                        modifier = Modifier
                            .padding(horizontal = 8.dp)
                            .clickable {
                                onEmojiSelected(emoji)
                                expanded = false
                            }
                    )
                }
            }
        }
    }
}

@Composable
fun PauseDialog(onResume: () -> Unit, onExit: () -> Unit) {
    AlertDialog(
        onDismissRequest = onResume,
        title = { Text("PAUSE MENU") },
        text = { Text("What would you like to do?") },
        confirmButton = {
            TextButton(onClick = onResume) { Text("RESUME") }
        },
        dismissButton = {
            TextButton(onClick = onExit) { Text("EXIT GAME") }
        },
        containerColor = Constants.CardBackground,
        titleContentColor = Color.White,
        textContentColor = Color.Gray
    )
}

@Composable
fun TurnIndicator(playerColor: PlayerColor, playerName: String) {
    val color = when (playerColor) {
        PlayerColor.RED -> Constants.RedPrimary
        PlayerColor.GREEN -> Constants.GreenPrimary
        PlayerColor.YELLOW -> Constants.YellowAccent
        PlayerColor.BLUE -> Constants.BlueAccent
    }

    val infiniteTransition = rememberInfiniteTransition()
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        )
    )

    Card(
        modifier = Modifier
            .padding(vertical = 8.dp)
            .scale(pulseScale)
            .wrapContentWidth(),
        colors = CardDefaults.cardColors(containerColor = Constants.CardBackground)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(color, shape = androidx.compose.foundation.shape.CircleShape)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "$playerName's Turn",
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
