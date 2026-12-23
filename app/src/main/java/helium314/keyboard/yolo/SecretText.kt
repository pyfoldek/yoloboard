// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 *  Encrypts a message with a shared phrase, so that it can be sent through any app.
 *  Format: "yolo1:" + base64url(salt[16] + iv[12] + AES-256-GCM ciphertext with tag).
 *  The key is PBKDF2-HMAC-SHA256(phrase, salt).
 */
object SecretText {
    const val PREFIX = "yolo1:"
    private const val SALT = 16
    private const val IV = 12
    private const val TAG = 16
    private const val ITERATIONS = 210_000
    private val token = Regex("yolo1:([A-Za-z0-9_-]{59,})")
    private val random = SecureRandom()

    // Deriving a key is slow on purpose, so keep the last ones. The own salt is reused until the process ends,
    // which is fine: the IV is new for every message.
    private val keys = object : LinkedHashMap<Pair<String, String>, SecretKeySpec>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Pair<String, String>, SecretKeySpec>) = size > 8
    }
    private var ownSalt = newBytes(SALT)

    fun find(text: CharSequence): String? = token.find(text)?.value

    fun encrypt(message: String, phrase: String): String {
        val iv = newBytes(IV)
        val salt = synchronized(keys) { ownSalt }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key(phrase, salt), GCMParameterSpec(TAG * 8, iv))
        cipher.updateAAD(PREFIX.toByteArray())
        val encrypted = cipher.doFinal(message.toByteArray())
        return PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(salt + iv + encrypted)
    }

    /** null if the phrase is wrong or the message was changed or cut off */
    fun decrypt(text: CharSequence, phrase: String): String? {
        val encoded = token.find(text)?.groupValues?.get(1) ?: return null
        return try {
            val bytes = Base64.getUrlDecoder().decode(encoded)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            val iv = bytes.copyOfRange(SALT, SALT + IV)
            cipher.init(Cipher.DECRYPT_MODE, key(phrase, bytes.copyOf(SALT)), GCMParameterSpec(TAG * 8, iv))
            cipher.updateAAD(PREFIX.toByteArray())
            String(cipher.doFinal(bytes, SALT + IV, bytes.size - SALT - IV))
        } catch (_: GeneralSecurityException) {
            null
        } catch (_: IllegalArgumentException) { // not base64
            null
        }
    }

    /** forget derived keys, to be used when the phrase changes */
    fun clear() = synchronized(keys) {
        keys.clear()
        ownSalt = newBytes(SALT)
    }

    private fun key(phrase: String, salt: ByteArray): SecretKeySpec {
        val id = phrase to Base64.getEncoder().encodeToString(salt)
        synchronized(keys) { keys[id] }?.let { return it }
        val spec = PBEKeySpec(phrase.toCharArray(), salt, ITERATIONS, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        return SecretKeySpec(bytes, "AES").also { synchronized(keys) { keys[id] = it } }
    }

    private fun newBytes(size: Int) = ByteArray(size).also { random.nextBytes(it) }
}
