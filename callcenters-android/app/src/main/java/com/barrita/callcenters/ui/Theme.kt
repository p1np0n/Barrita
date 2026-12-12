package com.barrita.callcenters.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

private val Light = lightColorScheme(
    primary = Color(0xFF00695C), onPrimary = Color.White,
    primaryContainer = Color(0xFFB2DFDB), onPrimaryContainer = Color(0xFF00251F),
    secondaryContainer = Color(0xFFD5E8E4),
    background = Color(0xFFF4F9F8), surface = Color(0xFFF4F9F8),
    surfaceVariant = Color(0xFFDAE5E2), surfaceContainerHighest = Color(0xFFFFFFFF),
)
private val Dark = darkColorScheme(
    primary = Color(0xFF4DB6AC), onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF00504A), onPrimaryContainer = Color(0xFFB2DFDB),
    secondaryContainer = Color(0xFF2A3E3B),
    background = Color(0xFF0F1514), surface = Color(0xFF0F1514),
    surfaceVariant = Color(0xFF3F4947), surfaceContainerHighest = Color(0xFF1D2625),
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, content = content)
}

/** Ícono y color propios de cada rubro. */
data class CatStyle(val icon: ImageVector, val color: Color)

fun catStyle(category: String): CatStyle = when (category) {
    "Bancos" -> CatStyle(Icons.Default.AccountBalance, Color(0xFF1E88E5))
    "Telefonía e internet" -> CatStyle(Icons.Default.Wifi, Color(0xFF8E24AA))
    "Servicios" -> CatStyle(Icons.Default.Bolt, Color(0xFFF9A825))
    "Emergencias" -> CatStyle(Icons.Default.Warning, Color(0xFFD32F2F))
    "Salud" -> CatStyle(Icons.Default.LocalHospital, Color(0xFFE53935))
    "Trámites" -> CatStyle(Icons.Default.Badge, Color(0xFF3949AB))
    "Organismos" -> CatStyle(Icons.Default.Gavel, Color(0xFF6D4C41))
    else -> CatStyle(Icons.Default.Business, Color(0xFF546E7A))
}
