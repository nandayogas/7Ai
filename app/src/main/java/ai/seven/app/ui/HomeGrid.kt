package ai.seven.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// id dipakai MainActivity untuk memilih layar; label mengikuti mockup 7Ai
private val HOME_TILES = listOf(
    "chat" to "AI Chat",
    "coding" to "AI Coding",
    "agent" to "Agent Manager",
    "terminal" to "Linux Terminal",
    "files" to "File Manager",
    "memory" to "Memory & Skills",
    "providers" to "AI Providers",
    "security" to "Security Center",
)

@Composable
fun HomeGrid(onOpen: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HOME_TILES.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (id, label) ->
                    Card(
                        onClick = { onOpen(id) },
                        modifier = Modifier.weight(1f).height(96.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFF353A58)),
                    ) {
                        Box(Modifier.fillMaxSize().padding(14.dp), contentAlignment = Alignment.Center) {
                            Text(label, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
