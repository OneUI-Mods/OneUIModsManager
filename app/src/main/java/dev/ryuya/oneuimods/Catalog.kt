package dev.ryuya.oneuimods

import android.content.Context
import java.io.File
import java.nio.charset.StandardCharsets
import java.util.ArrayList
import java.util.HashSet
import java.util.List
import kotlin.jvm.JvmStatic
import org.json.JSONException
import org.json.JSONObject

object Catalog {
    @JvmStatic
    @Throws(JSONException::class)
    fun read(raw: String?): MutableList<AppEntry?>? {
        val root = JSONObject(raw)
        if (root.getInt("schema") != 1) throw JSONException("Unknown catalog schema")
        val items = root.getJSONArray("apps")
        if (items.length() < 1 || items.length() > 100) throw JSONException("Invalid catalog size")
        val result = ArrayList<AppEntry?>()
        val repos = HashSet<String?>()
        val packages = HashSet<String?>()
        for (i in 0 until items.length()) {
            val app = AppEntry.parse(items.getJSONObject(i))
            if (!repos.add(app!!.repo) || !packages.add(app!!.packageName))
                throw JSONException("Duplicate catalog identity")
            result.add(app)
        }
        return List.copyOf<AppEntry?>(result)
    }

    private fun bundled(context: Context): MutableList<AppEntry?> =
        context.assets.open("catalog.json").use { input ->
            Catalog.read(String(input.readAllBytes(), StandardCharsets.UTF_8))!!
        }

    internal fun mergeBundled(
        latest: MutableList<AppEntry?>?,
        bundled: MutableList<AppEntry?>,
    ): MutableList<AppEntry?> {
        val byRepo = bundled.filterNotNull().associateBy { it.repo }
        val rules = byRepo.filterValues { it.migration != null }
        val entries = latest!!.filterNotNull()
        val cachedListPredatesMigration = entries.none { it.migration != null }
        val merged = entries.map { app ->
            val local = byRepo[app.repo]
            when {
                app.migration == null && local?.migration != null -> local
                // 更新直後に旧カタログのキャッシュが残っていても、同じアプリの翻訳を使う。
                app.descriptions.isEmpty() && local != null && local.packageName == app.packageName ->
                    app.copy(descriptions = local.descriptions)
                else -> app
            }
        } + if (cachedListPredatesMigration) rules.values.filter { rule -> entries.none { it.repo == rule.repo } }
            else emptyList()
        return List.copyOf<AppEntry?>(merged)
    }

    @JvmStatic
    @Throws(Exception::class)
    fun load(context: Context): MutableList<AppEntry?>? {
        val bundled = bundled(context)
        val cache = File(context.filesDir, "catalog.json")
        if (!cache.isFile()) return bundled
        return try {
            mergeBundled(read(Io.read(cache)), bundled)
        } catch (ignored: Exception) {
            bundled
        }
    }

    @JvmStatic
    @Throws(Exception::class)
    fun refresh(c: Context): MutableList<AppEntry?>? {
        val cache = File(c.filesDir, "catalog.json")
        val prefs = c.getSharedPreferences("manager", Context.MODE_PRIVATE)
        val response = Network.text(
            "https://raw.githubusercontent.com/OneUI-Mods/OneUIModsManager/main/catalog/apps.json",
            if (cache.isFile()) prefs.getString("catalog_etag", null) else null,
            512000,
        )!!
        val raw = if (response.unchanged) Io.read(cache) else response.text
        val result = mergeBundled(Catalog.read(raw), bundled(c))
        if (!response.unchanged) {
            Io.write(cache, raw!!)
            prefs.edit().putString("catalog_etag", response.etag).apply()
        }
        return result
    }
}
