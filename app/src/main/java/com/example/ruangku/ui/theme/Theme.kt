package com.example.ruangku.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RuangKuColorScheme = lightColorScheme(
    primary = Color(0xFFC8102E),
    onPrimary = Color.White,

    secondary = Color(0xFF9E1028),
    onSecondary = Color.White,

    background = Color(0xFFF8F1ED),
    onBackground = Color(0xFF292929),

    surface = Color.White,
    onSurface = Color(0xFF292929),

    error = Color(0xFFBA1A1A)
)

@Composable
fun RuangKuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RuangKuColorScheme,
        typography = Typography,
        content = content
    )
}
