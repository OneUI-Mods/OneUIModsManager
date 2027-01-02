package dev.ryuya.oneuimods

import java.util.Locale
import org.json.JSONObject

/** 一覧と詳細で、アプリの表示言語に合う説明を同じ順序で選ぶ。 */
internal class LocalizedText(locale: Locale) {
    private val tags = buildSet {
        val language = if (locale.language == "in") "id" else locale.language
        add(locale.toLanguageTag())
        if (language == "zh") {
            // 文字体系が指定されていれば、地域よりも優先する。
            val traditional = when (locale.script) {
                "Hant" -> true
                "Hans" -> false
                else -> locale.country in setOf("TW", "HK", "MO")
            }
            add(if (traditional) "zh-TW" else "zh-CN")
            add(if (traditional) "zh-Hant" else "zh-Hans")
        } else if (locale.country.isNotEmpty()) {
            add("$language-${locale.country}")
            if (language == "id") add("in-${locale.country}")
        }
        add(language)
        if (language == "id") add("in")
    }

    private fun Map<String, String>.match(): String? =
        tags.firstNotNullOfOrNull { get(it)?.takeIf(String::isNotBlank) }

    private fun Map<String, String>.fallback(): String? =
        get("en")?.takeIf(String::isNotBlank) ?: get("ja")?.takeIf(String::isNotBlank)

    fun description(app: AppEntry, release: Release?): String {
        val summaries = release?.summaries.orEmpty()
        val description = app.description.orEmpty().trim()
        return summaries.match()
            ?: release?.summary?.takeIf(String::isNotBlank)
            ?: app.descriptions.match()
            ?: description.takeIf { it.isNotEmpty() && it != app.title }
            ?: summaries.fallback()
            ?: app.descriptions.fallback()
            ?: description
    }

    companion object {
        /** 数値や JSON の null を文字列に変換せず、文字数は生成ツールと同じくコードポイントで数える。 */
        fun summary(value: Any?): String? {
            if (value !is String || value.codePointCount(0, value.length) > 400) return null
            return value.trim().takeIf(String::isNotEmpty)
        }

        fun translations(value: JSONObject?): Map<String, String> {
            if (value == null) return emptyMap()
            return buildMap {
                for (tag in value.keys()) {
                    if (tag.isBlank()) continue
                    put(tag, summary(value.opt(tag)) ?: continue)
                }
            }
        }
    }
}
