package com.forjaengine.editor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ForjaDarkColors = darkColorScheme(
    primary = Color(0xFFFF8A3D),
    onPrimary = Color(0xFF2A1305),
    primaryContainer = Color(0xFF5A2E12),
    onPrimaryContainer = Color(0xFFFFDBC6),
    secondary = Color(0xFFFFC857),
    onSecondary = Color(0xFF2D2100),
    background = Color(0xFF14110F),
    onBackground = Color(0xFFFFF3E6),
    surface = Color(0xFF221B17),
    onSurface = Color(0xFFFFF3E6),
    surfaceVariant = Color(0xFF3A2F28),
    onSurfaceVariant = Color(0xFFE7D7CB),
)

@Composable
fun ForjaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ForjaDarkColors,
        content = content,
    )
}
