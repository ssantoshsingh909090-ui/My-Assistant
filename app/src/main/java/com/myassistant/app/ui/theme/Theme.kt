package com.myassistant.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AssistantColors = darkColorScheme(
    primary = Color(0xFF1677FF),
    secondary = Color(0xFF35D7FF),
    background = Color(0xFF07152F),
    surface = Color(0xFF10294B),
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun MyAssistantTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AssistantColors,
        content = content
    )
}
