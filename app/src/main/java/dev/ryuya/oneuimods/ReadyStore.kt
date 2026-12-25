package dev.ryuya.oneuimods

import android.content.Context
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import org.json.JSONObject

object ReadyStore {
    private val cache = mutableMapOf<String, Ready?>()

    private fun storageName(app: AppEntry): String =
        requireNotNull(if (app.migration != null) app.packageName else app.repo)

    private fun folder(context: Context) = File(context.filesDir, "updates")

    internal fun createPartial(context: Context): File = createPartial(folder(context))

    internal fun createPartial(directory: File): File {
        if (!directory.isDirectory && !directory.mkdirs() && !directory.isDirectory)
            throw IOException("Cannot create update folder")
        return File.createTempFile("download-", ".part.apk", directory)
    }

    internal data class Ready(
        val file: File,
        val code: Long,
        val version: String,
        val digest: String,
        val tag: String,
        val prerelease: Boolean,
        val assetId: Long,
        val url: String,
        val name: String,
        val size: Long,
    ) {
        fun matches(release: Release?, includePreview: Boolean): Boolean {
            val asset = release?.apk ?: return false
            if (prerelease && !includePreview || prerelease != release.preview || tag != release.tag ||
                assetId != asset.id || url != asset.url || name != asset.name || size != asset.size ||
                release.versionCode > 0 && release.versionCode != code
            ) return false
            val expected = asset.digest.orEmpty().removePrefix("sha256:")
            return !ReleasePolicy.sha256.matches(expected) || digest.equals(expected, ignoreCase = true)
        }

        fun encode(): String = JSONObject()
            .put("code", code).put("version", version).put("sha256", digest)
            .put("tag", tag).put("prerelease", prerelease).put("assetId", assetId)
            .put("url", url).put("name", name).put("size", size).toString()
    }

    /** 旧形式や不完全な保存情報からチャンネルを推測しない。 */
    internal fun restore(file: File, raw: String?): Ready? {
        if (raw == null) return null
        return try {
            if (!file.isFile) return null
            val data = JSONObject(raw)
            val ready = Ready(
                file, data.getLong("code"), (data.opt("version") as? String).orEmpty(),
                data.getString("sha256"), data.getString("tag"), data.getBoolean("prerelease"),
                data.getLong("assetId"), data.getString("url"), data.getString("name"), data.getLong("size"),
            )
            ready.takeIf { it.code > 0 && it.size == file.length() && ReleasePolicy.sha256.matches(it.digest) }
        } catch (_: Exception) {
            null
        }
    }

    @Synchronized
    internal fun invalidate() = cache.clear()

    @Synchronized
    internal fun read(context: Context, app: AppEntry): Ready? {
        val manager = ManagerState.get(context)!!
        val release = manager.release(app) ?: return null
        val key = storageName(app)
        if (key !in cache) {
            cache[key] = try {
                val raw = manager.preferences.getString("ready_$key", null)
                if (raw == null) null else restore(File(folder(context), "$key.apk"), raw)
            } catch (_: SecurityException) {
                null
            }
        }
        val ready = cache[key] ?: return null
        if ((InstalledApp.read(context, app)?.code ?: -1) >= ready.code) {
            clear(context, app, ready)
            return null
        }
        return ready.takeIf { it.matches(release, manager.previews()) }
    }

    /** 検証中に候補や保存ファイルが変わった場合はインストーラーへ渡さない。 */
    internal fun requireCurrent(context: Context, app: AppEntry, ready: Ready) {
        if (read(context, app) != ready) throw ApkVerifier.Rejected("version")
    }

    @Synchronized
    internal fun save(
        context: Context,
        app: AppEntry,
        partial: File,
        release: Release,
        verified: ApkVerifier.Verified,
    ) {
        val key = storageName(app)
        val target = File(folder(context), "$key.apk")
        val asset = requireNotNull(release.apk)
        val ready = Ready(
            target, verified.code, verified.version.orEmpty(), requireNotNull(verified.sha256),
            requireNotNull(release.tag), release.preview, asset.id, requireNotNull(asset.url),
            requireNotNull(asset.name), asset.size,
        )
        val manager = ManagerState.get(context)!!
        val encoded = ready.encode()
        if (!ready.matches(manager.release(app), manager.previews())) throw ApkVerifier.Rejected("version")
        Files.move(partial.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING)
        manager.preferences.edit().putString("ready_$key", encoded).apply()
        cache[key] = ready
    }

    /** 古い検証結果で後から保存された別の APK を消さない。 */
    @Synchronized
    internal fun clear(context: Context, app: AppEntry, expected: Ready) {
        val key = storageName(app)
        val prefs = ManagerState.get(context)!!.preferences
        if (key in cache) {
            if (cache[key] != expected) return
        } else if (prefs.getString("ready_$key", null) != expected.encode()) return
        prefs.edit().remove("ready_$key").apply()
        cache[key] = null
        try {
            expected.file.delete()
        } catch (_: SecurityException) {
            // 保存情報は削除済みなので、残ったファイルはインストール対象にならない。
        }
    }
}
