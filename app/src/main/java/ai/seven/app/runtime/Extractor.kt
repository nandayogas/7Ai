package ai.seven.app.runtime

import android.system.Os
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.xz.XZCompressorInputStream
import java.io.File

object Extractor {
    fun extract(archive: File, root: File) {
        root.deleteRecursivelySafe()
        root.mkdirs()
        val base = root.canonicalPath
        val hardLinks = mutableListOf<Pair<File, String>>()
        TarArchiveInputStream(XZCompressorInputStream(archive.inputStream().buffered())).use { tar ->
            while (true) {
                val e = tar.nextEntry ?: break
                val out = File(root, e.name)
                val parent = out.parentFile!!.canonicalPath
                require(".." !in e.name.split('/') && (parent == base || parent.startsWith("$base/") || out == root)) {
                    "Path tidak aman: ${e.name}"
                }
                out.parentFile!!.mkdirs()
                when {
                    e.isDirectory -> out.mkdirs()
                    e.isSymbolicLink -> Os.symlink(e.linkName, out.path)
                    e.isLink -> hardLinks += out to e.linkName // Android melarang hard link
                    e.isFile -> out.outputStream().use { tar.copyTo(it) }
                    else -> continue // device node dilewati
                }
                if (!e.isSymbolicLink && !e.isLink) Os.chmod(out.path, (e.mode and 511) or if (e.isDirectory) 448 else 384)
            }
        }
        for ((out, target) in hardLinks) {
            val src = File(root, target)
            require(src.canonicalPath.startsWith("$base/")) { "Link tidak aman: $target" }
            src.copyTo(out, true)
            out.setExecutable(src.canExecute())
        }
    }

    /** Hapus tanpa mengikuti symlink. */
    fun File.deleteRecursivelySafe() {
        val link = runCatching { android.system.OsConstants.S_ISLNK(Os.lstat(path).st_mode) }.getOrDefault(false)
        if (!link) listFiles()?.forEach { it.deleteRecursivelySafe() }
        delete()
    }
}
