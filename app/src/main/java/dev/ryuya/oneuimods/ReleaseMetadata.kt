package dev.ryuya.oneuimods

import android.content.Context
import java.io.File
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.HexFormat
import kotlin.jvm.JvmStatic
import org.json.JSONObject

/* APK から取得した追加情報でリリースの比較精度を上げる。 */
object ReleaseMetadata {
    private val buildNumber = Regex("[1-9][0-9]{0,18}")

    @JvmStatic
    @JvmOverloads
    fun apply(
        app: AppEntry,
        release: Release,
        pkg: String?,
        apk: String?,
        code: Long,
        version: String,
        sha: String,
        summary: String? = release.summary,
        summaries: Map<String, String> = release.summaries,
    ): Release {
        val asset = requireNotNull(release.apk)
        require(
            app.packageName == pkg && asset.name == apk && code > 0 &&
                !TextCompatibility.isBlank(version) && version.length <= 200 &&
                ReleasePolicy.sha256.matches(sha)
        ) { "Metadata does not match the release APK" }
        val apiDigest = asset.digest.orEmpty()
        require(!apiDigest.startsWith("sha256:") || apiDigest.substring(7).equals(sha, ignoreCase = true)) {
            "APK digest mismatch"
        }
        return release.copy(
            apk = asset.copy(digest = "sha256:$sha"),
            versionCode = code,
            versionName = version,
            summary = summary,
            summaries = summaries,
        )
    }

    internal data class Feed(
        val candidates: ReleasePolicy.Candidates,
        val pending: Set<Release>,
        val releases: List<Release?>,
    )

    internal fun load(
        context: Context,
        app: AppEntry,
        releases: List<Release?>,
        online: Boolean,
        unchanged: Feed? = null,
    ): Feed = enrich(releases, app.migration, unchanged) { read(context, app, it, online) }

    /** 一覧が HTTP 304 の場合も、前回取得できなかった候補の追加情報だけを再試行する。 */
    internal fun enrich(
        releases: List<Release?>,
        migration: PackageMigration?,
        unchanged: Feed?,
        fetch: (Release) -> Release,
    ): Feed {
        if (unchanged != null && unchanged.pending.isEmpty()) return unchanged
        val base = unchanged?.releases ?: releases
        val selected = unchanged?.candidates ?: ReleasePolicy.candidates(base, migration)
        val targets = unchanged?.pending ?: setOfNotNull(selected.stable, selected.inclusive)
        val pending = mutableSetOf<Release>()
        var changed = false
        val result = base.map { release ->
            if (release == null || release.metadata == null || release !in targets) return@map release
            try {
                fetch(release).also { changed = true }
            } catch (_: Exception) {
                pending.add(release)
                release
            }
        }
        val candidates = if (changed) ReleasePolicy.candidates(result, migration) else selected
        return Feed(candidates, pending, if (pending.isEmpty()) emptyList() else result)
    }

    @JvmStatic
    @Throws(Exception::class)
    private fun read(context: Context, app: AppEntry, release: Release, online: Boolean): Release {
        val asset = requireNotNull(release.metadata)
        require(ReleasePolicy.downloadUrl(app.repo, asset.url) && asset.size in 1..16384) {
            "Invalid metadata asset"
        }
        val key = hash((asset.url + "\n" + asset.digest).toByteArray(StandardCharsets.UTF_8))
        val cache = File(context.filesDir, "metadata-$key.json")
        if (cache.isFile && (!online || asset.digest.orEmpty().startsWith("sha256:"))) {
            try {
                return ReleaseMetadata.parse(app, release, Io.read(cache)!!)
            } catch (invalidCache: Exception) {
                if (!online) throw invalidCache
            }
        }
        check(online) { "No cached release metadata" }
        val raw = requireNotNull(Network.text(asset.url, null, 16384)?.text)
        val parsed = parse(app, release, raw)
        Io.write(cache, raw)
        return parsed
    }

    @JvmStatic
    @Throws(Exception::class)
    internal fun parse(app: AppEntry, release: Release, raw: String): Release {
        val bytes = raw.toByteArray(StandardCharsets.UTF_8)
        require(bytes.size <= 16384) { "Metadata too large" }
        val digest = release.metadata?.digest.orEmpty()
        require(
            !(digest.startsWith("sha256:") &&
                !ReleaseMetadata.hash(bytes).equals(digest.substring(7), ignoreCase = true))
        ) {
            "Metadata digest mismatch"
        }
        val value = JSONObject(raw)
        require(value.getInt("schema") == 1) { "Unknown metadata schema" }
        val code = value.get("versionCode").toString()
        require(code.matches(buildNumber)) { "Invalid APK build number" }
        return ReleaseMetadata.apply(
            app,
            release,
            value.getString("packageName"),
            value.getString("apk"),
            code.toLong(),
            value.getString("versionName"),
            value.getString("sha256"),
            LocalizedText.summary(value.opt("summary")),
            LocalizedText.translations(value.optJSONObject("summaries")),
        )
    }

    @JvmStatic
    @Throws(Exception::class)
    private fun hash(data: ByteArray): String {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data))
    }
}
