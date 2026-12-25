package ai.seven.app.runtime

import android.content.Context
import ai.seven.app.runtime.Extractor.deleteRecursivelySafe
import java.io.File

class RuntimeManager(private val ctx: Context) {
    private val dir = File(ctx.filesDir, "runtime").apply { mkdirs() }
    private val rootfs = File(dir, "debian")
    val installed get() = File(dir, "installed").exists()

    fun install(log: (String) -> Unit) {
        if (!installed) {
            check(dir.usableSpace > 2_000_000_000L) { "Butuh ruang kosong minimal 2 GB" }
            var archive: File? = null
            for (attempt in 1..3) {
                try { archive = Downloader.rootfs(dir, log); break }
                catch (e: Exception) { log("Percobaan $attempt gagal: ${e.message}"); if (attempt == 3) throw e }
            }
            val tmp = File(dir, "debian.tmp")
            log("Mengekstrak Debian…")
            Extractor.extract(archive!!, tmp)
            rootfs.deleteRecursivelySafe()
            check(tmp.renameTo(rootfs)) { "Gagal memindahkan rootfs" }
            File(rootfs, "etc/resolv.conf").apply { delete(); writeText("nameserver 1.1.1.1\n") }
        }
        log(run("uname -a; cat /etc/debian_version"))
        File(dir, "installed").writeText("ok")
        archive().delete()
    }

    private fun archive() = File(dir, "rootfs.tar.xz")

    fun run(command: String, log: (String) -> Unit = {}): String {
        val p = process(command)
        val tail = ArrayDeque<String>()
        p.inputStream.bufferedReader().forEachLine {
            log(it); tail.addLast(it); if (tail.size > 40) tail.removeFirst()
        }
        val code = p.waitFor()
        val out = tail.joinToString("\n")
        check(code == 0) { "PRoot keluar $code: $out" }
        return out
    }

    fun file(path: String) = File(rootfs, path)

    fun process(command: String): Process {
        val lib = ctx.applicationInfo.nativeLibraryDir
        val pb = ProcessBuilder(
            "$lib/libproot.so", "-0", "--link2symlink", "--kill-on-exit",
            "-r", rootfs.path, "-b", "/dev", "-b", "/proc", "-b", "/sys", "-w", "/root",
            "/usr/bin/env", "-i", "HOME=/root", "TERM=xterm",
            "PATH=/root/.local/bin:/root/.hermes/hermes-agent/.hermes/bin:/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin",
            "/bin/sh", "-c", command
        ).redirectErrorStream(true)
        pb.environment()["LD_LIBRARY_PATH"] = lib
        pb.environment()["PROOT_LOADER"] = "$lib/libproot-loader.so"
        pb.environment()["PROOT_TMP_DIR"] = ctx.cacheDir.path
        return pb.start()
    }
}
