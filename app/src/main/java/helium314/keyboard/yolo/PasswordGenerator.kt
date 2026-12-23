// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import java.security.SecureRandom

object PasswordGenerator {
    // without characters that look alike (l, I, 1, O, 0)
    private const val LOWER = "abcdefghijkmnopqrstuvwxyz"
    private const val UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val DIGITS = "23456789"
    private const val SYMBOLS = "!@#$%&*-_=+?"

    fun generate(length: Int, symbols: Boolean, random: SecureRandom = SecureRandom()): String {
        val groups = listOfNotNull(LOWER, UPPER, DIGITS, if (symbols) SYMBOLS else null)
        val all = groups.joinToString("")
        require(length >= groups.size)
        // rejection keeps every accepted password equally likely
        while (true) {
            val password = String(CharArray(length) { all[random.nextInt(all.length)] })
            if (groups.all { group -> password.any { it in group } }) return password
        }
    }
}
