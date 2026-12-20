package com.wealthacademy.app.ui
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.wealthacademy.app.data.Store

val Navy = Color(0xFF0A1F44); val Gold = Color(0xFFD4AF37)
private val Light = lightColorScheme(primary = Navy, secondary = Gold, background = Color(0xFFF2F4F8), surface = Color.White)
private val Dark = darkColorScheme(primary = Gold, onPrimary = Navy, secondary = Gold, background = Color(0xFF0A1630), surface = Color(0xFF13294F),
    onBackground = Color(0xFFEFF3FA), onSurface = Color(0xFFEFF3FA))

@Composable fun accent() = if (Store.dark) Gold else Color(0xFF8A6D0B)
@Composable fun WealthTheme(dark: Boolean, content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
