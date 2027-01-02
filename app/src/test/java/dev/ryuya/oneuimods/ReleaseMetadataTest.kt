package dev.ryuya.oneuimods

import java.util.Locale
import java.util.Set
import org.json.JSONArray
import org.json.JSONObject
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

    private fun metadata() = JSONObject()
        .put("schema", 1)
        .put("packageName", app.packageName)
        .put("versionCode", 3)
        .put("versionName", "1.0.0")
        .put("apk", release.apk!!.name)
        .put("sha256", sha)

    private fun parse(value: JSONObject) = ReleaseMetadata.parse(app, release, value.toString())

    private fun localized(tag: String) = LocalizedText(Locale.forLanguageTag(tag))

    @Test
    fun schemaOneAcceptsMetadataWithAndWithoutDescriptions() {
        val legacy = parse(metadata())
        assertNull(legacy.summary)
        assertTrue(legacy.summaries.isEmpty())
        assertEquals(3L, legacy.versionCode)
        assertEquals("1.0.0", legacy.versionName)
        assertEquals(release.apk, legacy.apk)

        val translations = JSONObject().put("ja", " 日本語の説明 ").put("en", "English")
        val current = parse(metadata().put("summary", " Default ").put("summaries", translations))
        assertEquals("Default", current.summary)
        assertEquals(mapOf("ja" to "日本語の説明", "en" to "English"), current.summaries)
        assertEquals(legacy, current.copy(summary = null, summaries = emptyMap()))
    }

    @Test
    fun ignoresOnlyInvalidOptionalTextAndPreservesCoreChecks() {
        val tooLong = "文".repeat(401)
        for (invalid in listOf(JSONObject.NULL, 7, true, " ", "", tooLong, JSONObject(), JSONArray())) {
            val parsed = parse(metadata().put("summary", invalid).put("summaries", invalid))
            assertNull(parsed.summary)
            assertTrue(parsed.summaries.isEmpty())
            assertEquals(3L, parsed.versionCode)
        }
        val limit = "📱".repeat(400)
        val translations = JSONObject()
            .put("ja", limit).put("en", 123).put("es", JSONObject.NULL).put("ko", false)
            .put("zh-CN", tooLong).put("id", "  ").put("tr", JSONObject()).put("", "空のキー")
        val parsed = parse(metadata().put("summary", limit).put("summaries", translations))
        assertEquals(limit, parsed.summary)
        assertEquals(mapOf("ja" to limit), parsed.summaries)
        assertThrows(IllegalArgumentException::class.java) {
            parse(metadata().put("summary", "説明").put("schema", 2))
        }
        assertThrows(IllegalArgumentException::class.java) {
            parse(metadata().put("summaries", translations).put("sha256", "b".repeat(64)))
        }
    }

    @Test
    fun matchesRegionScriptLanguageAndIndonesianAliasesBeforeDefaults() {
        val translations = mapOf(
            "ja" to "日本語", "en" to "English", "zh" to "中文", "zh-CN" to "简体",
            "zh-TW" to "繁體", "zh-Hant-HK" to "香港", "pt" to "Português",
            "pt-BR" to "Brasil", "id" to "Indonesia",
        )
        val current = release.copy(summary = "Default", summaries = translations)
        val expected = mapOf(
            "ja" to "日本語", "ja-JP" to "日本語", "en" to "English", "en-US" to "English",
            "zh-CN" to "简体", "zh-TW" to "繁體", "zh-SG" to "简体",
            "zh-Hant-HK" to "香港", "zh-HK" to "繁體", "zh-Hant" to "繁體",
            "zh-Hans-TW" to "简体", "zh-Hant-CN" to "繁體", "zh" to "中文",
            "pt-BR" to "Brasil", "pt-PT" to "Português", "in" to "Indonesia",
            "id-ID" to "Indonesia",
        )
        val catalog = app.copy(description = "カタログ", descriptions = translations)
        for ((tag, text) in expected) {
            assertEquals(tag, text, localized(tag).description(app, current))
            assertEquals(tag, text, localized(tag).description(catalog, null))
        }
        val legacy = release.copy(summaries = mapOf("in" to "Indonesia"))
        assertEquals("Indonesia", localized("id").description(app, legacy))
        val regional = release.copy(summaries = mapOf("in-ID" to "Indonesia", "zh-Hant" to "繁體"))
        assertEquals("Indonesia", localized("id-ID").description(app, regional))
        assertEquals("繁體", localized("zh-TW").description(app, regional))
    }

    @Test
    fun prioritizesReleaseThenCatalogThenEnglishAndJapanese() {
        val catalog = app.copy(
            description = "カタログ",
            descriptions = mapOf("en" to "Catalog", "ja" to "日本語の説明"),
        )
        val current = release.copy(
            summary = "Default",
            summaries = mapOf("en" to "Release", "ja" to "リリース"),
        )
        val englishOnly = current.copy(summaries = current.summaries - "ja")
        val japanese = localized("ja")
        assertEquals("リリース", japanese.description(catalog, current))
        assertEquals("Default", japanese.description(catalog, englishOnly))
        assertEquals("日本語の説明", japanese.description(catalog, englishOnly.copy(summary = " ")))
        assertEquals("日本語の説明", japanese.description(catalog, parse(metadata())))
        assertEquals("日本語の説明", japanese.description(catalog, null))

        val other = localized("fr")
        val withoutDefault = current.copy(summary = null)
        val placeholder = catalog.copy(description = catalog.title)
        assertEquals("カタログ", other.description(catalog, withoutDefault))
        assertEquals("Release", other.description(placeholder, withoutDefault))
        assertEquals("リリース", other.description(placeholder, release.copy(summaries = current.summaries - "en")))
        assertEquals("Catalog", other.description(placeholder, null))
        assertEquals("日本語の説明", other.description(placeholder.copy(descriptions = catalog.descriptions - "en"), null))
        assertEquals("", other.description(app, null))
    }

    @Test
    fun readsOnlyValidCatalogTranslationsAndSupportsOlderCaches() {
        val value = JSONObject()
            .put("repo", app.repo).put("packageName", app.packageName).put("title", app.title)
            .put("description", "旧説明").put("certificates", JSONArray().put("b".repeat(64)))
        val legacy = AppEntry.parse(value)!!
        assertTrue(legacy.descriptions.isEmpty())
        assertTrue(AppEntry.parse(value.put("descriptions", false))!!.descriptions.isEmpty())
        val descriptions = JSONObject().put("en", "Catalog").put("ja", 42).put("pt", "x".repeat(401))
        val bundled = AppEntry.parse(value.put("descriptions", descriptions))!!
        assertEquals(mapOf("en" to "Catalog"), bundled.descriptions)
        val cached = Catalog.mergeBundled(mutableListOf(legacy), mutableListOf(bundled)).single()!!
        assertEquals(legacy.copy(descriptions = bundled.descriptions), cached)
        assertEquals("Catalog", localized("en").description(cached, null))
        val other = legacy.copy(packageName = "dev.other.app")
        assertEquals(other, Catalog.mergeBundled(mutableListOf(other), mutableListOf(bundled)).single())
    }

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
