package ai.seven.app.ui

import ai.seven.app.Install
import ai.seven.app.hermes.HermesManager
import ai.seven.app.hermes.HermesService
import ai.seven.app.runtime.RuntimeManager
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
    val log: (String) -> Unit = { Install.log = (Install.log + it + "\n").takeLast(8000) }
    val wide = Modifier.fillMaxWidth()
    val provider = providers[providerIdx]

    // Buka layar: siapkan database, lalu tampilkan riwayat lama jika log kosong
    LaunchedEffect(Unit) {
        HermesManager.attach(ctx)
        if (Install.log.isEmpty()) {
            HermesManager.history().forEach { (role, content) ->
                if (role == "user") log("\nKamu: $content") else log(content)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                log("\nKamu: $m")
                HermesManager.chat(m) { Install.log = (Install.log + it).takeLast(8000) }
                log("")
            }
        }, wide, !Install.busy && message.isNotBlank()) { Text("KIRIM") }
        OutlinedButton({ HermesManager.clearHistory(); Install.log = "" }, wide, !Install.busy) { Text("HAPUS RIWAYAT") }
    }
}
