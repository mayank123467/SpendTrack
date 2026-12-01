package com.mayank.spendtrack.ui
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Light = lightColorScheme(primary = Color(0xFF2F6BFF), secondary = Color(0xFF00BFA6), background = Color(0xFFF6F7FB))
private val Dark = darkColorScheme(primary = Color(0xFF7FA8FF), secondary = Color(0xFF4DD0C2))

@Composable fun SpendTrackTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) Dark else Light, content = content)
}
