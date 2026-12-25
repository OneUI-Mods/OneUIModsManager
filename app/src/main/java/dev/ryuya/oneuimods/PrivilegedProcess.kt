package dev.ryuya.oneuimods

import android.content.Context
import java.io.File
import java.io.IOException
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import rikka.shizuku.Shizuku

internal object PrivilegedProcess {
    private const val MAX_OUTPUT = 16_384
    private val newProcess by lazy {
        Shizuku::class.java.getDeclaredMethod(
            "newProcess", Array<String>::class.java, Array<String>::class.java, String::class.java,
        ).apply { isAccessible = true }
    }

    /** 空文字や引用符を含む引数もシェル上で必ず一つの引数として扱う。 */
    fun shellCommand(arguments: List<String>): String = arguments.joinToString(" ") {
        require('\u0000' !in it)
        "'" + it.replace("'", "'\\''") + "'"
    }

    fun root(arguments: List<String>): Process =
        ProcessBuilder("su", "-c", shellCommand(arguments)).start()

    private fun shizuku(arguments: List<String>): Process =
        newProcess.invoke(null, arguments.toTypedArray(), null, null) as Process

    fun runCommand(
        context: Context,
        mode: InstallerPreference.Mode,
        arguments: List<String>,
        timeoutSeconds: Long,
        apk: File? = null,
    ) {
        require(mode.isPrivileged())
        val process = if (mode == InstallerPreference.Mode.ROOT) {
            root(arguments)
        } else {
            if (!AppInstaller.available(mode)) throw IOException(context.getString(AppInstaller.unavailableMessage(mode)))
            shizuku(arguments)
        }
        val io = Executors.newFixedThreadPool(4) { runnable ->
            Thread(runnable, "PrivilegedProcess").apply { isDaemon = true }
        }
        val deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds)
        fun remaining() = (deadline - System.nanoTime()).coerceAtLeast(0)
        try {
            val stdout = io.submit<ByteArray> { process.inputStream.use { it.readNBytes(MAX_OUTPUT) } }
            val stderr = io.submit<ByteArray> { process.errorStream.use { it.readNBytes(MAX_OUTPUT) } }
            val input = io.submit {
                process.outputStream.use { output -> apk?.inputStream()?.use { it.copyTo(output) } }
            }
            // Shizuku の終了待ちでポーリングを避けるため待機スレッドを使う。
            val exit = io.submit<Int> { process.waitFor() }
            val code = exit.get(remaining(), TimeUnit.NANOSECONDS)
            val output = stdout.get(remaining(), TimeUnit.NANOSECONDS)
            val error = stderr.get(remaining(), TimeUnit.NANOSECONDS)
            if (code != 0) {
                val detail = (error.toString(Charsets.UTF_8) + "\n" + output.toString(Charsets.UTF_8)).trim()
                throw IOException(detail.take(320).ifBlank { "Command exited with code $code." })
            }
            input.get(remaining(), TimeUnit.NANOSECONDS)
        } finally {
            runCatching { process.destroyForcibly() }
            io.shutdownNow()
        }
    }
}
