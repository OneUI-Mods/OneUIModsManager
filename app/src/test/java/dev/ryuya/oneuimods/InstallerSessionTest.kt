package dev.ryuya.oneuimods

import dev.ryuya.oneuimods.InstallerPreference.Mode
import java.io.File
import org.junit.Assert.*
import org.junit.Test

class InstallerSessionTest {
    @Test
    fun recreationRetainsProgressButTerminalFailureCannotRestart() {
        val session = InstallSession()
        val screen = "original"
        assertTrue(session.begin(screen, listOf("OneUIModsManager", "first", "second")))
        session.step = InstallSession.Step.WORKING
        assertFalse(session.begin("other", listOf("app")))
        session.complete()
        assertEquals(screen, session.owner)
        assertEquals("second", session.installRepo)
        assertEquals(InstallSession.Step.NEXT, session.step)
        session.complete()
        assertEquals("OneUIModsManager", session.installRepo)
        session.ready = ReadyStore.Ready(File("unused"), 5, "", "", "", false, 0, "", "", 0)
        session.step = InstallSession.Step.RESULT
        val previous = session.generation
        session.reset("unavailable")
        assertNotEquals(previous, session.generation)
        assertNull(session.installRepo)
        assertNull(session.autoRepo)
        assertEquals(0L, session.installCode)
        session.reset()
        assertNull(session.owner)
        assertTrue(session.begin("other", listOf("app")))
    }

    @Test
    fun laterSelectionInvalidatesDelayedRootResult() {
        val selection = InstallerPreference.Selection()
        val root = selection.begin()
        val other = selection.begin()
        assertFalse(selection.current(root))
        assertTrue(selection.current(other))
    }

    @Test
    fun listedAndExecutableBackendsUseTheSameBinder() {
        for (connected in listOf(false, true)) for (sui in listOf(false, true)) {
            val options = InstallerDialog.visibleBuiltInModes(connected, sui, Mode.DEFAULT)
            for (mode in listOf(Mode.SHIZUKU, Mode.SUI)) {
                val enabled = AppInstaller.available(mode, connected, sui)
                assertEquals(connected && (sui == (mode == Mode.SUI)), enabled)
                assertEquals(enabled, options.any { it.mode == mode && !it.unavailable })
            }
        }
    }

    @Test
    fun shellArgumentsPreserveSpacesQuotesAndEmptyValues() {
        assertEquals(
            "'pm' 'a b' '' 'one'\\''two' '\$value' 'a;b' 'x\ny'",
            PrivilegedProcess.shellCommand(listOf("pm", "a b", "", "one'two", "\$value", "a;b", "x\ny")),
        )
        assertThrows(IllegalArgumentException::class.java) {
            PrivilegedProcess.shellCommand(listOf("a\u0000b"))
        }
    }

    @Test
    fun externalLabelIsResolvedOnlyAfterResumeOrChange() {
        val cache = InstallerPreference.SummaryCache()
        val external = InstallerPreference.Config(Mode.EXTERNAL, "dev.example/.Install")
        var lookups = 0
        repeat(100) { cache.resolve(external) { (++lookups).toString() } }
        assertEquals(1, lookups)
        cache.invalidate()
        assertEquals("2", cache.resolve(external) { (++lookups).toString() })
        assertEquals("3", cache.resolve(external.copy(component = "other/.Install")) { (++lookups).toString() })
    }
}
