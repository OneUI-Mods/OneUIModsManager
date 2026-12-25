package dev.ryuya.oneuimods

import java.util.ArrayDeque

/** メインスレッドで進めるインストールキュー。再生成前の画面やダイアログを保持しない。 */
internal class InstallSession {
    enum class Step { IDLE, DOWNLOAD, NEXT, SETTINGS, SHUTTER, PERMISSION, WORKING, LAUNCH, RESULT, ERROR }

    private val queue = ArrayDeque<String>()
    var owner: String? = null
        private set
    var step = Step.IDLE
    var generation = 0L
        private set
    val installRepo: String? get() = queue.peek()
    val autoRepo: String? get() = installRepo.takeIf { step == Step.DOWNLOAD }
    var ready: ReadyStore.Ready? = null
    val installCode: Long get() = ready?.code ?: 0L
    var config = InstallerPreference.Config()
    var grantOnly = false
    var error: String? = null
        private set

    fun begin(screen: String, repos: List<String>, automatic: Boolean = false): Boolean {
        if (step != Step.IDLE || repos.isEmpty()) return false
        generation++
        owner = screen
        for (repo in repos.distinct()) if (repo != MANAGER) queue.add(repo)
        if (MANAGER in repos) queue.add(MANAGER)
        step = if (automatic) Step.DOWNLOAD else Step.NEXT
        return true
    }

    fun cancelAutomatic() {
        if (step == Step.DOWNLOAD) reset()
    }

    fun complete() {
        queue.remove()
        ready = null
        if (queue.isEmpty()) reset() else step = Step.NEXT
    }

    fun reset(failure: String? = null) {
        generation++
        queue.clear()
        ready = null
        grantOnly = false
        config = InstallerPreference.Config()
        error = failure
        if (failure == null) owner = null
        step = if (failure == null) Step.IDLE else Step.ERROR
    }

    private companion object {
        const val MANAGER = "OneUIModsManager"
    }
}
