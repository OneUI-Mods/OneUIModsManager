package dev.ryuya.oneuimods

/** 移行前の空白判定と分割の挙動を保つ。 */
internal object TextCompatibility {
    private val dot = Regex("\\.")
    private val lineBreak = Regex("\\R")

    private fun isWhitespace(char: Char): Boolean =
        char.isWhitespace() && char != '\u00a0' && char != '\u2007' && char != '\u202f'

    fun strip(value: String): String = value.trim { isWhitespace(it) }

    fun isBlank(value: CharSequence): Boolean = value.all { isWhitespace(it) }

    fun split(value: String, regex: String): Array<String> {
        // 空の入力でも不正な式を検出する。頻出する固定の区切りは再利用する。
        val separator = when (regex) {
            "\\." -> dot
            "\\R" -> lineBreak
            else -> Regex(regex)
        }
        if (value.isEmpty()) return arrayOf("")
        val parts = separator.split(value)
        val first = separator.find(value)
        val start = if (first != null && first.range.first == 0 && first.value.isEmpty()) 1 else 0
        var end = parts.size
        while (end > start && parts[end - 1].isEmpty()) end--
        return parts.subList(start, end).toTypedArray()
    }
}
