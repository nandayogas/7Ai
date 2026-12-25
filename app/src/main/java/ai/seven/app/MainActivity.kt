package ai.seven.app

import ai.seven.app.runtime.RuntimeManager
import ai.seven.app.ui.SevenTheme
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
private object Install {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    var busy by mutableStateOf(false)
    var log by mutableStateOf("")
    fun start(rt: RuntimeManager) {
        if (busy) return
        busy = true
        scope.launch {
            try {
                rt.install { log += it + "\n" }
                log += "BERHASIL\n"
            } catch (e: Throwable) {
                log += "GAGAL: ${e.message}\n"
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
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    Column(Modifier.safeDrawingPadding().padding(20.dp), Arrangement.spacedBy(16.dp)) {
                        Text("7Ai", style = MaterialTheme.typography.displaySmall)
                        Text("Your AI. Your Rules.", color = MaterialTheme.colorScheme.tertiary)
                        Button({ Install.start(rt) }, enabled = !Install.busy, modifier = Modifier.fillMaxWidth()) {
                            Text(if (Install.busy) "Memproses…" else if (rt.installed) "UJI DEBIAN" else "INSTALL DEBIAN")
                        }
                        Text(Install.log, Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
    }
}
