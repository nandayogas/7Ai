package ai.seven.app.runtime

import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

object Downloader {
    private const val BASE = "https://images.linuxcontainers.org/images/debian/trixie/arm64/default/"

    private fun open(url: String) = (URL(url).openConnection() as HttpURLConnection).apply {
        connectTimeout = 20_000
        readTimeout = 30_000
    }
    private fun text(url: String) = open(url).inputStream.bufferedReader().use { it.readText() }

    fun rootfs(dir: File, log: (String) -> Unit): File {
        val pin = File(dir, "source.url") // versi dikunci agar resume konsisten
        val part = File(dir, "rootfs.tar.xz")
        if (!pin.exists()) {
            val latest = Regex("""\d{8}_\d{2}(:|%3A)\d{2}""").findAll(text(BASE))
                .map { it.value }.maxOrNull() ?: error("Daftar image Debian tidak terbaca")
            part.delete()
            pin.writeText("$BASE$latest/")
        }
        val folder = pin.readText()
        // 404/410: versi yang dikunci sudah dihapus dari server. Lepas kunci supaya percobaan
        // berikutnya memilih versi terbaru. Gangguan jaringan biasa tidak menghapus apa pun (resume tetap jalan).
        val sums = try {
            text(folder + "SHA256SUMS")
        } catch (e: java.io.FileNotFoundException) {
            pin.delete(); part.delete()
            error("Versi image Debian sudah tidak tersedia, memilih versi baru pada percobaan berikutnya")
        }
        val expected = sums.lineSequence()
            .firstOrNull { it.trim().endsWith("rootfs.tar.xz") }?.substringBefore(' ')
            ?: run { pin.delete(); error("Checksum tidak ditemukan") }

        if (!part.exists() || sha256(part) != expected) {
            val have = part.length()
            val c = open(folder + "rootfs.tar.xz")
            if (have > 0) c.setRequestProperty("Range", "bytes=$have-")
            if (c.responseCode == 416) { part.delete(); error("File parsial rusak, diulang") }
            check(c.responseCode in 200..299) { "HTTP ${c.responseCode}" }
            val resume = c.responseCode == 206
            var done = if (resume) have else 0L
            var mark = done
            c.inputStream.use { input ->
                FileOutputStream(part, resume).use { out ->
                    val buf = ByteArray(65536)
                    while (true) {
                        val n = input.read(buf)
                        if (n < 0) break
                        out.write(buf, 0, n)
                        done += n
                        if (done - mark >= 5_000_000) { mark = done; log("Unduh ${done / 1_000_000} MB") }
                    }
                }
            }
        }
        if (sha256(part) != expected) { part.delete(); error("Checksum tidak cocok") }
        log("Checksum SHA-256 cocok")
        return part
    }

    private fun sha256(f: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        f.inputStream().use { s ->
            val b = ByteArray(65536)
            while (true) { val n = s.read(b); if (n < 0) break; md.update(b, 0, n) }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }
}
