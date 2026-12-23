// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/** Evaluates an expression that was just typed and ends with "=", e.g. "12*3=" -> "36". */
object Calculator {
    private const val OPERATORS = "+-−–*×·/÷:"
    private val expression = Regex("[0-9(][0-9.,\\s()%+\\-−–*×·/÷:]*=\\s?$")
    private val limit = BigDecimal.TEN.pow(15)

    fun resultFor(textBeforeCursor: CharSequence): String? {
        val line = textBeforeCursor.takeLast(80).toString().substringAfterLast('\n')
        val match = expression.find(line) ?: return null
        // "abc12+3=" is something else
        if (match.range.first > 0 && line[match.range.first - 1].let { it.isLetter() || it == '_' }) return null
        val source = match.value.trimEnd().dropLast(1).trim()
        if (source.none { it in OPERATORS || it == '%' }) return null
        val result = evaluate(source) ?: return null
        if (result.abs() >= limit) return null
        val plain = result.setScale(8, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        return if (',' in source && '.' !in source) plain.replace('.', ',') else plain
    }

    fun evaluate(source: String): BigDecimal? = try {
        val parser = Parser(source.filterNot { it.isWhitespace() }.replace(',', '.'))
        parser.sum().takeIf { parser.atEnd() }
    } catch (_: ArithmeticException) { // division by zero
        null
    } catch (_: NumberFormatException) {
        null
    }

    private class Parser(private val s: String) {
        private var i = 0
        fun atEnd() = i == s.length
        private fun peek() = s.getOrNull(i)

        fun sum(): BigDecimal {
            var value = product()
            while (true) {
                val sign = when (peek()) {
                    '+' -> BigDecimal.ONE
                    '-', '−', '–' -> BigDecimal.ONE.negate()
                    else -> return value
                }
                i++
                val before = i
                val right = product()
                // "200+10%" means 10% of 200
                val percentOnly = s[i - 1] == '%' && s.substring(before, i - 1).all { it.isDigit() || it == '.' }
                value += sign * if (percentOnly) value * right else right
            }
        }

        private fun product(): BigDecimal {
            var value = factor()
            while (true) {
                value = when (peek()) {
                    '*', '×', '·' -> { i++; value.multiply(factor(), MathContext.DECIMAL64) }
                    '/', '÷', ':' -> { i++; value.divide(factor(), MathContext.DECIMAL64) }
                    else -> return value
                }
            }
        }

        private fun factor(): BigDecimal {
            var value = when (peek()) {
                '-', '−', '–' -> { i++; factor().negate() }
                '(' -> {
                    i++
                    val inner = sum()
                    if (peek() != ')') throw NumberFormatException()
                    i++
                    inner
                }
                else -> {
                    val start = i
                    while (peek()?.let { it.isDigit() || it == '.' } == true) i++
                    BigDecimal(s.substring(start, i))
                }
            }
            while (peek() == '%') { i++; value = value.divide(BigDecimal(100), MathContext.DECIMAL64) }
            return value
        }
    }
}
