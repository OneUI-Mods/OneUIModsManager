package dev.ryuya.oneuimods

import java.util.Set
import org.junit.Assert.*
import org.junit.Test

class ReleaseMetadataTest {
    private val sha: String? = "a".repeat(64)
    private val app: AppEntry =
        AppEntry(
            "Example",
            "dev.example.app",
            "Example",
            "",
            "device",
            Set.of<String?>("b".repeat(64)),
        )
    private val release: Release =
        Release(
            "v1.0.0-build.2",
            "1.0.0",
            "",
            "",
            "2026-10-25",
            false,
            Release.Asset("app-release.apk", "", "sha256:" + sha, 4096),
            null,
            null,
            0,
            "1.0.0-build.2",
        )

    @Test
    fun apkMetadataDetectsAnotherBuildWithoutCatalogVersionMapping() {
        val parsed =
            ReleaseMetadata.apply(
                app,
                release,
                app.packageName,
                release.apk!!.name,
                3,
                "1.0.0",
                sha!!,
            )
        assertTrue(ReleasePolicy.update(2, "1.0.0", parsed))
        assertFalse(ReleasePolicy.update(3, "1.0.0", parsed))
        assertEquals(3, parsed!!.versionCode)
    }

    @Test
    fun rejectsMetadataForAnotherPackageOrAsset() {
        assertThrows(
            IllegalArgumentException::class.java,
            {
                ReleaseMetadata.apply(
                    app,
                    release,
                    "dev.other.app",
                    release.apk!!.name,
                    3,
                    "1.0.0",
                    sha!!,
                )
            },
        )
        assertThrows(
            IllegalArgumentException::class.java,
            {
                ReleaseMetadata.apply(app, release, app.packageName, "other.apk", 3, "1.0.0", sha!!)
            },
        )
    }

    @Test
    fun rejectsInvalidBuildsAndHashes() {
        assertThrows(
            IllegalArgumentException::class.java,
            {
                ReleaseMetadata.apply(
                    app,
                    release,
                    app.packageName,
                    release.apk!!.name,
                    0,
                    "1.0.0",
                    sha!!,
                )
            },
        )
        assertThrows(
            IllegalArgumentException::class.java,
            {
                ReleaseMetadata.apply(
                    app,
                    release,
                    app.packageName,
                    release.apk!!.name,
                    3,
                    "",
                    sha!!,
                )
            },
        )
        assertThrows(
            IllegalArgumentException::class.java,
            {
                ReleaseMetadata.apply(
                    app,
                    release,
                    app.packageName,
                    release.apk!!.name,
                    3,
                    "1.0.0",
                    "b".repeat(64),
                )
            },
        )
    }

    @Test
    fun ordinaryNewReleasesWorkWithoutOptionalMetadata() {
        assertTrue(ReleasePolicy.update(1, "0.9.0", release))
        assertFalse(ReleasePolicy.update(3, "1.1.0", release))
    }

    @Test
    fun http304RetriesOnlyUnresolvedMetadataUntilItSucceeds() {
        val asset = Release.Asset("release-metadata.json", "", "", 200)
        val stable = release.copy(metadata = asset, tag = "v1", versionName = "1")
        val beta = stable.copy(tag = "v2", versionName = "2", preview = true)
        val first = ReleaseMetadata.enrich(listOf(stable, beta), null, null) {
            if (it.preview) throw java.io.IOException()
            it.copy(versionCode = 1)
        }
        assertEquals(setOf(beta), first.pending)
        assertEquals(1L, first.candidates.stable!!.versionCode)
        val retried = ReleaseMetadata.enrich(emptyList(), null, first) {
            assertSame(beta, it)
            it.copy(versionCode = 2)
        }
        assertTrue(retried.pending.isEmpty())
        assertEquals(2L, retried.candidates.inclusive!!.versionCode)
        assertEquals(1L, retried.candidates.stable!!.versionCode)
        assertSame(retried, ReleaseMetadata.enrich(emptyList(), null, retried) { error("unexpected request") })
    }
}
