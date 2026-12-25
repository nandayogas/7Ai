package ai.seven.app

import ai.seven.app.runtime.RuntimeManager
import ai.seven.app.ui.HermesPanel
import ai.seven.app.ui.HomeGrid
import ai.seven.app.ui.FileManagerScreen
import ai.seven.app.ui.SevenTheme
import ai.seven.app.ui.TerminalScreen
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.*

// Di luar Activity agar proses instalasi tidak terulang saat layar diputar
object Install {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    var busy by mutableStateOf(false)
    var log by mutableStateOf("")

    // Disinkronkan: log ditulis dari beberapa thread (installer, gateway, UI)
    @Synchronized
    fun append(s: String) { log = (log + s).takeLast(20_000) }

    @Synchronized
    fun clearLog() { log = "" }

    fun start(rt: RuntimeManager) = task { rt.install { append(it + "\n") } }
    fun task(block: () -> Unit) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                block()
                append("BERHASIL\n")
            } catch (e: Throwable) {
                append("GAGAL: ${e.message}\n")
            } finally { busy = false }
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val rt = RuntimeManager(applicationContext)
        setContent {
            SevenTheme {
                var screen by remember { mutableStateOf("home") }
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(
                        Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
                        Arrangement.spacedBy(16.dp)
                    ) {
                        if (screen == "home") {
                            Text("7Ai", style = MaterialTheme.typography.displaySmall)
                            Text(
                                "Your AI. Your Rules. · v" + packageManager.getPackageInfo(packageName, 0).versionName,
                                color = MaterialTheme.colorScheme.tertiary
                            )
                            HomeGrid { screen = it }
                        } else {
                            OutlinedButton({ screen = "home" }, Modifier.fillMaxWidth()) { Text("← Kembali") }
                            when (screen) {
                                "chat" -> HermesPanel(rt)
                                "terminal" -> {
                                    LinuxSection(rt)
                                    TerminalScreen(rt)
                                }
                                "files" -> FileManagerScreen(rt)
                                else -> Text(
                                    "Belum tersedia. Segera hadir.",
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                            }
                            Text(Install.log.takeLast(4000), Modifier.fillMaxWidth(), fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LinuxSection(rt: RuntimeManager) {
    Button({ Install.start(rt) }, enabled = !Install.busy, modifier = Modifier.fillMaxWidth()) {
        Text(if (Install.busy) "Memproses…" else if (rt.installed) "UJI DEBIAN" else "INSTALL DEBIAN")
    }
}
