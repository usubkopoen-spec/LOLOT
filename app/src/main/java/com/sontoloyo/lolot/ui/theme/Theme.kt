package com.sontoloyo.lolot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val LolotPurple = Color(0xFF7C5CFF)
val LolotAmber = Color(0xFFFFB400)
val LolotLike = Color(0xFFFF4D6D)

private val LolotColors = darkColorScheme(
    primary = LolotPurple,
    onPrimary = Color.White,
    secondary = LolotAmber,
    onSecondary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF121212),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E1E1E),
    onSurfaceVariant = Color(0xFFBDBDBD),
    error = Color(0xFFFF6B6B)
)

/** LOLOT selalu memakai tema gelap agar nyaman untuk menonton video. */
@Composable
fun LolotTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LolotColors, content = content)
}
