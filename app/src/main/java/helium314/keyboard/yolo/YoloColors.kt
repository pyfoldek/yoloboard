// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.drawable.Drawable
import android.view.View
import android.widget.ImageView
import androidx.core.graphics.drawable.DrawableCompat
import helium314.keyboard.latin.common.ColorType
import helium314.keyboard.latin.common.ColorType.*
import helium314.keyboard.latin.common.Colors
import helium314.keyboard.latin.common.DefaultColors
import helium314.keyboard.latin.utils.prefs
import java.util.EnumMap

/** Keyboard colours from a [YoloScheme]. What is not a separate role is left to [DefaultColors]. */
class YoloColors(
    private val scheme: YoloScheme,
    override val themeStyle: String,
    override val hasKeyBorders: Boolean,
    keyboardBackground: Drawable?,
) : Colors {
    /** around the keys */
    val line get() = scheme.line

    private val base = DefaultColors(
        themeStyle, hasKeyBorders,
        accent = scheme.primary,
        background = scheme.keyboard,
        keyBackground = scheme.key,
        functionalKey = scheme.secondaryContainer,
        spaceBar = scheme.key,
        keyText = scheme.text,
        keyHintText = scheme.hint,
        keyboardBackground = keyboardBackground,
    )

    private val roles = EnumMap(mapOf(
        ACTION_KEY_BACKGROUND to scheme.action,
        ACTION_KEY_ICON to scheme.onAction,
        FUNCTIONAL_KEY_TEXT to scheme.onSecondaryContainer,
        KEY_PREVIEW_BACKGROUND to scheme.popup,
        POPUP_KEYS_BACKGROUND to scheme.popup,
        GESTURE_PREVIEW to scheme.popup,
        CLIPBOARD_SUGGESTION_BACKGROUND to scheme.secondaryContainer,
        CLIPBOARD_SUGGESTION_ICON to scheme.onSecondaryContainer,
        AUTOFILL_BACKGROUND_CHIP to scheme.secondaryContainer,
        TOOL_BAR_EXPAND_KEY_BACKGROUND to scheme.secondaryContainer,
        TOOL_BAR_EXPAND_KEY to scheme.onSecondaryContainer,
        SUGGESTION_AUTO_CORRECT to scheme.primary,
    )).apply {
        // unless the user wants it in the accent color
        if (base.get(SHIFT_KEY_ICON) == base.get(KEY_TEXT)) put(SHIFT_KEY_ICON, scheme.onSecondaryContainer)
    }
    private val filters = EnumMap<ColorType, PorterDuffColorFilter>(ColorType::class.java)
    private val popupKeys = ColorStateList(
        arrayOf(intArrayOf(android.R.attr.state_pressed), intArrayOf()),
        intArrayOf(scheme.primaryContainer, scheme.popup)
    )

    override fun haveColorsChanged(context: Context): Boolean =
        scheme != YoloPalette.currentScheme(context, context.prefs(), scheme.dark)

    override fun get(color: ColorType): Int = roles[color] ?: base.get(color)

    override fun setColor(drawable: Drawable, color: ColorType) {
        if (color !in roles) return base.setColor(drawable, color)
        if (color == POPUP_KEYS_BACKGROUND) {
            DrawableCompat.setTintMode(drawable, PorterDuff.Mode.MULTIPLY)
            DrawableCompat.setTintList(drawable, popupKeys)
        } else {
            drawable.colorFilter = filter(color)
        }
    }

    override fun setColor(view: ImageView, color: ColorType) {
        if (color in roles) view.colorFilter = filter(color)
        else base.setColor(view, color)
    }

    override fun setBackground(view: View, color: ColorType) {
        if (color !in roles) return base.setBackground(view, color)
        if (view.background == null) view.setBackgroundColor(Color.WHITE)
        view.background.colorFilter = filter(color)
    }

    private fun filter(color: ColorType) =
        filters.getOrPut(color) { PorterDuffColorFilter(get(color), PorterDuff.Mode.MULTIPLY) }
}
