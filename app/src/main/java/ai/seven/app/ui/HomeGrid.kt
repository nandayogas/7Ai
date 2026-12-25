package ai.seven.app.ui

import ai.seven.app.R
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp

// id dipakai MainActivity untuk memilih layar; ikon dari folder svg aset 7Ai
private data class HomeTile(val id: String, val label: String, val icon: Int)

private val HOME_TILES = listOf(
    HomeTile("chat", "AI Chat", R.drawable.ic_chat),
    HomeTile("coding", "AI Coding", R.drawable.ic_code),
    HomeTile("agent", "Agent Manager", R.drawable.ic_agent),
    HomeTile("terminal", "Linux Terminal", R.drawable.ic_terminal),
    HomeTile("files", "File Manager", R.drawable.ic_folder),
    HomeTile("memory", "Memory & Skills", R.drawable.ic_brain),
    HomeTile("providers", "AI Providers", R.drawable.ic_cloud),
    HomeTile("security", "Security Center", R.drawable.ic_shield),
)

@Composable
fun HomeGrid(onOpen: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HOME_TILES.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { tile ->
                    Card(
                        onClick = { onOpen(tile.id) },
                        modifier = Modifier.weight(1f).height(104.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFF353A58)),
                    ) {
                        Column(
                            Modifier.fillMaxSize().padding(12.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                painter = painterResource(tile.icon),
                                contentDescription = tile.label,
                                modifier = Modifier.size(28.dp),
                                tint = Color.Unspecified
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(tile.label, style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }
}
