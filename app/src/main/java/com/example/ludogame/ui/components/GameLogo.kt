package com.example.ludogame.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ludogame.utils.Constants

@Composable
fun GameLogo(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(Constants.GoldWinner, Color(0xFFFFA000))
                    ),
                    shape = RoundedCornerShape(24.dp)
                )
                .border(4.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "🎲",
                fontSize = 60.sp
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "LUDO",
            style = TextStyle(
                fontSize = 48.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                shadow = Shadow(
                    color = Color.Black,
                    blurRadius = 8f
                )
            )
        )
        
        Text(
            text = "ROYALE",
            style = TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Constants.GoldWinner,
                letterSpacing = 8.sp
            )
        )
    }
}
