package dev.ryuya.oneuimods

import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import java.io.File
import java.io.IOException

internal object ShutterMuteSetup {
    const val PACKAGE = "net.ryuya.dev.galaxyshutter.mute"
    private const val REPO = "galaxy-shutter-mute"
    private const val CERTIFICATE = "5fcf43c524c48708405bd61f78300a91a4e10ca0ceebfe130c650c7d679f2da5"
    private const val PERMISSION = "android.permission.WRITE_SECURE_SETTINGS"

    fun supports(app: AppEntry): Boolean = app.repo == REPO && app.packageName == PACKAGE

    private fun trustedInstall(context: Context): Boolean =
        context.packageManager.hasSigningCertificate(
            PACKAGE, java.util.HexFormat.of().parseHex(CERTIFICATE), PackageManager.CERT_INPUT_SHA256,
        )

    private fun permissionGranted(context: Context): Boolean =
        context.packageManager.checkPermission(PERMISSION, PACKAGE) == PackageManager.PERMISSION_GRANTED

    fun needsPermission(context: Context, app: AppEntry): Boolean =
        supports(app) && trustedInstall(context) && !permissionGranted(context)

    fun install(context: Context, app: AppEntry, ready: ReadyStore.Ready, mode: InstallerPreference.Mode) {
        require(supports(app))
        // ダウンロードで保存先が置き換わっても検証したファイルを使う。
        val apk = File.createTempFile("shutter-mute-", ".apk", context.cacheDir)
        try {
            ready.file.copyTo(apk, overwrite = true)
            ApkVerifier.verify(context, app.copy(certificates = mutableSetOf(CERTIFICATE)), apk, ready.digest, ready.code)
            ReadyStore.requireCurrent(context, app, ready)
            val user = currentUserId().toString()
            PrivilegedProcess.runCommand(
                context, mode,
                listOf("pm", "install", "--user", user, "--bypass-low-target-sdk-block", "-r", "-S", apk.length().toString()),
                timeoutSeconds = 60, apk = apk,
            )
            val installed = InstalledApp.fresh(context, app)
            if (installed == null || installed.code != ready.code || !trustedInstall(context)) {
                throw IOException("The installed package could not be verified.")
            }
        } finally {
            apk.delete()
        }
    }

    fun grantPermission(context: Context, app: AppEntry, mode: InstallerPreference.Mode) {
        require(supports(app))
        if (!trustedInstall(context)) throw ApkVerifier.Rejected("signature")
        if (permissionGranted(context)) return
        PrivilegedProcess.runCommand(
            context, mode, listOf("pm", "grant", "--user", currentUserId().toString(), PACKAGE, PERMISSION),
            timeoutSeconds = 20,
        )
        if (!permissionGranted(context)) throw IOException("Android did not grant the permission.")
    }

    // アプリの UID の上位桁からプロファイル ID を得る。
    private fun currentUserId(): Int = Process.myUid() / 100_000
}
