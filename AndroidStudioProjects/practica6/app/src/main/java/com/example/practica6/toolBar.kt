package com.example.practica6

import android.content.Context
import android.content.Intent
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun BlueToolbar(
    onLanguageChange: () -> Unit,
    currentLanguage: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Botón de cámara
        Button(
            onClick = { abrirCamara(context) },
            colors = ButtonDefaults.buttonColors(
                containerColor = SovietRed1,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp)
                .height(50.dp)
        ) {
            Text(
                text = if (currentLanguage == "es") "📷 CÁMARA" else "📷 CAMERA",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Botón de idioma
        val CyanBlue = Color(0xFF14A3C7)
        Button(
            onClick = {
                onLanguageChange()
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = CyanBlue,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp)
                .height(50.dp)
        ) {
            Text(
                text = if (currentLanguage == "es") "🌐 ENGLISH" else "🌐 ESPAÑOL",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

private fun abrirCamara(context: Context) {
    if (context is MainActivity) {
        if (context.checkCameraPermission()) {
            try {
                val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
                if (intent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(intent)
                } else {
                    Toast.makeText(context, "No hay aplicación de cámara disponible", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Error al abrir la cámara", Toast.LENGTH_SHORT).show()
            }
        } else {
            context.requestCameraPermission()
        }
    } else {
        Toast.makeText(context, "Error de contexto", Toast.LENGTH_SHORT).show()
    }
}