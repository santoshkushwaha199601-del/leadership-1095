package com.journey1095.leadership.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NavyDeep = Color(0xFF0A192F)
val NavyCard = Color(0xFF112240)
val NavyElevated = Color(0xFF1D3557)
val GoldPrimary = Color(0xFFD4AF37)
val GoldLight = Color(0xFFF3E5AB)
val TextPrimary = Color(0xFFE6F1FF)
val TextSecondary = Color(0xFF8892B0)
val EmeraldSuccess = Color(0xFF2EC4B6)

private val NavyGoldColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = NavyDeep,
    secondary = GoldLight,
    onSecondary = NavyDeep,
    background = NavyDeep,
    onBackground = TextPrimary,
    surface = NavyCard,
    onSurface = TextPrimary,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = TextSecondary
)

@Composable
fun Journey1095Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NavyGoldColorScheme,
        content = content
    )
}
