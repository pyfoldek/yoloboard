// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

/** Converts text typed with the wrong layout: "ghbdtn" -> "привет" and back. */
object LayoutFixer {
    private const val EN = "`qwertyuiop[]asdfghjkl;'zxcvbnm,.~QWERTYUIOP{}ASDFGHJKL:\"ZXCVBNM<>"
    private const val RU = "ёйцукенгшщзхъфывапролджэячсмитьбюЁЙЦУКЕНГШЩЗХЪФЫВАПРОЛДЖЭЯЧСМИТЬБЮ"
    private const val UK = "'йцукенгшщзхїфівапролджєячсмитьбю₴ЙЦУКЕНГШЩЗХЇФІВАПРОЛДЖЄЯЧСМИТЬБЮ"

    // "б" and "ю" are on the keys "," and ".": at the end of a word punctuation is much more likely
    private const val TRAILING_PUNCTUATION = ",.!?"

    fun isCyrillic(text: CharSequence): Boolean =
        text.count { it in '\u0400'..'\u04ff' } > text.count { it in 'a'..'z' || it in 'A'..'Z' }

    fun convert(text: String, ukrainian: Boolean = false): String {
        val cyrillic = if (ukrainian) UK else RU
        if (isCyrillic(text)) {
            val map = cyrillic.zip(EN).toMap()
            return text.map { map[it] ?: it }.joinToString("")
        }
        val map = EN.zip(cyrillic).toMap()
        // convert word by word, so that sentence punctuation stays punctuation
        return Regex("\\S+").replace(text) { match ->
            val word = match.value
            val stem = word.trimEnd { it in TRAILING_PUNCTUATION }
            if (stem.isEmpty()) word
            else stem.map { map[it] ?: it }.joinToString("") + word.substring(stem.length)
        }
    }

    /** last word of [text] including trailing spaces, i.e. the part to replace after a typing mistake */
    fun lastWord(text: String): String {
        val end = text.trimEnd().length
        if (end == 0) return ""
        val start = text.substring(0, end).indexOfLast { it.isWhitespace() } + 1
        return text.substring(start)
    }
}
