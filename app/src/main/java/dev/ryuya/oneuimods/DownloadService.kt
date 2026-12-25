package dev.ryuya.oneuimods

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.SystemClock
import java.io.File
import java.nio.file.Files
import java.util.LinkedHashSet
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.regex.Pattern

/* ユーザーが開始したダウンロードをフォアグラウンドで実行する。 */
class DownloadService : Service() {
    private val worker: ExecutorService = Executors.newSingleThreadExecutor()
    private var active: DownloadRun? = null
    private var state: ManagerState? = null

    // 以下の状態はメインスレッドでのみ読み書きする。
    private val running get() = active != null
    private var latestStartId: Int = 0

    override fun onCreate() {
        super.onCreate()
        state = ManagerState.get(this)
        getSystemService<NotificationManager?>(NotificationManager::class.java)
            ?.createNotificationChannel(
                NotificationChannel(
                    DownloadService.CHANNEL,
                    getString(R.string.download_channel),
                    NotificationManager.IMPORTANCE_LOW,
                ),
            )
    }

    override fun onStartCommand(intent: Intent?, flags: Int, id: Int): Int {
        latestStartId = id
        if (intent == null) {
            if (!running) stopSelf(latestStartId)
            return Service.START_NOT_STICKY
        }
        if ("cancel" == intent.getAction()) {
            active?.cancel { state!!.installs.cancelAutomatic() } ?: state!!.installs.cancelAutomatic()
            if (!running) stopSelf(latestStartId)
            return Service.START_NOT_STICKY
        }
        val currentState = state!!
        if (running) return Service.START_NOT_STICKY
        val run = DownloadRun { connection ->
            // 通信ライブラリが読み取り待ちでもメインスレッドで停止処理を続ける。
            Thread({ runCatching { connection.disconnect() } }, "OneUiDisconnect").start()
        }
        active = run
        currentState.downloading = true
        currentState.downloadPercent = 0
        currentState.downloadError = null
        val requested = intent.getStringArrayListExtra("repos").orEmpty()
        currentState.downloadRepo = requested.firstOrNull().orEmpty()
        currentState.notifyChanged()
        try {
            startForeground(
                NOTICE,
                notification(getString(R.string.preparing), 0),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
            worker.execute {
                var repo = requested.firstOrNull().orEmpty()
                var failure: String? = null
                try {
                    for (name in LinkedHashSet(requested)) {
                        run.checkActive()
                        repo = name
                        val app = currentState.find(name) ?: continue
                        val release = currentState.release(app) ?: continue
                        if (ReadyStore.read(this, app) != null) continue
                        postDownloadUpdate(run) {
                            it.downloadRepo = name
                            it.downloadPercent = 0
                            it.notifyChanged()
                        }
                        download(run, app, release)
                    }
                } catch (rejected: ApkVerifier.Rejected) {
                    failure = rejected.reason
                } catch (_: Exception) {
                    failure = "network"
                } finally {
                    currentState.main.post {
                        if (active === run) finishDownload(repo, if (run.canceled) "canceled" else failure)
                    }
                }
            }
        } catch (_: RuntimeException) {
            finishDownload(currentState.downloadRepo, "network")
        }
        return Service.START_NOT_STICKY
    }

    // 古いワーカーの通知で新しいダウンロードの表示を上書きしない。
    private fun postDownloadUpdate(run: DownloadRun, update: (ManagerState) -> Unit) {
        val manager = state!!
        manager.main.post {
            if (active === run && !run.canceled) update(manager)
        }
    }

    private fun reset(repo: String, error: String?) {
        active = null
        val manager = state!!
        if (error != null) manager.installs.cancelAutomatic()
        manager.downloadError = error?.let { ManagerState.DownloadError(repo, it) }
        manager.downloading = false
        manager.downloadRepo = ""
        manager.downloadPercent = 0
        manager.notifyChanged()
    }

    private fun finishDownload(repo: String, error: String?) {
        reset(repo, error)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf(latestStartId)
    }

    override fun onTimeout(startId: Int, fgsType: Int) {
        val manager = state!!
        (active ?: DownloadRun()).onTimeout(
            clearAutomatic = manager.installs::cancelAutomatic,
            reset = {
                reset(manager.downloadRepo, "canceled")
                worker.shutdownNow()
            },
            removeNotification = { stopForeground(STOP_FOREGROUND_REMOVE) },
            stop = { stopSelf() },
        )
    }

    private fun download(run: DownloadRun, app: AppEntry, release: Release) {
        val partial = try {
            ReadyStore.createPartial(this)
        } catch (_: Exception) {
            throw ApkVerifier.Rejected("storage")
        }
        try {
            val expected = transfer(run, app, release, partial)
            run.checkActive()
            val verified = requireNotNull(ApkVerifier.verify(this, app, partial, expected, release.versionCode))
            run.checkActive()
            run.commit { ReadyStore.save(this, app, partial, release, verified) }
            state!!.notifyChanged()
        } finally {
            run.releaseConnection()
            partial.delete()
        }
    }

    private fun transfer(run: DownloadRun, app: AppEntry, release: Release, partial: File): String {
        val asset = requireNotNull(release.apk)
        var expected = asset.digest.orEmpty()
        if (expected.startsWith("sha256:")) expected = expected.substring(7)
        if (!ReleasePolicy.sha256.matches(expected)) {
            if (release.checksums == null) throw ApkVerifier.Rejected("missing_hash")
            val sums = try {
                Network.text(release.checksums.url, null, 128000, track = run::track)!!.text
            } finally {
                run.releaseConnection()
            }
            run.checkActive()
            val line =
                Pattern.compile(
                    "(?m)^([a-fA-F0-9]{64})[ \t]+\\*?" +
                        Pattern.quote(requireNotNull(asset.name)) +
                        "[ \t]*$",
                )
            val match = line.matcher(sums.orEmpty())
            if (!match.find()) throw ApkVerifier.Rejected("missing_hash")
            expected = requireNotNull(match.group(1))
        }
        if (!ReleasePolicy.downloadUrl(app.repo, asset.url))
            throw ApkVerifier.Rejected("origin")
        val expectedSize = asset.size
        if (expectedSize < 1024 || expectedSize > 256L * 1024 * 1024)
            throw ApkVerifier.Rejected("size")
        val connection = Network.open(asset.url, run)
        try {
            connection.inputStream.use { input ->
                Files.newOutputStream(partial.toPath()).use { output ->
                    val bytes = ByteArray(65536)
                    var total = 0L
                    var last = 0L
                    while (true) {
                        run.checkActive()
                        val count = input.read(bytes)
                        if (count == -1) break
                        total += count
                        if (total > expectedSize) throw ApkVerifier.Rejected("size")
                        output.write(bytes, 0, count)
                        val now = SystemClock.elapsedRealtime()
                        if (now - last > 250) {
                            last = now
                            val percent = (total * 100 / expectedSize).toInt()
                            postDownloadUpdate(run) {
                                it.showProgress(percent)
                                if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                                    PackageManager.PERMISSION_GRANTED
                                ) {
                                    getSystemService(NotificationManager::class.java)
                                        ?.notify(NOTICE, notification(app.title, percent))
                                }
                            }
                        }
                    }
                    if (total != expectedSize) throw ApkVerifier.Rejected("size")
                }
            }
            return expected
        } finally {
            run.releaseConnection()
            connection.disconnect()
        }
    }

    private fun notification(title: String?, progress: Int): Notification {
        val open =
            PendingIntent.getActivity(
                this,
                0,
                Intent(this, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val cancel =
            PendingIntent.getService(
                this,
                1,
                Intent(this, DownloadService::class.java).setAction("cancel"),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        return android.app.Notification.Builder(this, DownloadService.CHANNEL)
            .setSmallIcon(R.drawable.ic_download)
            .setContentTitle(title)
            .setContentText(getString(R.string.downloading))
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setProgress(100, progress, false)
            .addAction(
                android.app.Notification.Action.Builder(null, getString(R.string.cancel), cancel)
                    .build(),
            )
            .build()
    }

    override fun onDestroy() {
        active?.let { run ->
            run.cancel { state!!.installs.cancelAutomatic() }
            reset(state!!.downloadRepo, "canceled")
        }
        worker.shutdownNow()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    companion object {
        private const val CHANNEL: String = "downloads"
        private const val NOTICE: Int = 4
    }
}
