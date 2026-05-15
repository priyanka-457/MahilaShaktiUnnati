package com.shakti.unnati.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Purple = Color(0xFF5B3FD6)
val Pink = Color(0xFFF06292)
val Cream = Color(0xFFFFF8F2)
val Success = Color(0xFF2E7D32)
val ErrorRed = Color(0xFFD32F2F)

private val AppColors = lightColorScheme(
    primary = Purple,
    secondary = Pink,
    tertiary = Success,
    background = Cream,
    surface = Color.White,
    error = ErrorRed
)

@Composable
fun MahilaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = AppColors, content = content)
}
