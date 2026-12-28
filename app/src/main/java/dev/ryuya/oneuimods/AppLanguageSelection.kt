package dev.ryuya.oneuimods

import java.util.Locale

internal object AppLanguageSelection {
    /** アプリの優先言語の先頭を照合する。空ならシステム言語、候補になければ未選択とする。 */
    fun selectedIndex(tags: List<String>, languageTags: String): Int {
        val first = languageTags.substringBefore(',').trim()
        if (first.isEmpty()) return tags.indexOf("")

        val locale = Locale.forLanguageTag(first)
        if (locale.language.isEmpty()) return -1

        // Android がインドネシア語の旧コードを返す場合も、選択肢の id にそろえる。
        val language = if (locale.language == "in") "id" else locale.language
        val regionalTag = "$language-${locale.country}"
        return tags.indexOfFirst { it == regionalTag || it == language }
    }
}
