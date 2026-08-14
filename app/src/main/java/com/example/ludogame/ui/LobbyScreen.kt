package com.example.ludogame.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludogame.game.PlayerColor
import com.example.ludogame.utils.Constants

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LobbyScreen(
    onStartGame: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var p1Name by remember { mutableStateOf("") }
    var p2Name by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Constants.PrimaryBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "GAME LOBBY",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(vertical = 24.dp)
        )

        PlayerSetupCard(
            label = "PLAYER 1",
            username = p1Name,
            onUsernameChange = { p1Name = it },
            color = PlayerColor.RED
        )

        Spacer(modifier = Modifier.height(24.dp))

        PlayerSetupCard(
            label = "PLAYER 2",
            username = p2Name,
            onUsernameChange = { p2Name = it },
            color = PlayerColor.GREEN
        )

        Spacer(modifier = Modifier.weight(1f))

        if (errorMessage != null) {
            Text(
                text = "⚠ $errorMessage",
                color = Constants.RedPrimary,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Button(
            onClick = {
                val validation = validateUsernames(p1Name, p2Name)
                if (validation == null) {
                    onStartGame(p1Name, p2Name)
                } else {
                    errorMessage = validation
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Constants.GoldWinner)
        ) {
            Text("START GAME", color = Color.Black, fontWeight = FontWeight.Bold)
        }
        
        TextButton(onClick = onBack) {
            Text("BACK", color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerSetupCard(
    label: String,
    username: String,
    onUsernameChange: (String) -> Unit,
    color: PlayerColor
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Constants.CardBackground),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            
            OutlinedTextField(
                value = username,
                onValueChange = onUsernameChange,
                placeholder = { Text("Username", color = Color.DarkGray) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = getColorForPlayer(color),
                    unfocusedBorderColor = Color.DarkGray
                )
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Color: ${color.name}",
                color = getColorForPlayer(color),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

fun getColorForPlayer(color: PlayerColor): Color {
    return when (color) {
        PlayerColor.RED -> Constants.RedPrimary
        PlayerColor.GREEN -> Constants.GreenPrimary
        PlayerColor.YELLOW -> Constants.YellowAccent
        PlayerColor.BLUE -> Constants.BlueAccent
    }
}

fun validateUsernames(p1: String, p2: String): String? {
    if (p1.isBlank() || p2.isBlank()) return "Please enter usernames"
    if (p1.length < Constants.MIN_USERNAME_LENGTH || p2.length < Constants.MIN_USERNAME_LENGTH) 
        return "Min ${Constants.MIN_USERNAME_LENGTH} characters required"
    if (p1 == p2) return "Players must have different usernames"
    return null
}
