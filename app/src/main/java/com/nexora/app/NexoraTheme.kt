package com.nexora.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Shared launcher palette, based on the existing enhanced Home.
internal val NexoraBackground = Color(0xFF100B18)
internal val NexoraPanel = Color(0xFF1B1226)
internal val NexoraPanelLight = Color(0xFF30203F)
internal val NexoraPurple = Color(0xFF9B63FF)
internal val NexoraPink = Color(0xFFE879B8)
internal val NexoraText = Color(0xFFF7F1FC)
internal val NexoraMuted = Color(0xFFB7AFC2)
internal val NexoraLine = Color(0xFF49335C)
internal val NexoraPagePadding = 20.dp

private val NexoraColors = darkColorScheme(
    primary = NexoraPurple,
    onPrimary = NexoraBackground,
    primaryContainer = NexoraPanelLight,
    onPrimaryContainer = NexoraText,
    secondary = NexoraPink,
    onSecondary = NexoraBackground,
    background = NexoraBackground,
    onBackground = NexoraText,
    surface = NexoraPanel,
    onSurface = NexoraText,
    surfaceVariant = NexoraPanelLight,
    onSurfaceVariant = NexoraMuted,
    outline = NexoraMuted,
    outlineVariant = NexoraLine
)

@Composable
internal fun NexoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = NexoraColors, content = content)
}

@Composable
internal fun NexoraScreenHeading(title: String, subtitle: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, color = NexoraText, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = NexoraMuted, fontSize = 12.sp)
    }
}

internal fun consoleLabel(gameName: String): String = when (gameName.substringAfterLast('.', "").lowercase(java.util.Locale.ROOT)) {
    "gb" -> "GB"
    "gbc" -> "GBC"
    else -> "GBA"
}
