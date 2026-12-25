package ai.seven.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colors = darkColorScheme(
    background = Color(0xFF070A16), surface = Color(0xFF171B31),
    primary = Color(0xFF8B2CFF), onPrimary = Color.White,
    secondary = Color(0xFFE52BFF), tertiary = Color(0xFF22C8FF), error = Color(0xFFFF5368),
)
@Composable fun SevenTheme(content: @Composable () -> Unit) = MaterialTheme(colors, content = content)
