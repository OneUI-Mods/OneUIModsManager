package dev.ryuya.oneuimods

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dev.ryuya.oneuimods.InstallSession.Step
import dev.ryuya.oneuimods.InstallerPreference.Mode
import java.util.UUID
import rikka.shizuku.Shizuku

/** 操作を開始した画面だけが、再生成後も同じキューの次の処理を受け取る。 */
abstract class InstallerActivity : AppCompatActivity() {
    @JvmField protected var state: ManagerState? = null
    private val manager get() = requireNotNull(state)
    private val session get() = manager.installs
    private lateinit var screen: String
    private var resumed = false
    private var shutterDialog: androidx.appcompat.app.AlertDialog? = null
    private val changed = Runnable {
        refreshView()
        advance()
    }

    override fun onCreate(saved: Bundle?) {
        super.onCreate(saved)
        state = ManagerState.get(this)
        screen = saved?.getString("installer_screen") ?: UUID.randomUUID().toString()
        AppInstaller.ensureSuiInitialized(this)
        window.decorView.post { manager.loadCaches() }
    }

    override fun onSaveInstanceState(out: Bundle) {
        out.putString("installer_screen", screen)
        super.onSaveInstanceState(out)
    }

    override fun onDestroy() {
        shutterDialog?.dismiss()
        if (isFinishing && session.owner == screen) session.reset()
        super.onDestroy()
    }

    protected abstract fun refreshView()
    protected abstract fun refreshProgress()

    override fun onStart() {
        super.onStart()
        manager.add(changed, Runnable { refreshProgress() })
    }

    override fun onStop() {
        manager.remove(changed)
        super.onStop()
    }

    override fun onResume() {
        super.onResume()
        resumed = true
        InstalledApp.invalidate()
        ReadyStore.invalidate()
        refreshView()
        advance()
    }

    override fun onPause() {
        resumed = false
        super.onPause()
    }

    private fun advance() {
        if (!resumed || isFinishing || isDestroyed || session.owner != screen) return
        session.error?.let {
            session.reset()
            message(it)
            return
        }
        if (session.autoRepo != null) {
            if (manager.downloading) return
            if (manager.downloadError != null) {
                session.reset()
                return
            }
            session.step = Step.NEXT
        }
        val app = manager.find(session.installRepo) ?: return session.reset()
        when (session.step) {
            Step.NEXT -> prepare(app)
            Step.SHUTTER -> if (shutterDialog?.isShowing != true) promptShutter(app)
            Step.LAUNCH -> launchInstaller(app)
            else -> Unit
        }
    }

    private fun begin(repos: List<String>, automatic: Boolean = false): Boolean {
        if (repos.isEmpty()) return false
        if (session.begin(screen, repos, automatic)) return true
        Toast.makeText(this, R.string.installer_busy, Toast.LENGTH_SHORT).show()
        return false
    }

    protected fun download(repos: MutableList<String?>, automatic: Boolean) {
        val requested = repos.filterNotNull()
        if (requested.isEmpty() || manager.downloading) return
        if (automatic && !begin(requested, automatic = true)) return
        manager.downloading = true
        manager.downloadError = null
        manager.downloadRepo = requested.first()
        manager.notifyChanged()
        try {
            if (!manager.preferences.getBoolean("asked_notifications", false)) {
                manager.preferences.edit().putBoolean("asked_notifications", true).apply()
                if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
                    requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 104)
            }
            startForegroundService(
                Intent(this, DownloadService::class.java)
                    .putStringArrayListExtra("repos", ArrayList(requested)),
            )
        } catch (_: RuntimeException) {
            session.cancelAutomatic()
            manager.downloading = false
            manager.downloadRepo = ""
            manager.downloadError = ManagerState.DownloadError(requested.first(), "network")
            manager.notifyChanged()
        }
    }

    protected fun installPrepared(repos: MutableList<String?>) {
        if (begin(repos.filterNotNull())) advance()
    }

    protected fun install(repo: String) {
        if (begin(listOf(repo))) advance()
    }

    protected fun showShutterSetup(app: AppEntry, install: Boolean) {
        if (!ShutterMuteSetup.supports(app) || !begin(listOf(requireNotNull(app.repo)))) return
        session.grantOnly = !install
        advance()
    }

    private fun prepare(app: AppEntry) {
        if (!session.grantOnly) {
            val ready = ReadyStore.read(this, app) ?: return fail(R.string.error_version)
            session.ready = ready
        }
        if (ShutterMuteSetup.supports(app)) {
            session.step = Step.SHUTTER
            promptShutter(app)
            return
        }
        val config = InstallerPreference.read(manager.preferences)
        session.config = config
        when (config.mode) {
            Mode.ROOT -> runPrivileged(app)
            Mode.SHIZUKU, Mode.SUI -> requestInstallAccess(app, config.mode)
            Mode.DEFAULT -> {
                if (packageManager.canRequestPackageInstalls()) verifyExternal(app)
                else {
                    session.step = Step.SETTINGS
                    launchForInstall(
                        Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:$packageName")),
                        SOURCE_SETTINGS,
                    )
                }
            }
            Mode.CHOOSER, Mode.EXTERNAL -> verifyExternal(app)
        }
    }

    private fun fail(resource: Int) {
        session.reset()
        message(getString(resource))
    }

    private fun launchForInstall(intent: Intent, request: Int) {
        Ui.launch(this, intent, request) { fail(R.string.install_failed) }
    }

    private fun verifyExternal(app: AppEntry) {
        val state = manager
        val job = session
        val generation = job.generation
        val ready = requireNotNull(job.ready)
        job.step = Step.WORKING
        state.operations.execute {
            val failure = runCatching {
                ApkVerifier.verify(state.context, app, ready.file, ready.digest, ready.code)
            }.exceptionOrNull()
            if (failure != null) ReadyStore.clear(state.context, app, ready)
            state.main.post {
                if (job.generation == generation) {
                    if (failure == null) job.step = Step.LAUNCH
                    else job.reset(Ui.error(state.context, (failure as? ApkVerifier.Rejected)?.reason))
                }
                state.notifyChanged()
            }
        }
    }

    private fun launchInstaller(app: AppEntry) {
        val ready = requireNotNull(session.ready)
        if (ReadyStore.read(this, app) != ready) return fail(R.string.error_version)
        try {
            val uri = FileProvider.getUriForFile(this, BuildConfig.APPLICATION_ID + ".files", ready.file)
            val intent = if (session.config.mode == Mode.DEFAULT) {
                Intent(Intent.ACTION_INSTALL_PACKAGE)
                    .setDataAndType(uri, AppInstaller.MIME_APK)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    .putExtra(Intent.EXTRA_RETURN_RESULT, true)
            } else {
                AppInstaller.buildExternalIntent(this, uri, session.config)
                    ?: return fail(R.string.installer_external_unavailable)
            }
            session.step = Step.RESULT
            launchForInstall(intent, INSTALL_RESULT)
        } catch (_: RuntimeException) {
            fail(R.string.install_failed)
        }
    }

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        if (session.owner != screen) return
        if (request == SOURCE_SETTINGS && session.step == Step.SETTINGS) {
            if (packageManager.canRequestPackageInstalls()) session.step = Step.NEXT else session.reset()
            manager.notifyChanged()
        } else if (request == INSTALL_RESULT && session.step == Step.RESULT) {
            val app = manager.find(session.installRepo)
            val now = app?.let { InstalledApp.fresh(this, it) }
            if (app != null && now != null && now.code >= session.installCode) {
                ReadyStore.clear(this, app, requireNotNull(session.ready))
                session.complete()
            } else {
                if (session.config.mode == Mode.DEFAULT)
                    Toast.makeText(this, R.string.install_canceled, Toast.LENGTH_SHORT).show()
                session.reset()
            }
            InstalledApp.invalidate()
            manager.notifyChanged()
        }
    }

    internal fun verifyAndSaveShizukuInstaller(mode: Mode, request: Int) {
        AppInstaller.ensureSuiInitialized(this)
        if (!AppInstaller.available(mode)) {
            message(getString(AppInstaller.unavailableMessage(mode)))
            return
        }
        val state = manager
        requestAccess(state) { granted ->
            if (!state.selection.current(request)) return@requestAccess
            val context = state.context
            if (granted && AppInstaller.available(mode)) {
                InstallerPreference.write(state.preferences, InstallerPreference.Config(mode))
                state.notifyChanged()
                val label = context.getString(if (mode == Mode.SUI) R.string.installer_sui else R.string.installer_shizuku)
                Toast.makeText(context, context.getString(R.string.installer_shizuku_granted, label), Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, R.string.installer_shizuku_denied, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun requestInstallAccess(app: AppEntry, mode: Mode) {
        AppInstaller.ensureSuiInitialized(this)
        if (!AppInstaller.available(mode)) return fail(AppInstaller.unavailableMessage(mode))
        val state = manager
        val job = session
        val generation = job.generation
        job.step = Step.PERMISSION
        requestAccess(state) { granted ->
            if (generation != job.generation) return@requestAccess
            if (granted && AppInstaller.available(mode)) {
                startPrivileged(state, app, mode)
            } else {
                val denied = if (ShutterMuteSetup.supports(app)) R.string.shutter_access_denied
                    else R.string.installer_shizuku_denied
                job.reset(state.context.getString(denied))
                state.notifyChanged()
            }
        }
    }

    private fun promptShutter(app: AppEntry) {
        val available = AppInstaller.shizukuAvailable()
        val mode = if (AppInstaller.usesSui()) Mode.SUI else Mode.SHIZUKU
        val explanation = getString(if (session.grantOnly) R.string.shutter_grant_prompt else R.string.shutter_install_prompt)
        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle(R.string.shutter_setup_title)
            .setMessage(if (available) explanation else explanation + "\n\n" + getString(R.string.shutter_no_broker))
            .setNegativeButton(R.string.cancel) { _, _ -> session.reset() }
            .setOnCancelListener { session.reset() }
        if (available) {
            dialog.setPositiveButton(if (mode == Mode.SUI) R.string.shutter_sui else R.string.shutter_shizuku) { _, _ ->
                requestInstallAccess(app, mode)
            }
            dialog.setNeutralButton(R.string.shutter_root) { _, _ -> runPrivileged(app) }
        } else {
            dialog.setPositiveButton(R.string.shutter_root) { _, _ -> runPrivileged(app) }
        }
        shutterDialog = dialog.show()
        shutterDialog?.findViewById<android.widget.TextView>(android.R.id.message)
            ?.setLineSpacing(4 * resources.displayMetrics.density, 1f)
    }

    private fun runPrivileged(app: AppEntry) = startPrivileged(manager, app, Mode.ROOT)

    protected fun message(body: String?) {
        if (isFinishing || isDestroyed) return
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.error_title)
            .setMessage(body)
            .setPositiveButton(R.string.close, null)
            .show()
            .findViewById<android.widget.TextView>(android.R.id.message)
            ?.apply {
                setLineSpacing(4 * resources.displayMetrics.density, 1f)
                setTextIsSelectable(true)
            }
    }

    private companion object {
        const val SOURCE_SETTINGS = 101
        const val INSTALL_RESULT = 102
        private var permissionRequest = 104

        /** コールバックは画面を保持せず、要求ごとの番号で一度だけ処理する。 */
        fun requestAccess(state: ManagerState, result: (Boolean) -> Unit) {
            val request = ++permissionRequest
            lateinit var listener: Shizuku.OnRequestPermissionResultListener
            listener = Shizuku.OnRequestPermissionResultListener { code, permission ->
                if (code == request && Shizuku.removeRequestPermissionResultListener(listener)) {
                    result(permission == PackageManager.PERMISSION_GRANTED)
                }
            }
            val granted = try {
                if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) true
                else if (Shizuku.shouldShowRequestPermissionRationale()) false
                else {
                    Shizuku.addRequestPermissionResultListener(listener, state.main)
                    Shizuku.requestPermission(request)
                    return
                }
            } catch (_: RuntimeException) {
                Shizuku.removeRequestPermissionResultListener(listener)
                false
            }
            result(granted)
        }

        fun startPrivileged(state: ManagerState, app: AppEntry, mode: Mode) {
            val context = state.context
            val job = state.installs
            val generation = job.generation
            val ready = job.ready
            val shutter = ShutterMuteSetup.supports(app)
            job.step = Step.WORKING
            if (!shutter)
                Toast.makeText(context, context.getString(R.string.installer_installing, app.title), Toast.LENGTH_SHORT).show()
            state.operations.execute {
                var installed = false
                val failure = runCatching {
                    if (ready != null) {
                        if (shutter) ShutterMuteSetup.install(context, app, ready, mode)
                        else AppInstaller.installPrivileged(context, app, ready, mode)
                        installed = true
                        ReadyStore.clear(context, app, ready)
                    }
                    if (shutter) ShutterMuteSetup.grantPermission(context, app, mode)
                }.exceptionOrNull()
                if (failure is ApkVerifier.Rejected && ready != null) ReadyStore.clear(context, app, ready)
                InstalledApp.invalidate()
                state.main.post {
                    if (generation == job.generation) {
                        if (failure == null) {
                            val success = if (shutter) context.getString(R.string.shutter_granted)
                                else context.getString(R.string.installer_installed, app.title)
                            Toast.makeText(context, success, Toast.LENGTH_SHORT).show()
                            job.complete()
                        } else {
                            val detail = if (failure is ApkVerifier.Rejected) Ui.error(context, failure.reason)
                                else failure.cause?.localizedMessage ?: failure.localizedMessage.orEmpty()
                            val resource = when {
                                !shutter -> R.string.installer_privileged_failed
                                installed -> R.string.shutter_installed_grant_failed
                                ready != null -> R.string.shutter_install_failed
                                else -> R.string.shutter_grant_failed
                            }
                            job.reset(context.getString(resource, detail))
                        }
                    }
                    state.notifyChanged()
                }
            }
        }
    }
}
