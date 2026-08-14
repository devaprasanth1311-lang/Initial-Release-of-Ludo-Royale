package com.example.ludogame.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.shadow
import com.example.ludogame.ui.components.GameLogo
import com.example.ludogame.utils.Constants

@Composable
fun MenuScreen(
    onLocalPlayClick: () -> Unit,
    onQuickPlayClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Constants.PrimaryBackground)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        GameLogo(modifier = Modifier.padding(bottom = 64.dp))

        MenuButton(
            text = "VS COMPUTER",
            onClick = onQuickPlayClick,
            color = Constants.BlueAccent,
            icon = "🤖"
        )

        Spacer(modifier = Modifier.height(16.dp))

        MenuButton(
            text = "LOCAL 2 PLAYER",
            onClick = onLocalPlayClick,
            color = Constants.GreenPrimary,
            icon = "👥"
        )

        Spacer(modifier = Modifier.height(16.dp))

        MenuButton(
            text = "SETTINGS",
            onClick = onSettingsClick,
            color = Constants.RedPrimary
        )
    }
}

@Composable
fun MenuButton(
    text: String,
    onClick: () -> Unit,
    color: Color,
    icon: String = ""
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .shadow(8.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon.isNotEmpty()) {
                Text(text = icon, fontSize = 24.sp)
                Spacer(modifier = Modifier.width(12.dp))
            }
            Text(
                text = text,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}
