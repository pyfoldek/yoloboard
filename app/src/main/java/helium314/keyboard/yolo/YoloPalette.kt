// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import android.graphics.Color
import helium314.keyboard.yolo.neo.Design
import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.annotation.StringRes
import androidx.core.content.ContextCompat
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.toArgb
import androidx.core.graphics.ColorUtils
import helium314.keyboard.latin.R
import helium314.keyboard.yolo.neo.lineOn
import helium314.keyboard.yolo.neo.scheme
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Colour roles of the settings and the keyboard, built from one hue: flat paints, ink and a line around everything. */
class YoloScheme(private val hue: Double, private val chroma: Double, val dark: Boolean, amoled: Boolean) {
    private val black = dark && amoled
    private val material = Design.material

    val colors: ColorScheme = run {
        val angle = Math.toRadians(hue)
        scheme(ComposeColor(ColorUtils.LABToColor(50.0, chroma * cos(angle), chroma * sin(angle))), dark, amoled)
    }

    val primary = colors.primary.toArgb()
    val onPrimary = colors.onPrimary.toArgb()
    val primaryContainer = colors.primaryContainer.toArgb()
    val secondaryContainer = colors.secondaryContainer.toArgb()
    val onSecondaryContainer = colors.onSecondaryContainer.toArgb()

    /** the enter key is black on a bright wall and bright on a black one */
    val action = (if (material) colors.primary else if (dark) colors.primaryContainer else colors.inverseSurface).toArgb()
    val onAction = (if (material) colors.onPrimary else if (dark) colors.onPrimaryContainer else colors.inverseOnSurface).toArgb()

    val keyboard = colors.background.toArgb()
    val key = (if (dark) colors.surfaceContainerHigh else colors.surfaceContainer).toArgb()
    val popup = (if (dark) colors.surfaceContainerHighest else colors.surfaceContainerLowest).toArgb()
    val text = colors.onSurface.toArgb()
    val hint = colors.onSurfaceVariant.toArgb()
    val line = if (material) Color.TRANSPARENT else lineOn(dark).toArgb()

    override fun equals(other: Any?) = other is YoloScheme
            && other.hue == hue && other.chroma == chroma && other.dark == dark && other.black == black && other.material == material
    override fun hashCode() = hue.hashCode() + 31 * chroma.hashCode() + material.hashCode()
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
        Design.load(prefs)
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
