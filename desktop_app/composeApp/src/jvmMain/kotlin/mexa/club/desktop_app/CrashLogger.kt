package mexa.club.desktop_app

import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date

/**
 * Ushlanmagan xatolarni `~/.mexa/crash/` ga yozadi (oxirgi 10 tasi saqlanadi).
 * Sentry kabi tashqi servissiz minimal crash reporting.
 */
object CrashLogger {

    private const val MAX_LOGS = 10

    fun install() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { write(thread, error) }
                .onFailure { System.err.println("[CrashLogger] log yozilmadi: ${it.message}") }
            System.err.println("[CrashLogger] ${thread.name}: ${error.javaClass.name}: ${error.message}")
            previous?.uncaughtException(thread, error)
        }
    }

    internal fun write(
        thread: Thread,
        error: Throwable,
        dir: File = defaultDir(),
        now: Long = System.currentTimeMillis(),
    ): File {
        dir.mkdirs()
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss").format(Date(now))
        val file = File(dir, "crash-$stamp-${thread.id}.log")
        val stack = StringWriter().also { sw -> error.printStackTrace(PrintWriter(sw)) }
        file.writeText(
            buildString {
                appendLine("time=${Date(now)}")
                appendLine("thread=${thread.name} (id=${thread.id})")
                appendLine("error=${error.javaClass.name}: ${error.message}")
                appendLine("---")
                append(stack.toString())
            }
        )
        prune(dir)
        return file
    }

    internal fun defaultDir(): File = File(System.getProperty("user.home"), ".mexa/crash")

    private fun prune(dir: File) {
        dir.listFiles { f -> f.isFile && f.name.startsWith("crash-") }
            ?.sortedByDescending { it.lastModified() }
            ?.drop(MAX_LOGS)
            ?.forEach { runCatching { it.delete() } }
    }
}
