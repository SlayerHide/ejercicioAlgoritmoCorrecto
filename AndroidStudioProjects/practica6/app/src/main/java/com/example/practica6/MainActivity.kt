package com.example.practica6

import android.Manifest
import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.launch
import java.util.Locale

// Colores soviéticos
val SovietRed1 = Color(0xFFB22222)        // Rojo fuego
val SovietDarkRed1 = Color(0xFF8B0000)    // Rojo oscuro
val SovietGold1 = Color(0xFFFFD700)        // Dorado brillante
val SovietDarkGold1 = Color(0xFFB8860B)    // Dorado oscuro
val SovietBrown1 = Color(0xFF654321)       // Marrón tierra
val SovietBeige = Color(0xFFF5F5DC)       // Beige
val SovietYellow = Color(0xFFFFC125)       // Amarillo mostaza

// Data class para idiomas
data class Language(
    val code: String,
    val name: String,
    val flag: String,
    val localName: String
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.d(TAG, "onCreate ejecutado")

        setContent {
            val sharedPref = getSharedPreferences("settings", Context.MODE_PRIVATE)

            // Lista de idiomas soportados con banderas y nombres
            val languages = listOf(
                Language("es", "Español", "🇪🇸", "Español"),
                Language("en", "English", "🇬🇧", "English"),
                Language("fr", "Français", "🇫🇷", "Français"),
                Language("de", "Deutsch", "🇩🇪", "Deutsch"),
                Language("ru", "Русский", "🇷🇺", "Русский")
            )

            // Obtener idioma actual o usar español por defecto
            var currentLanguage by remember {
                mutableStateOf(sharedPref.getString("language", "es") ?: "es")
            }

            // Estado para controlar el drawer
            val drawerState = rememberDrawerState(DrawerValue.Closed)
            val scope = rememberCoroutineScope()

            // Aplicar el idioma al iniciar
            LaunchedEffect(Unit) {
                applyLanguage(currentLanguage)
            }

            // Modal Navigation Drawer
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    // Drawer content con estilo soviético mejorado
                    SovietDrawerContent(
                        context = this,
                        languages = languages,
                        currentLanguage = currentLanguage,
                        onLanguageSelected = { language ->
                            scope.launch {
                                drawerState.close()
                                if (language.code != currentLanguage) {
                                    currentLanguage = language.code
                                    sharedPref.edit().putString("language", language.code).apply()
                                    recreate()
                                }
                            }
                        },
                        onClose = {
                            scope.launch {
                                drawerState.close()
                            }
                        }
                    )
                },
                gesturesEnabled = drawerState.isOpen
            ) {
                // Contenido principal
                SovietRedDesign(
                    onMenuClick = {
                        scope.launch {
                            drawerState.open()
                        }
                    },
                    currentLanguage = currentLanguage,
                    languages = languages
                )
            }
        }
    }

    private fun applyLanguage(language: String) {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration(resources.configuration)
        config.setLocale(locale)

        resources.updateConfiguration(config, resources.displayMetrics)
    }

    override fun attachBaseContext(newBase: Context) {
        val sharedPref = newBase.getSharedPreferences("settings", Context.MODE_PRIVATE)
        val language = sharedPref.getString("language", "es") ?: "es"
        val locale = Locale(language)
        Locale.setDefault(locale)

        val config = Configuration(newBase.resources.configuration)
        config.setLocale(locale)

        val context = newBase.createConfigurationContext(config)
        super.attachBaseContext(context)
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart ejecutado")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause ejecutado")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop ejecutado")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume ejecutado")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy ejecutado")
    }

    // Funciones para manejar permisos de cámara
    fun checkCameraPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        } else true
    }

    fun requestCameraPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 100)
        } else {
            openCamera()
        }
    }

    fun openCamera() {
        try {
            val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                Toast.makeText(this, getString(R.string.no_camera_app), Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(this, getString(R.string.camera_error), Toast.LENGTH_SHORT).show()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            100 -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    openCamera()
                    Toast.makeText(this, getString(R.string.camera_permission_granted), Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, getString(R.string.camera_permission_denied), Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}

@Composable
fun SovietDrawerContent(
    context: Context,
    languages: List<Language>,
    currentLanguage: String,
    onLanguageSelected: (Language) -> Unit,
    onClose: () -> Unit
) {
    // Animación para borde pulsante
    val infiniteTransition = rememberInfiniteTransition()
    val borderPulse by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxHeight()
            .width(320.dp)
            .background(
                Brush.verticalGradient(
                    colors = listOf(SovietDarkRed1, SovietRed1, SovietBrown1)
                )
            )
            .border(
                border = BorderStroke(
                    width = (3 * borderPulse).dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(SovietGold1, SovietDarkGold1)
                    )
                ),
                shape = RoundedCornerShape(0.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Header del drawer con estrella animada
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SovietGold1)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "★",
                        fontSize = 48.sp,
                        color = SovietRed1
                    )
                    Text(
                        text = "MENÚ PRINCIPAL",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SovietRed1,
                        fontFamily = FontFamily.Monospace
                    )
                    Text(
                        text = "ГЛАВНОЕ МЕНЮ",
                        fontSize = 12.sp,
                        color = SovietDarkRed1,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Sección: Redes Sociales
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(2.dp)
                            .background(SovietGold1)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "★ REDES SOCIALES ★",
                        color = SovietGold1,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Instagram
            SocialMenuItem(
                icon = "📸",
                title = "Instagram",
                subtitle = "@cccp_app",
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/"))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "No se puede abrir Instagram", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            // Twitter
            SocialMenuItem(
                icon = "🐦",
                title = "Twitter",
                subtitle = "@cccp_oficial",
                onClick = {
                    try {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://twitter.com/"))
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "No se puede abrir Twitter", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Sección: Cámara
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(2.dp)
                            .background(SovietGold1)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "★ CÁMARA ★",
                        color = SovietGold1,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Opción de Cámara
            MenuActionItem(
                icon = "📷",
                title = "Abrir Cámara",
                description = "Capturar momentos históricos",
                onClick = {
                    if (context is MainActivity) {
                        if (context.checkCameraPermission()) {
                            context.openCamera()
                        } else {
                            context.requestCameraPermission()
                        }
                    } else {
                        Toast.makeText(context, "Error al abrir cámara", Toast.LENGTH_SHORT).show()
                    }
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Sección: Idiomas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(2.dp)
                            .background(SovietGold1)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "★ IDIOMAS ★",
                        color = SovietGold1,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Lista de idiomas
            languages.forEach { language ->
                val isSelected = language.code == currentLanguage

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(0.dp))
                        .background(
                            if (isSelected) SovietGold1.copy(alpha = 0.3f)
                            else Color.Transparent
                        )
                        .border(
                            border = BorderStroke(
                                width = 1.dp,
                                brush = Brush.horizontalGradient(
                                    colors = if (isSelected)
                                        listOf(SovietGold1, SovietDarkGold1)
                                    else listOf(SovietGold1.copy(alpha = 0.3f), Color.Transparent)
                                )
                            ),
                            shape = RoundedCornerShape(0.dp)
                        )
                        .clickable { onLanguageSelected(language) }
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = language.flag,
                            fontSize = 24.sp
                        )
                        Column {
                            Text(
                                text = language.name,
                                color = SovietGold1,
                                fontSize = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                text = language.localName,
                                color = SovietGold1.copy(alpha = 0.7f),
                                fontSize = 11.sp
                            )
                        }
                        if (isSelected) {
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = "✓",
                                color = SovietGold1,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Sección: Salir / Cerrar App
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .height(2.dp)
                            .background(SovietGold1)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "★ SALIR ★",
                        color = SovietGold1,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Opción de Cerrar Aplicación
            MenuActionItem(
                icon = "🚪",
                title = "Cerrar Aplicación",
                description = "Salir del programa",
                onClick = {
                    if (context is MainActivity) {
                        context.finish()
                    }
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Footer con frase soviética
            HorizontalDivider(
                color = SovietGold1.copy(alpha = 0.5f),
                thickness = 1.dp
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "ПРОЛЕТАРИИ ВСЕХ СТРАН, СОЕДИНЯЙТЕСЬ!",
                fontSize = 10.sp,
                color = SovietGold1.copy(alpha = 0.8f),
                textAlign = TextAlign.Center,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Botón cerrar menú
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(0.dp))
                    .background(SovietGold1)
                    .clickable { onClose() }
                    .padding(12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "CERRAR MENÚ",
                    color = SovietRed1,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
fun SocialMenuItem(
    icon: String,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(0.dp))
            .background(
                if (isPressed) SovietGold1.copy(alpha = 0.2f)
                else Color.Transparent
            )
            .clickable {
                isPressed = true
                onClick()
                isPressed = false
            }
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = icon,
                fontSize = 28.sp
            )
            Column {
                Text(
                    text = title,
                    color = SovietGold1,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = SovietGold1.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "→",
                color = SovietGold1,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun MenuActionItem(
    icon: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(0.dp))
            .background(
                Brush.horizontalGradient(
                    colors = if (isPressed)
                        listOf(SovietGold1.copy(alpha = 0.3f), Color.Transparent)
                    else listOf(Color.Transparent, Color.Transparent)
                )
            )
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    brush = Brush.horizontalGradient(
                        colors = listOf(SovietGold1.copy(alpha = 0.5f), Color.Transparent)
                    )
                ),
                shape = RoundedCornerShape(0.dp)
            )
            .clickable {
                isPressed = true
                onClick()
                isPressed = false
            }
            .padding(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = icon,
                fontSize = 28.sp
            )
            Column {
                Text(
                    text = title,
                    color = SovietGold1,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    color = SovietGold1.copy(alpha = 0.6f),
                    fontSize = 11.sp
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "→",
                color = SovietGold1,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
fun SovietRedDesign(
    onMenuClick: () -> Unit = {},
    currentLanguage: String = "es",
    languages: List<Language> = emptyList()
) {
    var counter by remember { mutableStateOf(0) }
    val configuration = LocalConfiguration.current
    val context = LocalContext.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Encontrar idioma actual para mostrar bandera
    val currentLanguageObj = languages.find { it.code == currentLanguage } ?: Language("es", "Español", "🇪🇸", "Español")

    // Animaciones para bordes dorados
    val infiniteTransition = rememberInfiniteTransition()

    val goldOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(5000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val goldPulse by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val starRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(SovietRed1, SovietDarkRed1, SovietBrown1)
                )
            )
    ) {
        // Fondo con textura de periódico soviético (puntos)
        Canvas(modifier = Modifier.fillMaxSize()) {
            for (i in 0..100) {
                drawCircle(
                    color = SovietGold1.copy(alpha = 0.03f),
                    radius = 2f,
                    center = Offset(
                        x = (0..size.width.toInt()).random().toFloat(),
                        y = (0..size.height.toInt()).random().toFloat()
                    )
                )
            }
        }

        // Líneas decorativas soviéticas (ángulos)
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                color = SovietGold1.copy(alpha = 0.3f + goldPulse * 0.2f),
                start = Offset(0f, 50f),
                end = Offset(100f, 0f),
                strokeWidth = 3.dp.toPx()
            )
            drawLine(
                color = SovietGold1.copy(alpha = 0.3f + goldPulse * 0.2f),
                start = Offset(size.width, 50f),
                end = Offset(size.width - 100f, 0f),
                strokeWidth = 3.dp.toPx()
            )

            drawLine(
                color = SovietGold1.copy(alpha = 0.3f + goldPulse * 0.2f),
                start = Offset(0f, size.height - 50f),
                end = Offset(100f, size.height),
                strokeWidth = 3.dp.toPx()
            )
            drawLine(
                color = SovietGold1.copy(alpha = 0.3f + goldPulse * 0.2f),
                start = Offset(size.width, size.height - 50f),
                end = Offset(size.width - 100f, size.height),
                strokeWidth = 3.dp.toPx()
            )
        }

        // Bordes animados dorados
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SovietGold1, SovietDarkGold1, SovietGold1, SovietDarkGold1, SovietGold1),
                        startX = goldOffset,
                        endX = goldOffset + 2000f
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(SovietGold1, SovietDarkGold1, SovietGold1, SovietDarkGold1, SovietGold1),
                        startX = goldOffset,
                        endX = goldOffset + 2000f
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(4.dp)
                .align(Alignment.CenterStart)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SovietGold1, SovietDarkGold1, SovietGold1, SovietDarkGold1, SovietGold1),
                        startY = goldOffset,
                        endY = goldOffset + 2000f
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(4.dp)
                .align(Alignment.CenterEnd)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(SovietGold1, SovietDarkGold1, SovietGold1, SovietDarkGold1, SovietGold1),
                        startY = goldOffset,
                        endY = goldOffset + 2000f
                    )
                )
        )

        // Estrella animada
        Box(
            modifier = Modifier
                .size(60.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-15).dp)
                .rotate(starRotation)
                .background(
                    Brush.radialGradient(
                        colors = listOf(SovietGold1, SovietDarkGold1)
                    ),
                    shape = CircleShape
                )
                .border(2.dp, SovietGold1, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "★",
                fontSize = 30.sp,
                color = SovietRed1
            )
        }

        // Toolbar con botón de menú hamburguesa
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .zIndex(2f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Botón de menú hamburguesa
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(0.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SovietGold1, SovietDarkGold1)
                        )
                    )
                    .border(2.dp, SovietGold1)
                    .clickable { onMenuClick() }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Menu,
                    contentDescription = "Menu",
                    tint = SovietRed1,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Logo CCCP
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(0.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SovietGold1, SovietDarkGold1)
                        )
                    )
                    .border(2.dp, SovietGold1)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "CCCP",
                    color = SovietRed1,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Indicador de idioma actual
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(0.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(SovietGold1, SovietDarkGold1)
                        )
                    )
                    .border(2.dp, SovietGold1)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = currentLanguageObj.flag,
                    fontSize = 20.sp
                )
            }
        }

        // Contenido Principal
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            contentPadding = PaddingValues(bottom = 30.dp)
        ) {
            // Tarjeta Principal
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .height(if (isLandscape) 200.dp else 300.dp)
                        .clip(RoundedCornerShape(0.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(SovietGold1.copy(alpha = 0.3f), SovietGold1.copy(alpha = 0.1f))
                            )
                        )
                        .border(
                            border = BorderStroke(
                                width = 4.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(SovietGold1, SovietDarkGold1, SovietGold1),
                                    start = Offset(goldOffset, 0f),
                                    end = Offset(goldOffset + 500f, 0f)
                                )
                            ),
                            shape = RoundedCornerShape(0.dp)
                        )
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.waifu1),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(0.5f)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(SovietRed1.copy(alpha = 0.3f))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "CCCP",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Black,
                            color = SovietGold1,
                            letterSpacing = 8.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = stringResource(id = R.string.titulo),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = SovietGold1,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = stringResource(id = R.string.subtitulo),
                            fontSize = 14.sp,
                            color = SovietGold1.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Tarjetas de Clasificación
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(0.dp))
                            .background(SovietGold1)
                            .border(3.dp, SovietRed1)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "★", fontSize = 30.sp, color = SovietRed1)
                            Text(text = "ORDEN", color = SovietRed1, fontWeight = FontWeight.Bold)
                            Text(text = "LENIN", color = SovietRed1, fontSize = 12.sp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(0.dp))
                            .background(SovietGold1)
                            .border(3.dp, SovietRed1)
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "★", fontSize = 30.sp, color = SovietRed1)
                            Text(text = "ORDEN", color = SovietRed1, fontWeight = FontWeight.Bold)
                            Text(text = "VICTORIA", color = SovietRed1, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Contador Interactivo
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(0.dp))
                        .background(SovietDarkRed1)
                        .border(3.dp, SovietGold1)
                        .clickable { counter++ }
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.contador_titulo),
                                color = SovietGold1,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = counter.toString().padStart(4, '0'),
                                color = SovietGold1,
                                fontSize = 36.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(0.dp))
                                .background(SovietGold1)
                                .border(2.dp, SovietRed1)
                                .padding(8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = "+1", color = SovietRed1, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Título Galería
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, top = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(SovietGold1, SovietDarkGold1),
                                    start = Offset(goldOffset, 0f),
                                    end = Offset(goldOffset + 200f, 0f)
                                )
                            )
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.galeria_titulo),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = SovietGold1,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Carrusel de Imágenes
            item {
                val imagenes = listOf(
                    R.drawable.waifu1,
                    R.drawable.waifu2,
                    R.drawable.waifu3,
                    R.drawable.waifu4
                )

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (isLandscape) 180.dp else 220.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(imagenes.indices.toList()) { index ->
                        Box(
                            modifier = Modifier
                                .width(if (isLandscape) 200.dp else 160.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(0.dp))
                                .background(SovietDarkRed1)
                                .border(
                                    border = BorderStroke(
                                        width = 3.dp,
                                        brush = Brush.linearGradient(
                                            colors = listOf(SovietGold1, SovietDarkGold1, SovietGold1),
                                            start = Offset(goldOffset, 0f),
                                            end = Offset(goldOffset + 300f, 0f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(0.dp)
                                )
                        ) {
                            Image(
                                painter = painterResource(id = imagenes[index]),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .alpha(0.8f)
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(Color.Transparent, SovietRed1.copy(alpha = 0.5f))
                                        )
                                    )
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(12.dp)
                                    .clip(RoundedCornerShape(0.dp))
                                    .background(SovietGold1)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "CCCP-${(index + 1).toString().padStart(2, '0')}",
                                    color = SovietRed1,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Tarjeta de Descripción
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .clip(RoundedCornerShape(0.dp))
                        .background(SovietDarkRed1)
                        .border(
                            border = BorderStroke(
                                width = 4.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(SovietGold1, SovietDarkGold1, SovietGold1),
                                    start = Offset(goldOffset, 0f),
                                    end = Offset(goldOffset + 500f, 0f)
                                )
                            ),
                            shape = RoundedCornerShape(0.dp)
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .background(SovietGold1)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = "★", color = SovietRed1, fontSize = 16.sp)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.descripcion_tecnica),
                                color = SovietGold1,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = SovietGold1, thickness = 2.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.descripcion),
                            fontSize = 14.sp,
                            color = SovietGold1.copy(alpha = 0.9f),
                            textAlign = TextAlign.Justify,
                            lineHeight = 20.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "ПРОЛЕТАРИИ ВСЕХ СТРАН, СОЕДИНЯЙТЕСЬ!",
                            fontSize = 12.sp,
                            color = SovietGold1,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewSovietRedDesign() {
    SovietRedDesign()
}