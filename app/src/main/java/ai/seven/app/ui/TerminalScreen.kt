package ai.seven.app.ui

import ai.seven.app.Install
import ai.seven.app.runtime.RuntimeManager
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

// Keluaran terminal disimpan global agar tidak hilang saat berpindah layar
object TerminalLog {
    var text by mutableStateOf("")
    var busy by mutableStateOf(false)
    @Volatile var current: Process? = null

    @Synchronized
    fun append(s: String) { text = (text + s).takeLast(20_000) }
}

// Setiap perintah dijalankan sebagai proses baru di dalam Debian (PRoot).
// Catatan: tidak ada shell yang tersimpan, jadi `cd` tidak terbawa ke perintah berikutnya.
private fun execute(rt: RuntimeManager, cmd: String) {
    if (cmd.isBlank() || TerminalLog.busy || Install.busy) return
    TerminalLog.busy = true
    TerminalLog.append("\n$ $cmd\n")
    Install.scope.launch {
        try {
            val p = rt.process(cmd)
            TerminalLog.current = p
            p.inputStream.bufferedReader().forEachLine { TerminalLog.append(it + "\n") }
            val code = p.waitFor()
            if (code != 0) TerminalLog.append("[keluar $code]\n")
        } catch (e: Throwable) {
            TerminalLog.append("GAGAL: ${e.message}\n")
        } finally {
            TerminalLog.current = null
            TerminalLog.busy = false
        }
    }
}

private fun stop() {
    TerminalLog.current?.destroy()
}

@Composable
fun TerminalScreen(rt: RuntimeManager) {
    var cmd by remember { mutableStateOf("") }
    val scroll = rememberScrollState()
    val ready = rt.installed && !TerminalLog.busy && !Install.busy

    // Ikuti keluaran terbaru
    LaunchedEffect(TerminalLog.text) { scroll.animateScrollTo(scroll.maxValue) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            if (rt.installed) "Debian siap" else "Debian belum diinstall. Tekan INSTALL DEBIAN dulu.",
            color = MaterialTheme.colorScheme.tertiary
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(380.dp)
                .background(Color(0xFF090D1D), RoundedCornerShape(12.dp))
                .padding(10.dp)
                .verticalScroll(scroll)
        ) {
            Text(
                TerminalLog.text.ifEmpty { "7Ai Terminal. Ketik perintah lalu tekan JALANKAN." },
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF20D779)
            )
        }
        OutlinedTextField(
            cmd, { cmd = it }, Modifier.fillMaxWidth(),
            label = { Text("Perintah") }, singleLine = true, enabled = ready
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                { val c = cmd.trim(); cmd = ""; execute(rt, c) },
                Modifier.weight(1f),
                enabled = ready && cmd.isNotBlank()
            ) { Text("JALANKAN") }
            OutlinedButton({ stop() }, Modifier.weight(1f), enabled = TerminalLog.busy) { Text("STOP") }
            OutlinedButton({ TerminalLog.text = "" }, Modifier.weight(1f), enabled = !TerminalLog.busy) { Text("BERSIH") }
        }
    }
}
