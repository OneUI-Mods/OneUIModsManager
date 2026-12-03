package dev.ryuya.oneuimods

import android.content.Context

/** The one-time package rename in Simeji Clean 0.2.0. */
internal object SimejiMigration {
    const val PREVIOUS_PACKAGE = "net.ryuya_dev.simejiclean"
    private const val PACKAGE = "dev.ryuya.simejiclean"
    private const val FIRST_NEW_VERSION = "0.2.0"

    fun currentCatalogPackage(repo: String, packageName: String): String =
        if (repo == "simeji-clean" && packageName == PREVIOUS_PACKAGE) PACKAGE else packageName

    fun appliesTo(app: AppEntry): Boolean =
        app.repo == "simeji-clean" && app.packageName == PACKAGE

    fun previous(context: Context, app: AppEntry): InstalledApp? =
        if (appliesTo(app)) InstalledApp.read(context, PREVIOUS_PACKAGE) else null

    fun isNewRelease(release: Release?): Boolean {
        val version = release?.versionName ?: return false
        return VersionOrder.compare(version, FIRST_NEW_VERSION)?.orElse(-1)?.let { it >= 0 } == true
    }
}
