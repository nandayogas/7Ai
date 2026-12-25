package ai.seven.app.hermes

import ai.seven.app.runtime.RuntimeManager
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.concurrent.thread

// id = nilai model.provider di config Hermes, envVar = nama variabel di ~/.hermes/.env
data class HermesProvider(val id: String, val label: String, val envVar: String)

object HermesManager {
    private const val URL_BASE = "http://127.0.0.1:8642"
    private var gateway: Process? = null
    private var token = ""
    private var store: ChatStore? = null
    private const val MAX_CONTEXT = 40 // jumlah pesan terakhir yang dikirim sebagai konteks

    /** True hanya jika proses gateway benar-benar hidup. */
    val running: Boolean get() = gateway?.isAlive == true

    val PROVIDERS = listOf(
        HermesProvider("openrouter", "OpenRouter", "OPENROUTER_API_KEY"),
        HermesProvider("deepseek", "DeepSeek", "DEEPSEEK_API_KEY"),
        HermesProvider("gemini", "Google Gemini", "GOOGLE_API_KEY"),
        HermesProvider("openai-api", "OpenAI", "OPENAI_API_KEY"),
        HermesProvider("nvidia", "NVIDIA NIM", "NVIDIA_API_KEY"),
    )

    fun attach(ctx: Context) {
        if (store == null) store = ChatStore(ctx)
    }

    fun history(): List<Pair<String, String>> = store?.all().orEmpty()

    fun clearHistory() {
        store?.clear()
    }

    fun install(rt: RuntimeManager, log: (String) -> Unit) {
        check(rt.installed) { "Install Debian dulu" }
        rt.run(
            "export DEBIAN_FRONTEND=noninteractive; apt-get update && " +
            "apt-get install -y curl git ca-certificates xz-utils && " +
            "curl -fsSL https://hermes-agent.nousresearch.com/install.sh -o /tmp/hermes.sh && " +
            "bash /tmp/hermes.sh --skip-setup --non-interactive --skip-browser --skip-computer-use && " +
            "hermes --version", log
        )
    }

    fun start(rt: RuntimeManager, provider: HermesProvider, key: String, model: String, log: (String) -> Unit) {
        require(key.isNotBlank() && key.none { it.isWhitespace() }) { "API key ${provider.label} belum benar" }
        require(Regex("[A-Za-z0-9._:/-]+").matches(model)) { "Nama model tidak valid" }
        gateway?.destroy()
        token = UUID.randomUUID().toString()
        // provider.id berasal dari daftar PROVIDERS, bukan input user
        rt.run("hermes config set model.provider ${provider.id} && hermes config set model.default '$model'", log)
        // Ditulis langsung ke file agar key tidak muncul di argumen proses atau log.
        // Key provider lain ikut dihapus agar tidak ada key lama yang tertinggal.
        val env = rt.file("root/.hermes/.env")
        env.parentFile!!.mkdirs()
        val ours = PROVIDERS.map { it.envVar } + listOf("API_SERVER_ENABLED", "API_SERVER_KEY")
        val kept = if (env.exists()) env.readLines().filterNot { l -> ours.any { l.startsWith("$it=") } } else emptyList()
        val fresh = listOf("API_SERVER_ENABLED=true", "API_SERVER_KEY=$token", "${provider.envVar}=$key")
        env.writeText((kept + fresh).joinToString("\n") + "\n")

        val p = rt.process("exec hermes gateway")
        gateway = p
        thread { runCatching { p.inputStream.bufferedReader().forEachLine(log) } }
        repeat(90) {
            check(p.isAlive) { "Gateway berhenti" }
            val ok = runCatching {
                val c = open("/health")
                try { c.responseCode == 200 } finally { c.disconnect() }
            }.getOrDefault(false)
            if (ok) return
            Thread.sleep(2000)
        }
        error("Gateway tidak merespons")
    }

    fun chat(message: String, onToken: (String) -> Unit) {
        val s = checkNotNull(store) { "Riwayat belum siap" }
        check(running) { "Hermes belum berjalan. Tekan START HERMES dulu." }

        // Pesan baru baru disimpan setelah balasan lengkap diterima, supaya request yang gagal
        // tidak meninggalkan pesan user tanpa jawaban di riwayat.
        val msgs = JSONArray()
        (s.all().takeLast(MAX_CONTEXT) + ("user" to message)).forEach { (role, content) ->
            msgs.put(JSONObject().put("role", role).put("content", content))
        }

        val c = open("/v1/chat/completions")
        c.doOutput = true
        c.setRequestProperty("Content-Type", "application/json")
        val body = JSONObject().put("model", "hermes-agent").put("stream", true).put("messages", msgs)
        c.outputStream.use { it.write(body.toString().toByteArray()) }
        check(c.responseCode == 200) { "HTTP ${c.responseCode}" }
        val reply = StringBuilder()
        c.inputStream.bufferedReader().forEachLine { line ->
            val data = line.removePrefix("data:").trim()
            if (line.startsWith("data:") && data.startsWith("{")) {
                val delta = JSONObject(data).optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("delta")
                val text = if (delta == null || delta.isNull("content")) "" else delta.optString("content")
                if (text.isNotEmpty()) { reply.append(text); onToken(text) }
            }
        }
        check(reply.isNotEmpty()) { "Balasan kosong dari Hermes" }
        s.add("user", message)
        s.add("assistant", reply.toString())
    }

    // Menghentikan gateway dan melepas layanan foreground
    fun stop(ctx: Context) {
        gateway?.destroy()
        gateway = null
        ai.seven.app.hermes.HermesService.stop(ctx)
    }

    private fun open(path: String) = (URL(URL_BASE + path).openConnection() as HttpURLConnection).apply {
        connectTimeout = 3000
        readTimeout = 300_000
        setRequestProperty("Authorization", "Bearer $token")
    }
}
