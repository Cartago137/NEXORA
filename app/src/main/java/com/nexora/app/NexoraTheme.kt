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
internal val NexoraPanel = Color(0xFF241631)
internal val NexoraPanelLight = Color(0xFF3A214F)
internal val NexoraPurple = Color(0xFF9B63FF)
internal val NexoraPink = Color(0xFFF270E7)
internal val NexoraText = Color(0xFFF7F1FC)
internal val NexoraMuted = Color(0xFFC9B8D8)
internal val NexoraLine = Color(0xFF76518F)
internal val NexoraPagePadding = 14.dp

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
