// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import android.content.SharedPreferences
import androidx.core.content.edit

/** Keys and defaults of everything that YoloBoard adds. */
object YoloPrefs {
    // look
    const val PALETTE = "yolo_palette"
    const val HUE = "yolo_hue"
    const val AMOLED = "yolo_amoled"
    const val MATERIAL = "yolo_material" // the look before neobrutalism
    const val CORNERS = "yolo_corners"
    const val PRESS_ANIMATION = "yolo_press_animation"

    // privacy
    const val INCOGNITO_APPS = "yolo_incognito_apps"
    const val HIDE_FROM_SCREENSHOTS = "yolo_hide_from_screenshots"
    const val SKIP_SENSITIVE_CLIPS = "yolo_skip_sensitive_clips"
    const val WIPE = "yolo_wipe"

    // tools
    const val CLEAN_LINKS = "yolo_clean_links"
    const val CALCULATOR = "yolo_calculator"
    const val PASSWORD_LENGTH = "yolo_password_length"
    const val PASSWORD_SYMBOLS = "yolo_password_symbols"
    const val SECRET_PHRASE = "yolo_secret_phrase"

    const val DEFAULT_HUE = 200
    const val DEFAULT_AMOLED = false
    const val DEFAULT_CORNERS = 55 // percent, 100 is a pill
    const val DEFAULT_PRESS_ANIMATION = true
    const val DEFAULT_SKIP_SENSITIVE_CLIPS = true
    const val DEFAULT_CLEAN_LINKS = true
    const val DEFAULT_CALCULATOR = true
    const val DEFAULT_PASSWORD_LENGTH = 20
    const val DEFAULT_PASSWORD_SYMBOLS = true

    enum class HideFromScreenshots { NEVER, PASSWORDS, ALWAYS }
    val DEFAULT_HIDE_FROM_SCREENSHOTS = HideFromScreenshots.PASSWORDS.name

    fun hideFromScreenshots(prefs: SharedPreferences): HideFromScreenshots {
        val name = prefs.getString(HIDE_FROM_SCREENSHOTS, DEFAULT_HIDE_FROM_SCREENSHOTS)
        return HideFromScreenshots.entries.firstOrNull { it.name == name } ?: HideFromScreenshots.PASSWORDS
    }

    fun incognitoApps(prefs: SharedPreferences): Set<String> = prefs.getStringSet(INCOGNITO_APPS, null).orEmpty()

    @JvmStatic
    fun isIncognitoApp(prefs: SharedPreferences, packageName: String?): Boolean =
        packageName != null && packageName in incognitoApps(prefs)

    fun setIncognitoApp(prefs: SharedPreferences, packageName: String, incognito: Boolean) {
        val apps = incognitoApps(prefs) // must not be modified, so create a new set
        prefs.edit { putStringSet(INCOGNITO_APPS, if (incognito) apps + packageName else apps - packageName) }
    }

    @JvmStatic
    fun cleanLinks(prefs: SharedPreferences) = prefs.getBoolean(CLEAN_LINKS, DEFAULT_CLEAN_LINKS)
}
