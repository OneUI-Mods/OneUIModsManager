package dev.ryuya.oneuimods

import java.io.InterruptedIOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Test

class DownloadServiceTest {
    private class Connection : HttpURLConnection(URL("https://github.com/")) {
        var disconnected = false
        override fun connect() {}
        override fun usingProxy() = false
        override fun disconnect() { disconnected = true }
    }

    @Test
    fun cancellationBetweenVerificationAndMoveRefusesCommitAndClearsAutomaticInstall() {
        val run = DownloadRun()
        val session = InstallSession()
        session.begin("screen", listOf("app"), automatic = true)
        val verified = CountDownLatch(1)
        val resume = CountDownLatch(1)
        val worker = Executors.newSingleThreadExecutor()
        try {
            val result = worker.submit<Boolean> {
                run.checkActive()
                verified.countDown()
                check(resume.await(5, TimeUnit.SECONDS))
                var saved = false
                assertThrows(InterruptedIOException::class.java) { run.commit { saved = true } }
                saved
            }
            assertTrue(verified.await(5, TimeUnit.SECONDS))
            run.cancel(session::cancelAutomatic)
            resume.countDown()
            assertFalse(result.get(5, TimeUnit.SECONDS))
            assertNull(session.autoRepo)
            assertEquals(InstallSession.Step.IDLE, session.step)
        } finally {
            resume.countDown()
            worker.shutdownNow()
        }
    }

    @Test
    fun onTimeoutDisconnectsResetsRemovesNotificationAndStopsEvenIfRemovalFails() {
        val run = DownloadRun()
        val connection = Connection()
        val events = mutableListOf<String>()
        run.track(connection)
        assertThrows(IllegalStateException::class.java) {
            run.onTimeout(
                clearAutomatic = { events += "cancel" },
                reset = {
                    assertTrue(run.canceled)
                    assertTrue(connection.disconnected)
                    events += "reset"
                },
                removeNotification = { events += "remove"; error("notification") },
                stop = { events += "stop" },
            )
        }
        assertEquals(listOf("cancel", "reset", "remove", "stop"), events)
        assertThrows(InterruptedIOException::class.java) { run.commit { fail() } }
        assertThrows(InterruptedIOException::class.java) { run.track(Connection()) }
    }

    @Test
    fun cancellationBeforeConnectingClosesTheConnectionAndSkipsResponse() {
        val run = DownloadRun()
        val connection = Connection()
        run.cancel {}
        assertThrows(InterruptedIOException::class.java) {
            Network.openWithFactory(connection.url.toString(), "*/*", null, track = run::track) { connection }
        }
        assertTrue(connection.disconnected)
    }
}
