package dev.ryuya.oneuimods

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.SystemClock
import java.io.File
import java.io.InterruptedIOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.LinkedHashSet
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.RejectedExecutionException
import java.util.concurrent.atomic.AtomicBoolean
import java.util.regex.Pattern

/* ユーザーが開始したダウンロードをフォアグラウンドで実行する。 */
class DownloadService : Service() {
    private val worker: ExecutorService? = Executors.newSingleThreadExecutor()
    private val canceled: AtomicBoolean = AtomicBoolean()
    private var state: ManagerState? = null

    // 以下の状態はメインスレッドでのみ読み書きする。
    private var running: Boolean = false
    private var destroyed: Boolean = false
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
            canceled.set(true)
            if (!running) stopSelf(latestStartId)
            return Service.START_NOT_STICKY
        }
        val currentState = state!!
        if (running) {
            val title = currentState.find(currentState.downloadRepo)?.title ?: getString(R.string.preparing)
            startForeground(
                DownloadService.NOTICE,
                notification(title, currentState.downloadPercent)!!,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
            )
            return Service.START_NOT_STICKY
        }
        running = true
        canceled.set(false)
        currentState.downloading = true
        currentState.downloadPercent = 0
        currentState.downloadError = ""
        startForeground(
            DownloadService.NOTICE,
            notification(getString(R.string.preparing), 0)!!,
            ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC,
        )
        val requested = intent.getStringArrayListExtra("repos")
        try {
            worker!!.execute {
                try {
                    if (requested == null) return@execute
                    for (repo in LinkedHashSet<String?>(requested)) {
                        if (canceled.get()) break
                        if (repo == null) continue
                        val app = currentState.find(repo) ?: continue
                        val release = currentState.release(app) ?: continue
                        if (ReadyStore.read(this, app) != null) continue
                        postDownloadUpdate {
                            it.downloadRepo = repo
                            it.downloadPercent = 0
                            it.notifyChanged()
                        }
                        try {
                            download(app, release)
                        } catch (rejected: ApkVerifier.Rejected) {
                            postDownloadUpdate { it.downloadError = rejected.reason }
                            break
                        } catch (failed: Exception) {
                            val error = if (canceled.get()) "canceled" else "network"
                            postDownloadUpdate { it.downloadError = error }
                            break
                        }
                    }
                } finally {
                    currentState.main.post { finishDownload(currentState) }
                }
            }
        } catch (_: RejectedExecutionException) {
            finishDownload(currentState)
        }
        return Service.START_NOT_STICKY
    }

    // 破棄されたサービスのワーカーから新しいダウンロードの表示を上書きしない。
    private fun postDownloadUpdate(update: (ManagerState) -> Unit) {
        val currentState = state!!
        currentState.main.post {
            if (!destroyed) update(currentState)
        }
    }

    private fun finishDownload(currentState: ManagerState) {
        if (destroyed) return
        running = false
        currentState.downloading = false
        currentState.downloadRepo = ""
        currentState.notifyChanged()
        stopForeground(Service.STOP_FOREGROUND_REMOVE)
        stopSelf(latestStartId)
    }

    @Throws(Exception::class)
    private fun download(app: AppEntry, release: Release) {
        var expected = release.apk!!.digest
        if (expected!!.startsWith("sha256:")) expected = expected!!.substring(7)
        if (!expected!!.matches("[a-fA-F0-9]{64}".toRegex())) {
            if (release.checksums == null) throw ApkVerifier.Rejected("missing_hash")
            val sums = Network.text(release.checksums.url, null, 128000)!!.text
            val line =
                Pattern.compile(
                    "(?m)^([a-fA-F0-9]{64})[ \t]+\\*?" +
                        Pattern.quote(release.apk!!.name) +
                        "[ \t]*$",
                )
            val match = line.matcher(sums)
            if (!match.find()) throw ApkVerifier.Rejected("missing_hash")
            expected = match.group(1)
        }
        if (!ReleasePolicy.downloadUrl(app.repo, release.apk!!.url))
            throw ApkVerifier.Rejected("origin")
        val expectedSize = release.apk!!.size
        if (expectedSize < 1024 || expectedSize > 256L * 1024 * 1024)
            throw ApkVerifier.Rejected("size")
        val partial = File(ReadyStore.folder(this), app.repo + ".part.apk")
        val connection = Network.open(release.apk!!.url, "application/octet-stream", null)
        try {
            connection!!.getInputStream().use { `in` ->
                Files.newOutputStream(partial.toPath()).use { out ->
                    val bytes = ByteArray(65536)
                    var total: Long = 0
                    var last: Long = 0
                    var count: Int
                    while ((`in`.read(bytes).also { count = it }) != -1) {
                        if (canceled.get()) throw InterruptedIOException("Canceled")
                        total += count.toLong()
                        if (total > expectedSize) throw ApkVerifier.Rejected("size")
                        out.write(bytes, 0, count)
                        val now = SystemClock.elapsedRealtime()
                        if (now - last > 250) {
                            last = now
                            val percent = (total * 100 / expectedSize).toInt()
                            postDownloadUpdate {
                                it.downloadPercent = percent
                                it.notifyChanged()
                                getSystemService<NotificationManager?>(NotificationManager::class.java)
                                    ?.notify(DownloadService.NOTICE, notification(app.title, percent))
                            }
                        }
                    }
                    if (total != expectedSize) throw ApkVerifier.Rejected("size")
                }
            }
            val verified = ApkVerifier.verify(this, app, partial, expected!!, release.versionCode)
            val target = ReadyStore.file(this, app)
            Files.move(
                partial.toPath(),
                target!!.toPath(),
                StandardCopyOption.REPLACE_EXISTING,
            )
            ReadyStore.save(this, app, verified!!)
            state!!.notifyChanged()
        } finally {
            connection!!.disconnect()
            partial.delete()
        }
    }

    private fun notification(title: String?, progress: Int): Notification? {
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
        destroyed = true
        canceled.set(true)
        if (running) {
            running = false
            state?.let {
                it.downloading = false
                it.downloadRepo = ""
                it.notifyChanged()
            }
        }
        worker!!.shutdown()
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
