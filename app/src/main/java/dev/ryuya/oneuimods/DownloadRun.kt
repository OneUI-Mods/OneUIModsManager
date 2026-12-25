package dev.ryuya.oneuimods

import java.io.InterruptedIOException
import java.net.HttpURLConnection

/** 取り消しと保存を直列化する。検証と通信の間はロックを保持しない。 */
internal class DownloadRun(
    private val disconnect: (HttpURLConnection) -> Unit = { it.disconnect() },
) {
    @Volatile var canceled = false
        private set
    private var connection: HttpURLConnection? = null

    fun checkActive() {
        if (canceled) throw InterruptedIOException("Canceled")
    }

    @Synchronized
    fun track(next: HttpURLConnection) {
        checkActive()
        connection = next
    }

    @Synchronized
    fun releaseConnection() {
        connection = null
    }

    @Synchronized
    fun commit(save: () -> Unit) {
        checkActive()
        save()
    }

    fun cancel(clearAutomatic: () -> Unit) {
        val active = synchronized(this) {
            canceled = true
            connection.also { connection = null }
        }
        clearAutomatic()
        if (active != null) runCatching { disconnect(active) }
    }

    fun onTimeout(
        clearAutomatic: () -> Unit,
        reset: () -> Unit,
        removeNotification: () -> Unit,
        stop: () -> Unit,
    ) {
        try {
            cancel(clearAutomatic)
            reset()
        } finally {
            try {
                removeNotification()
            } finally {
                stop()
            }
        }
    }
}
