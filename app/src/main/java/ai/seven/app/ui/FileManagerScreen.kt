package ai.seven.app.ui

import ai.seven.app.runtime.RuntimeManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import java.io.File

private const val MAX_ENTRIES = 300
private const val MAX_VIEW_BYTES = 20_000

// Menjelajah file di dalam rootfs Debian. Operasinya di sisi host, tanpa PRoot.
// Symlink yang keluar dari rootfs tidak diikuti, supaya tidak membuka file Android.
@Composable
fun FileManagerScreen(rt: RuntimeManager) {
    if (!rt.installed) {
        Text("Debian belum diinstall.", color = MaterialTheme.colorScheme.tertiary)
        return
    }
    val rootDir = remember { rt.file("").canonicalFile }
    var dir by remember { mutableStateOf(rt.file("root").canonicalFile) }
    var viewing by remember { mutableStateOf<File?>(null) }
    var content by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var tick by remember { mutableStateOf(0) }

    fun inside(f: File) = f.path == rootDir.path || f.path.startsWith(rootDir.path + File.separator)

    fun debianPath(f: File): String = "/" + f.path.removePrefix(rootDir.path).trimStart(File.separatorChar)

    fun readText(f: File): String {
        val bytes = f.inputStream().use { it.readNBytes(MAX_VIEW_BYTES) }
        if (bytes.take(512).any { it.toInt() == 0 }) return "(file biner, tidak ditampilkan)"
        val text = String(bytes)
        return if (f.length() > MAX_VIEW_BYTES) text + "\n…(dipotong, ukuran ${f.length() / 1024} KB)" else text
    }

    fun open(target: File) {
        val c = target.canonicalFile
        if (!inside(c)) {
            error = "Di luar Debian, tidak diizinkan"
            return
        }
        error = ""
        if (c.isDirectory) {
            dir = c
            viewing = null
        } else {
            viewing = c
            content = try { readText(c) } catch (e: Exception) { "Gagal membaca: ${e.message}" }
        }
    }

    val entries = remember(dir, tick) {
        dir.listFiles()?.sortedWith(compareBy({ !it.isDirectory }, { it.name.lowercase() })) ?: emptyList()
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(debianPath(dir), fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.tertiary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton({ dir.parentFile?.let { open(it) } }, Modifier.weight(1f), enabled = dir != rootDir) {
                Text("⬆ Naik")
            }
            OutlinedButton({ tick++ }, Modifier.weight(1f)) { Text("Refresh") }
        }
        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        val v = viewing
        if (v != null) {
            Text(debianPath(v), fontFamily = FontFamily.Monospace)
            Button({ viewing = null }, Modifier.fillMaxWidth()) { Text("TUTUP FILE") }
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF090D1D), RoundedCornerShape(12.dp))
                    .padding(10.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(content, fontFamily = FontFamily.Monospace)
            }
        } else {
            if (dir.listFiles() == null) {
                Text("Folder tidak bisa dibaca.", color = MaterialTheme.colorScheme.error)
            }
            entries.take(MAX_ENTRIES).forEach { f ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable { open(f) }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        (if (f.isDirectory) "[DIR] " else "") + f.name,
                        fontFamily = FontFamily.Monospace,
                        color = if (f.isDirectory) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface
                    )
                    if (!f.isDirectory) Text("${f.length() / 1024} KB", style = MaterialTheme.typography.bodySmall)
                }
            }
            if (entries.size > MAX_ENTRIES) {
                Text("…${entries.size - MAX_ENTRIES} item lagi tidak ditampilkan")
            }
        }
    }
}
