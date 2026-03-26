package com.example.practica6

import androidx.compose.animation.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Colores soviéticos (importados de MainActivity.kt)
val SovietRed = Color(0xFFB22222)        // Rojo fuego
val SovietDarkRed = Color(0xFF8B0000)    // Rojo oscuro
val SovietGold = Color(0xFFFFD700)        // Dorado brillante
val SovietDarkGold = Color(0xFFB8860B)    // Dorado oscuro
val SovietBrown = Color(0xFF654321)       // Marrón tierra
val SovietBlack = Color(0xFF2F2F2F)        // Negro
val SovietWhite = Color(0xFFFFFAF0)        // Blanco hueso

@Composable
fun SovietGradientButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    var isPressed by remember { mutableStateOf(false) }

    // Animación para el borde dorado
    val infiniteTransition = rememberInfiniteTransition()
    val goldOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(0.dp)) // Formas rectas soviéticas
            .background(
                Brush.linearGradient(
                    colors = if (enabled)
                        listOf(SovietRed1, SovietDarkRed1, SovietBrown1)
                    else listOf(Color.Gray, Color.DarkGray)
                )
            )
            // CORREGIDO: Border con gradiente animado usando BorderStroke
            .border(
                border = BorderStroke(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(SovietGold1, SovietDarkGold1, SovietGold1),
                        start = Offset(goldOffset, 0f),
                        end = Offset(goldOffset + 500f, 0f)
                    )
                ),
                shape = RoundedCornerShape(0.dp)
            )
            .scale(if (isPressed) 0.98f else 1f)
            .clickable(enabled = enabled && !isLoading) {
                isPressed = true
                onClick()
                isPressed = false
            }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = SovietGold1,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        } else {
            Text(
                text = text.uppercase(), // Texto en mayúsculas estilo soviético
                color = SovietGold1,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun SovietIconCircleButton(
    icon: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Brush = Brush.linearGradient(listOf(SovietGold1, SovietDarkGold1))
) {
    var isPressed by remember { mutableStateOf(false) }

    // Animación para el borde
    val infiniteTransition = rememberInfiniteTransition()
    val goldPulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            // Borde animado que pulsa
            .border(
                width = (2 * goldPulse).dp,
                color = SovietRed1,
                shape = CircleShape
            )
            .scale(if (isPressed) 0.9f else 1f)
            .clickable {
                isPressed = true
                onClick()
                isPressed = false
            }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = icon,
            fontSize = 24.sp,
            color = SovietRed1
        )
    }
}

@Composable
fun SovietCard(
    content: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    // Animación para el borde
    val infiniteTransition = rememberInfiniteTransition()
    val goldOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 500f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(0.dp)) // Formas rectas
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        SovietDarkRed1,
                        SovietRed1.copy(alpha = 0.8f)
                    )
                )
            )
            // CORREGIDO: Border con gradiente animado usando BorderStroke
            .border(
                border = BorderStroke(
                    width = 3.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(SovietGold1, SovietDarkGold1, SovietGold1),
                        start = Offset(goldOffset, 0f),
                        end = Offset(goldOffset + 400f, 0f)
                    )
                ),
                shape = RoundedCornerShape(0.dp)
            )
    ) {
        Box(
            modifier = Modifier.padding(16.dp)
        ) {
            content()
        }
    }
}

@Composable
fun SovietMedalButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(0.dp))
            .background(SovietGold1)
            .border(3.dp, SovietRed1)
            .scale(if (isPressed) 0.95f else 1f)
            .clickable(enabled = enabled) {
                isPressed = true
                onClick()
                isPressed = false
            }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "★",
                fontSize = 20.sp,
                color = SovietRed1
            )
            Text(
                text = text.uppercase(),
                color = SovietRed1,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}

@Composable
fun SovietPropagandaPoster(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(SovietDarkRed1)
            .border(4.dp, SovietGold1)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "★",
            fontSize = 40.sp,
            color = SovietGold1
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = title.uppercase(),
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            color = SovietGold1,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle.uppercase(),
            fontSize = 14.sp,
            color = SovietGold1.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.Monospace
        )
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider(
            color = SovietGold1,
            thickness = 2.dp
        )
    }
}