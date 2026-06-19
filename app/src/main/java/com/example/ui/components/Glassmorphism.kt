package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.SoftPinkPrimary

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = MaterialTheme.colorScheme.background == Color(0xFF1F171B)
    
    // Frosted glass colors depending on theme
    val startColor = if (isDark) {
        Color(0x2AFFFFFF) // Transparent white highlights
    } else {
        Color(0x99FFFFFF) // High transparency white
    }
    
    val endColor = if (isDark) {
        Color(0x11FFFFFF)
    } else {
        Color(0x55FFFFFF)
    }

    val rimColor = if (isDark) {
        Color(0x22FFFFFF)
    } else {
        Color(0x44E8B4D4) // Cute Pink-rim highlights for light mode glass
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = SoftPinkPrimary.copy(alpha = 0.15f),
                spotColor = SoftPinkPrimary.copy(alpha = 0.25f)
            )
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(startColor, endColor)
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(rimColor, Color.Transparent)
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .clip(RoundedCornerShape(cornerRadius))
    ) {
        content()
    }
}

@Composable
fun GradientPrimaryCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 32.dp,
    content: @Composable BoxScope.() -> Unit
) {
    // Beautiful premium Korean-style gradient (Soft Pink to Deep Lavender-pink)
    Box(
        modifier = modifier
            .shadow(
                elevation = 12.dp,
                shape = RoundedCornerShape(cornerRadius),
                ambientColor = SoftPinkPrimary.copy(alpha = 0.2f),
                spotColor = SoftPinkPrimary.copy(alpha = 0.4f)
            )
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF4D3E5), // Soft light pink
                        Color(0xFFE8B4D4), // Soft brand pink
                        Color(0xFFD199BD)  // Sweet lavender-pink
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .clip(RoundedCornerShape(cornerRadius))
    ) {
        content()
    }
}
