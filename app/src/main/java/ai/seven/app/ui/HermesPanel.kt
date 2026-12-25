package ai.seven.app.ui

import ai.seven.app.Install
import ai.seven.app.hermes.HermesManager
import ai.seven.app.hermes.HermesService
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun HermesPanel(rt: RuntimeManager) {
    val ctx = LocalContext.current
    val providers = HermesManager.PROVIDERS
    var providerIdx by remember { mutableStateOf(0) }
    var key by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    // Log instalasi/gateway dan isi chat dipisah supaya baris log tidak menyela balasan AI
    val log: (String) -> Unit = { Install.append(it + "\n") }
    val wide = Modifier.fillMaxWidth()
    val provider = providers[providerIdx]
    val chatScroll = rememberScrollState()

    // Buka layar: siapkan database, lalu muat riwayat lama jika tampilan chat masih kosong
    LaunchedEffect(Unit) {
        HermesManager.attach(ctx)
        if (ChatLog.text.isEmpty()) {
            HermesManager.history().forEach { (role, content) ->
                ChatLog.append(if (role == "user") "\nKamu: $content\n" else "$content\n")
            }
        }
    }
    LaunchedEffect(ChatLog.text) { chatScroll.animateScrollTo(chatScroll.maxValue) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(320.dp)
                .background(Color(0xFF090D1D), RoundedCornerShape(12.dp))
                .padding(10.dp)
                .verticalScroll(chatScroll)
        ) {
            Text(ChatLog.text.ifEmpty { "Belum ada percakapan." }, fontFamily = FontFamily.Monospace)
        }
        OutlinedButton({ Install.task { HermesManager.install(rt, log) } }, wide, !Install.busy) { Text("INSTALL HERMES") }
        OutlinedButton({ providerIdx = (providerIdx + 1) % providers.size }, wide, !Install.busy) {
            Text("Provider: ${provider.label} (ganti)")
        }
        OutlinedTextField(key, { key = it.trim() }, wide, label = { Text("API key ${provider.label}") },
            visualTransformation = PasswordVisualTransformation(), singleLine = true)
        OutlinedTextField(model, { model = it.trim() }, wide, label = { Text("ID model") }, singleLine = true)
        Button({
            Install.task {
                HermesManager.start(rt, provider, key, model, log)
                HermesService.start(ctx)
            }
        }, wide, !Install.busy) { Text("START HERMES") }
        OutlinedButton({ HermesManager.stop(ctx) }, wide, !Install.busy) { Text("STOP HERMES") }
        OutlinedTextField(message, { message = it }, wide, label = { Text("Pesan") }, maxLines = 3)
        Button({
            val m = message; message = ""
            Install.task {
                ChatLog.append("\nKamu: $m\n")
                HermesManager.chat(m) { ChatLog.append(it) }
                ChatLog.append("\n")
            }
        }, wide, !Install.busy && message.isNotBlank()) { Text("KIRIM") }
        OutlinedButton({ HermesManager.clearHistory(); ChatLog.clear() }, wide, !Install.busy) { Text("HAPUS RIWAYAT") }
    }
}

// Isi percakapan, terpisah dari log instalasi. Global agar tidak hilang saat berpindah layar.
object ChatLog {
    var text by mutableStateOf("")

    @Synchronized
    fun append(s: String) { text = (text + s).takeLast(30_000) }

    @Synchronized
    fun clear() { text = "" }
}
