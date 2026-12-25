package dev.ryuya.oneuimods

import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import java.io.File
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import java.util.function.Consumer
import java.util.function.Function
import kotlin.concurrent.Volatile
import javax.net.ssl.SSLException
import kotlin.jvm.JvmField
import kotlin.jvm.JvmStatic
import kotlin.jvm.Synchronized

/* アプリ全体の状態を保持し、画面の切り離し後に Activity を参照しない。 */
class ManagerState private constructor(c: Context) {
    @JvmField val context: Context
    @JvmField val preferences: SharedPreferences
    @JvmField val main: Handler = Handler(Looper.getMainLooper())
    internal val operations = BackgroundExecutors.serial("OneUiOperations")
    private val checks = BackgroundExecutors.serial("OneUiUpdateChecks")
    private var cacheScheduled = false
    private val feeds = ConcurrentHashMap<String, ReleaseMetadata.Feed>()
    internal val selection = InstallerPreference.Selection()
    internal val installs = InstallSession()
    @JvmField val errors: MutableMap<String?, String?> = ConcurrentHashMap<String?, String?>()
    private val listeners = mutableMapOf<Runnable, Runnable>()
    private val uiUpdate =
        CoalescedUpdate({ main.post(it) }) {
            for (listener in listeners.keys.toList()) listener.run()
        }
    @JvmField @Volatile var apps: MutableList<AppEntry?>? = java.util.List.of<AppEntry?>()
    @JvmField @Volatile var checking: Boolean = false
    @JvmField @Volatile var completed: Int = 0
    @JvmField @Volatile var downloadRepo: String = ""
    @JvmField @Volatile var downloadPercent: Int = 0
    @JvmField @Volatile var downloading: Boolean = false
    internal data class DownloadError(val repo: String, val reason: String)
    @Volatile internal var downloadError: DownloadError? = null
    @Volatile private var credentialGeneration = 0L
    @JvmField @Volatile var retryAt: Long = 0
    private val credentials: GitHubCredentialStore
    @Volatile private var credentialUnreadable = false

    init {
        context = c.getApplicationContext()
        preferences = context.getSharedPreferences("manager", 0)
        credentials = GitHubCredentialStore(context)
        retryAt = preferences.getLong(GITHUB_RETRY_AT, 0)
        try {
            apps = Catalog.load(context)
        } catch (e: Exception) {
            throw IllegalStateException("Bundled catalog is invalid", e)
        }
    }

    /** 初回表示後に一度だけ読み込み、同じワーカーの通信結果を古いキャッシュで上書きしない。 */
    @Synchronized
    fun loadCaches() {
        if (cacheScheduled) return
        cacheScheduled = true
        checks.execute {
            for (app in apps.orEmpty().filterNotNull()) loadCached(app)
            notifyChanged()
        }
    }

    fun add(listener: Runnable, progress: Runnable) {
        listeners[listener] = progress
    }

    fun remove(listener: Runnable) {
        listeners.remove(listener)
    }

    /** メインスレッドで進捗表示だけを更新し、一覧集計や APK の読み取りを省く。 */
    fun showProgress(percent: Int) {
        if (downloadPercent == percent) return
        downloadPercent = percent
        for (progress in listeners.values.toList()) progress.run()
    }

    fun notifyChanged() {
        uiUpdate.request()
    }

    fun previews(): Boolean {
        return preferences.getBoolean("previews", true)
    }

    fun release(app: AppEntry): Release? = feeds[app.repo]?.candidates?.select(previews())

    fun find(repo: String?): AppEntry? {
        for (app in apps!!) if (app!!.repo.equals(repo)) return app
        return null
    }

    fun update(app: AppEntry): Boolean {
        val installed = InstalledApp.read(context, app)
        val available = release(app) ?: return false
        if (installed != null) return ReleasePolicy.update(installed.code, installed.name, available)
        return PackageMigration.previous(context, app) != null
    }

    fun gitHubTokenStatus(): Int = when {
        credentialUnreadable -> R.string.github_token_unavailable
        preferences.getBoolean(GITHUB_REJECTED, false) -> R.string.github_token_rejected
        credentials.configured() -> R.string.github_token_saved
        else -> R.string.github_token_anonymous
    }

    fun hasGitHubToken(): Boolean = credentials.configured()

    fun saveGitHubToken(token: String?, onComplete: (Boolean) -> Unit) {
        if (token != null && !GitHubCredentialStore.valid(token)) {
            onComplete(false)
            return
        }
        operations.execute {
            val saved = runCatching {
                val previous = runCatching { credentials.read() }
                if (previous.isFailure || previous.getOrNull() != token) {
                    credentials.save(token)
                    synchronized(this) {
                        credentialGeneration++
                        credentialUnreadable = false
                        val edit = preferences.edit()
                            .remove(GITHUB_REJECTED)
                            .remove(LAST_ATTEMPT)
                            .remove("last_check")
                        for (key in preferences.all.keys) {
                            if (key.startsWith("etag_") || key.startsWith("checked_") || key.startsWith("attempted_"))
                                edit.remove(key)
                        }
                        edit.apply()
                    }
                }
            }.isSuccess
            main.post {
                onComplete(saved)
                if (saved) {
                    notifyChanged()
                    refresh(true)
                }
            }
        }
    }

    @Synchronized
    fun refresh(force: Boolean) {
        val now = System.currentTimeMillis()
        if (checking || retryAt > now ||
            (credentials.configured() && preferences.getBoolean(GITHUB_REJECTED, false)) ||
            GitHubRefreshPolicy.recent(now, preferences.getLong(LAST_ATTEMPT, 0), GitHubRefreshPolicy.MIN_INTERVAL) ||
            (!force && GitHubRefreshPolicy.recent(now, preferences.getLong("last_check", 0), GitHubRefreshPolicy.AUTO_INTERVAL))
        ) return
        loadCaches()
        val generation = credentialGeneration
        checking = true
        completed = 0
        retryAt = 0
        preferences.edit().putLong(LAST_ATTEMPT, now).apply()
        notifyChanged()
        checks.execute {
            try {
                val token = runCatching { credentials.read() }.getOrElse {
                    if (generation == credentialGeneration) credentialUnreadable = true
                    return@execute
                }
                if (generation != credentialGeneration) return@execute
                credentialUnreadable = false
                if (preferences.getLong(GITHUB_RETRY_AT, 0) > System.currentTimeMillis() ||
                    (token != null && preferences.getBoolean(GITHUB_REJECTED, false))) return@execute
                val catalogLoaded = try {
                    val next = Catalog.refresh(context)
                    for (entry in next.orEmpty().filterNotNull()) {
                        val old = find(entry.repo)
                        if (old?.migration != entry.migration || old?.packageName != entry.packageName)
                            feeds.remove(entry.repo)
                    }
                    apps = next
                    true
                } catch (ignored: Exception) {
                    false
                }
                val all = apps.orEmpty().filterNotNull()
                val selected = all.filter { app ->
                    GitHubRefreshPolicy.shouldCheck(
                        now, preferences.getLong("checked_" + app.repo, 0),
                        preferences.getLong("attempted_" + app.repo, 0),
                        feeds.containsKey(app.repo), force,
                    )
                }.sortedBy { preferences.getLong("checked_" + it.repo, 0) }
                completed = all.size - selected.size
                val summary = ParallelChecks.run<AppEntry?>(
                    ArrayList<AppEntry?>(selected),
                    GitHubRefreshPolicy.concurrency(token != null),
                    Function { app: AppEntry? -> checkRelease(app!!, token, generation) },
                    Consumer { result: ParallelChecks.Result? ->
                        completed++
                        if (generation == credentialGeneration && result!!.retryAt > retryAt) {
                            retryAt = result.retryAt
                            preferences.edit().putLong(GITHUB_RETRY_AT, retryAt).apply()
                        }
                        notifyChanged()
                    },
                )
                if (catalogLoaded && summary!!.successful && all.all {
                        GitHubRefreshPolicy.recent(System.currentTimeMillis(),
                            preferences.getLong("checked_" + it.repo, 0), GitHubRefreshPolicy.AUTO_INTERVAL)
                    }) {
                    synchronized(this) {
                        if (generation == credentialGeneration)
                            preferences.edit().putLong("last_check", System.currentTimeMillis()).apply()
                    }
                }
            } catch (interrupted: InterruptedException) {
                Thread.currentThread().interrupt()
            } finally {
                synchronized(this) {
                    checking = false
                    if (generation != credentialGeneration) refresh(true)
                }
                notifyChanged()
            }
        }
    }

    private fun checkRelease(app: AppEntry, token: String?, generation: Long): ParallelChecks.Result {
        synchronized(this) {
            if (generation != credentialGeneration) return ParallelChecks.Result(false, 0, stop = true)
            preferences.edit().putLong("attempted_" + app.repo, System.currentTimeMillis()).apply()
        }
        var knownRetryAt = 0L
        try {
            val cache = File(context.filesDir, "release-" + app.repo + ".json")
            val key = "etag_" + app.repo
            val pageSize = if (app.migration != null) 30 else 20
            val response = Network.text(
                "https://api.github.com/repos/OneUI-Mods/" + app.repo + "/releases?per_page=$pageSize",
                if (cache.isFile()) preferences.getString(key, null) else null,
                4 * 1024 * 1024,
                token,
            )!!
            knownRetryAt = response.retryAt
            val repo = requireNotNull(app.repo)
            val existing = if (response.unchanged) feeds[repo] else null
            val feed = if (existing != null) {
                ReleaseMetadata.load(context, app, emptyList(), online = true, unchanged = existing)
            } else {
                val raw = if (response.unchanged) Io.read(cache) else response.text
                val parsed = ReleaseMetadata.load(context, app, GitHubReleases.parse(app, raw)!!, true)
                if (!response.unchanged) Io.write(cache, raw!!)
                parsed
            }
            synchronized(this) {
                if (generation != credentialGeneration) return ParallelChecks.Result(false, 0, stop = true)
                feeds[repo] = feed
                errors.remove(repo)
                preferences.edit().putString(key, response.etag)
                    .putLong("checked_$repo", System.currentTimeMillis()).apply()
            }
            return ParallelChecks.Result(true, knownRetryAt)
        } catch (error: Exception) {
            val rejected = token != null && error is Network.Failure && error.status == 401
            synchronized(this) {
                if (generation != credentialGeneration) return ParallelChecks.Result(false, 0, stop = true)
                errors[app.repo] = if (error is Network.Failure) "HTTP " + error.status else "offline"
                if (rejected) preferences.edit().putBoolean(GITHUB_REJECTED, true).apply()
            }
            val retry = maxOf(knownRetryAt, (error as? Network.Failure)?.retryAt ?: 0)
            val disconnected = error is UnknownHostException || error is ConnectException ||
                error is SocketTimeoutException || error is SSLException
            return ParallelChecks.Result(false, retry, stop = rejected || retry > 0 || disconnected)
        }
    }

    private fun loadCached(app: AppEntry) {
        try {
            val repo = requireNotNull(app.repo)
            val raw = Io.readIfPresent(File(context.filesDir, "release-$repo.json")) ?: return
            feeds[repo] = ReleaseMetadata.load(context, app, GitHubReleases.parse(app, raw)!!, false)
        } catch (ignored: Exception) {}
    }

    companion object {
        private const val GITHUB_RETRY_AT = "github_retry_at"
        private const val GITHUB_REJECTED = "github_rejected"
        private const val LAST_ATTEMPT = "last_check_attempt"
        private var instance: ManagerState? = null

        @JvmStatic
        @Synchronized
        fun get(c: Context): ManagerState? {
            if (ManagerState.instance == null) ManagerState.instance = ManagerState(c)
            return ManagerState.instance
        }
    }
}
