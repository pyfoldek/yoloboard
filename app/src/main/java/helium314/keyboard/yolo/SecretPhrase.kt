// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.core.content.edit
import helium314.keyboard.latin.utils.Log
import java.security.KeyStore
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/** Stores the phrase for [SecretText], encrypted with a key that can't leave the Android keystore. */
object SecretPhrase {
    private const val KEYSTORE = "AndroidKeyStore"
    private const val ALIAS = "yolo_secret_phrase"
    private const val IV = 12

    fun isSet(prefs: SharedPreferences) = !prefs.getString(YoloPrefs.SECRET_PHRASE, null).isNullOrEmpty()

    /** an empty [phrase] removes the stored one; returns whether it worked */
    fun set(prefs: SharedPreferences, phrase: String): Boolean {
        SecretText.clear()
        if (phrase.isEmpty()) {
            prefs.edit { remove(YoloPrefs.SECRET_PHRASE) }
            return true
        }
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key() ?: createKey())
            val bytes = cipher.iv + cipher.doFinal(phrase.toByteArray())
            prefs.edit { putString(YoloPrefs.SECRET_PHRASE, Base64.getEncoder().encodeToString(bytes)) }
            true
        } catch (e: Exception) { // broken keystore implementations throw all kinds of things
            Log.e("SecretPhrase", "can't store the phrase", e)
            false
        }
    }

    /** null if there is no phrase, or it comes from a backup of a different device */
    fun get(prefs: SharedPreferences): String? {
        val stored = prefs.getString(YoloPrefs.SECRET_PHRASE, null)?.takeIf { it.isNotEmpty() } ?: return null
        return try {
            val bytes = Base64.getDecoder().decode(stored)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key() ?: return null, GCMParameterSpec(128, bytes, 0, IV))
            String(cipher.doFinal(bytes, IV, bytes.size - IV))
        } catch (e: Exception) {
            Log.e("SecretPhrase", "can't read the phrase", e)
            null
        }
    }

    private fun key() = KeyStore.getInstance(KEYSTORE).apply { load(null) }.getKey(ALIAS, null) as? SecretKey

    private fun createKey(): SecretKey {
        val spec = KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).apply { init(spec) }.generateKey()
    }
}
