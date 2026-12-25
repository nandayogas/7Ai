package ai.seven.app.hermes

import ai.seven.app.runtime.RuntimeManager
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID
import kotlin.concurrent.thread

object HermesManager {
    private const val URL_BASE = "http://127.0.0.1:8642"
    private var gateway: Process? = null
    private var token = ""
    private var store: ChatStore? = null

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

    fun start(rt: RuntimeManager, key: String, model: String, log: (String) -> Unit) {
        require(key.isNotBlank() && key.none { it.isWhitespace() }) { "API key OpenRouter belum benar" }
        require(Regex("[A-Za-z0-9._:/-]+").matches(model)) { "Nama model tidak valid" }
        gateway?.destroy()
        token = UUID.randomUUID().toString()
        rt.run("hermes config set model.provider openrouter && hermes config set model.default '$model'", log)
        // Ditulis langsung ke file agar key tidak muncul di argumen proses atau log
        val env = rt.file("root/.hermes/.env")
        env.parentFile!!.mkdirs()
        val ours = listOf("API_SERVER_ENABLED=", "API_SERVER_KEY=", "OPENROUTER_API_KEY=")
        val kept = if (env.exists()) env.readLines().filterNot { l -> ours.any { l.startsWith(it) } } else emptyList()
        env.writeText((kept + listOf("${ours[0]}true", "${ours[1]}$token", "${ours[2]}$key")).joinToString("\n") + "\n")

        val p = rt.process("exec hermes gateway")
        gateway = p
        thread { runCatching { p.inputStream.bufferedReader().forEachLine(log) } }
        repeat(90) {
            check(p.isAlive) { "Gateway berhenti" }
            if (runCatching { open("/health").responseCode == 200 }.getOrDefault(false)) return
            Thread.sleep(2000)
        }
        error("Gateway tidak merespons")
    }

    fun chat(message: String, onToken: (String) -> Unit) {
        val s = checkNotNull(store) { "Riwayat belum siap" }
        s.add("user", message)

        val msgs = JSONArray()
        s.all().forEach { (role, content) ->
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
        s.add("assistant", reply.toString())
    }

    private fun open(path: String) = (URL(URL_BASE + path).openConnection() as HttpURLConnection).apply {
        connectTimeout = 3000
        readTimeout = 300_000
        setRequestProperty("Authorization", "Bearer $token")
    }
}
