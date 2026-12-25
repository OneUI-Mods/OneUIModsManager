package dev.ryuya.oneuimods

import java.net.URI

object ReleasePolicy {
    internal val sha256 = Regex("[a-fA-F0-9]{64}")

    @JvmStatic
    fun downloadUrl(repo: String?, url: String?): Boolean {
        if (url == null) return false
        return try {
            val uri = URI.create(url)
            uri.scheme == "https" && uri.host == "github.com" &&
                uri.userInfo == null && uri.port == -1 &&
                uri.path.startsWith("/OneUI-Mods/$repo/releases/download/")
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    internal data class Candidates(val stable: Release?, val inclusive: Release?) {
        fun select(includePreview: Boolean) = if (includePreview) inclusive else stable
    }

    private fun newer(item: Release, best: Release?): Boolean {
        if (best == null) return true
        if (item.versionCode > 0 && best.versionCode > 0) return item.versionCode > best.versionCode
        return VersionOrder.compare(item.versionName, best.versionName)!!
            .orElse(item.published.orEmpty().compareTo(best.published.orEmpty())) > 0
    }

    internal fun candidates(releases: List<Release?>, migration: PackageMigration?): Candidates {
        var stable: Release? = null
        var inclusive: Release? = null
        for (item in releases) {
            if (item == null || migration?.includes(item) == false) continue
            val best = newer(item, inclusive)
            if (!item.preview && (if (stable === inclusive) best else newer(item, stable))) stable = item
            if (best) inclusive = item
        }
        return Candidates(stable, inclusive)
    }

    @JvmStatic
    fun choose(releases: MutableList<Release?>, includePreview: Boolean): Release? =
        candidates(releases, null).select(includePreview)

    @JvmStatic
    fun update(installedCode: Long, installedName: String?, release: Release?): Boolean {
        if (release == null) return false
        if (release.versionCode > 0) return release.versionCode > installedCode
        return VersionOrder.compare(release.versionName, installedName)!!.orElse(0) > 0
    }
}
