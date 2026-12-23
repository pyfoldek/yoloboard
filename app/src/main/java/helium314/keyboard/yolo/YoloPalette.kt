// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import helium314.keyboard.latin.R
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 *  Colour roles of Material 3, built from one hue.
 *  A Material tone is the L of the Lab colour space, so the roles can be computed directly.
 */
class YoloScheme(private val hue: Double, private val chroma: Double, val dark: Boolean, amoled: Boolean) {
    private val black = dark && amoled

    private fun tone(tone: Int, chroma: Double): Int {
        if (tone == 0) return Color.BLACK // any chroma would result in a visible tint
        val angle = Math.toRadians(hue)
        return ColorUtils.LABToColor(tone.toDouble(), chroma * cos(angle), chroma * sin(angle))
    }
    private fun neutral(tone: Int) = tone(tone, minOf(5.0, chroma / 4))
    private fun secondary(tone: Int) = tone(tone, minOf(18.0, chroma / 2))

    val primary = if (dark) tone(80, minOf(38.0, chroma)) else tone(40, chroma)
    val onPrimary = if (dark) tone(20, chroma) else tone(100, 0.0)
    val primaryContainer = if (dark) tone(30, chroma) else tone(90, minOf(16.0, chroma))
    val onPrimaryContainer = if (dark) tone(90, minOf(16.0, chroma)) else tone(10, minOf(40.0, chroma))
    val secondaryContainer = if (dark) secondary(if (black) 20 else 30) else secondary(87)
    val onSecondaryContainer = if (dark) secondary(90) else secondary(10)

    val background = if (black) neutral(0) else if (dark) neutral(7) else neutral(94)
    val card = if (black) neutral(9) else if (dark) neutral(13) else neutral(99)
    val keyboard = if (black) neutral(0) else if (dark) neutral(11) else neutral(92)
    val key = if (black) neutral(13) else if (dark) neutral(22) else neutral(100)
    val popup = if (black) neutral(18) else if (dark) neutral(27) else neutral(97)
    val text = if (dark) neutral(92) else neutral(10)
    val hint = if (dark) neutral(72) else neutral(38)
    val outline = if (dark) neutral(55) else neutral(52)

    override fun equals(other: Any?) = other is YoloScheme
            && other.hue == hue && other.chroma == chroma && other.dark == dark && other.black == black
    override fun hashCode() = hue.hashCode() + 31 * chroma.hashCode()
}

enum class YoloPalette(@StringRes val title: Int, private val hue: Int, private val chroma: Int) {
    SYSTEM(R.string.yolo_palette_system, 0, 0),
    VIOLET(R.string.yolo_palette_violet, 305, 51),
    BLUE(R.string.yolo_palette_blue, 280, 50),
    TEAL(R.string.yolo_palette_teal, 200, 34),
    GREEN(R.string.yolo_palette_green, 140, 42),
    GOLD(R.string.yolo_palette_gold, 82, 48),
    ORANGE(R.string.yolo_palette_orange, 56, 58),
    RED(R.string.yolo_palette_red, 30, 56),
    PINK(R.string.yolo_palette_pink, 355, 50),
    MONO(R.string.yolo_palette_mono, 0, 0),
    CUSTOM(R.string.yolo_palette_custom, 0, 0);

    fun scheme(context: Context, prefs: SharedPreferences, dark: Boolean): YoloScheme {
        val amoled = prefs.getBoolean(YoloPrefs.AMOLED, YoloPrefs.DEFAULT_AMOLED)
        if (this == CUSTOM)
            return YoloScheme(prefs.getInt(YoloPrefs.HUE, YoloPrefs.DEFAULT_HUE).toDouble(), 46.0, dark, amoled)
        if (this == SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val lab = DoubleArray(3)
            ColorUtils.colorToLAB(ContextCompat.getColor(context, android.R.color.system_accent1_600), lab)
            val hue = (Math.toDegrees(atan2(lab[2], lab[1])) + 360) % 360
            return YoloScheme(hue, hypot(lab[1], lab[2]).coerceAtMost(60.0), dark, amoled)
        }
        return YoloScheme(hue.toDouble(), chroma.toDouble(), dark, amoled)
    }

    companion object {
        val available get() = entries.filter { it != SYSTEM || Build.VERSION.SDK_INT >= Build.VERSION_CODES.S }

        // violet is the colour of Yologram
        fun current(prefs: SharedPreferences): YoloPalette {
            val name = prefs.getString(YoloPrefs.PALETTE, VIOLET.name)
            return available.firstOrNull { it.name == name } ?: VIOLET
        }

        fun currentScheme(context: Context, prefs: SharedPreferences, dark: Boolean) =
            current(prefs).scheme(context, prefs, dark)
    }
}
