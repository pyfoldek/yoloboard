// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import kotlin.test.*

class YoloToolsTest {
    @Test fun layout() {
        assertEquals("привет", LayoutFixer.convert("ghbdtn"))
        assertEquals("ghbdtn", LayoutFixer.convert("привет"))
        assertEquals("hello", LayoutFixer.convert("руддщ"))
        assertEquals("Привет, как дела?", LayoutFixer.convert("Ghbdtn, rfr ltkf?"))
        assertEquals("объём", LayoutFixer.convert("j,]`v"))
        assertEquals("їжак", LayoutFixer.convert("]:fr".lowercase().replace(":", ";"), ukrainian = true))
        assertEquals("...", LayoutFixer.convert("..."))
        assertEquals("слово ", LayoutFixer.lastWord("одно слово "))
        assertEquals("слово", LayoutFixer.lastWord("слово"))
        assertEquals("", LayoutFixer.lastWord("  "))
    }

    @Test fun links() {
        assertEquals("https://a.ru/p?id=5#x", LinkCleaner.clean("https://a.ru/p?utm_source=tg&id=5&fbclid=abc#x"))
        assertEquals("https://a.ru/p", LinkCleaner.clean("https://a.ru/p?utm_source=tg"))
        assertEquals("смотри https://youtu.be/abc?t=10 вот", LinkCleaner.clean("смотри https://youtu.be/abc?si=xyz&t=10 вот"))
        assertEquals("https://x.com/u/status/1", LinkCleaner.clean("https://x.com/u/status/1?s=20&t=abc"))
        // "t" and "s" are only removed where they are known to be tracking
        assertEquals("https://netflix.com/?s=20&t=abc", LinkCleaner.clean("https://netflix.com/?s=20&t=abc"))
        assertEquals("https://a.ru/#/p?utm_source=1", LinkCleaner.clean("https://a.ru/#/p?utm_source=1"))
        assertEquals("текст", LinkCleaner.clean("те\u200bкс\ufeffт"))
        assertEquals("👨‍👩‍👧", LinkCleaner.clean("👨‍👩‍👧"))
    }

    @Test fun calculator() {
        assertEquals("36", Calculator.resultFor("12*3="))
        assertEquals("14", Calculator.resultFor("итого 2+3*4="))
        assertEquals("20", Calculator.resultFor("(2+3)*4 ="))
        assertEquals("0,3", Calculator.resultFor("0,1+0,2="))
        assertEquals("3.33333333", Calculator.resultFor("10/3="))
        assertEquals("220", Calculator.resultFor("200+10%="))
        assertEquals("180", Calculator.resultFor("200-10%="))
        assertEquals("20", Calculator.resultFor("200*10%="))
        assertEquals("-3", Calculator.resultFor("2-5="))
        listOf("5=", "=", "x12+3=", "1/0=", "2+=", "(2+3=", "1.2.3+1=", "12*3", "привет=", "2+2\n=").forEach {
            assertNull(Calculator.resultFor(it), it)
        }
    }

    @Test fun passwords() {
        repeat(200) {
            val password = PasswordGenerator.generate(12, true)
            assertEquals(12, password.length)
            assertTrue(password.any { it.isDigit() } && password.any { it.isUpperCase() } && password.any { it.isLowerCase() })
            assertTrue(password.any { !it.isLetterOrDigit() })
            assertTrue(PasswordGenerator.generate(12, false).all { it.isLetterOrDigit() })
        }
        assertNotEquals(PasswordGenerator.generate(20, true), PasswordGenerator.generate(20, true))
    }

    @Test fun secret() {
        val a = SecretText.encrypt("Встречаемся в 7 🙂", "фраза")
        val b = SecretText.encrypt("Встречаемся в 7 🙂", "фраза")
        assertNotEquals(a, b)
        assertEquals("Встречаемся в 7 🙂", SecretText.decrypt("Вася: $a", "фраза"))
        assertNull(SecretText.decrypt(a, "другая"))
        assertNull(SecretText.decrypt(a.dropLast(4), "фраза"))
        val i = a.length - 10
        assertNull(SecretText.decrypt(a.replaceRange(i, i + 1, if (a[i] == 'A') "B" else "A"), "фраза"))
        assertNull(SecretText.decrypt("обычный текст", "фраза"))
        assertEquals("x", SecretText.decrypt(SecretText.encrypt("x", "p"), "p"))
        SecretText.clear() // the other side derives the key from the salt in the message
        assertEquals("Встречаемся в 7 🙂", SecretText.decrypt(a, "фраза"))
    }
}
