// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.yolo

import android.graphics.Color
import android.animation.ValueAnimator
import android.graphics.Canvas
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.drawable.Drawable
import android.os.SystemClock
import androidx.core.graphics.ColorUtils
import helium314.keyboard.keyboard.Key
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.keyboard.KeyboardView
import helium314.keyboard.latin.common.ColorType
import helium314.keyboard.latin.common.Colors
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.brightenOrDarken
import helium314.keyboard.latin.utils.prefs
import java.util.IdentityHashMap
import kotlin.math.min

/** Key shape with adjustable corners, which change while the key is pressed. */
class YoloKeyDrawable(private val normal: Int, private val pressed: Int, private val corners: Float,
                      private val line: Int, width: Float) : Drawable() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val outline = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = line
        strokeWidth = width
    }

    /** 0 is released, 1 is pressed; has to be set before every draw because the drawable is shared by all keys */
    var progress = 0f

    override fun draw(canvas: Canvas) {
        // keys without background (emojis) only have one when touched
        val alphaFactor = if (android.R.attr.state_empty in state) progress else 1f
        if (alphaFactor <= 0f) return
        // round keys get more angular and angular keys get rounder
        val pressedCorners = if (corners > 0.7f) 0.55f else min(1f, corners + 0.35f)
        val current = corners + (pressedCorners - corners) * progress
        val b = bounds
        val radius = min(b.width(), b.height()) / 2f * current
        paint.color = ColorUtils.blendARGB(normal, pressed, progress)
        if (alphaFactor < 1f) paint.alpha = (paint.alpha * alphaFactor).toInt()
        val half = outline.strokeWidth / 2
        outline.alpha = (Color.alpha(line) * alphaFactor).toInt()
        // the line lies inside the bounds, neighbouring keys must not touch
        val inner = (radius - half).coerceAtLeast(0f)
        canvas.drawRoundRect(b.left + half, b.top + half, b.right - half, b.bottom - half, inner, inner, paint)
        canvas.drawRoundRect(b.left + half, b.top + half, b.right - half, b.bottom - half, inner, inner, outline)
    }

    override fun isStateful() = true
    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(filter: ColorFilter?) { paint.colorFilter = filter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.TRANSLUCENT

    companion object {
        /** null if the current style has its own backgrounds */
        fun create(colors: Colors, color: ColorType): YoloKeyDrawable? {
            if (colors.themeStyle != KeyboardTheme.STYLE_ROUNDED || !colors.hasKeyBorders) return null
            when (color) {
                ColorType.KEY_BACKGROUND, ColorType.FUNCTIONAL_KEY_BACKGROUND,
                ColorType.SPACE_BAR_BACKGROUND, ColorType.ACTION_KEY_BACKGROUND -> { }
                else -> return null
            }
            val prefs = Settings.getCurrentContext().prefs()
            val normal = colors.get(color)
            return YoloKeyDrawable(
                normal,
                brightenOrDarken(brightenOrDarken(normal, true), true),
                prefs.getInt(YoloPrefs.CORNERS, YoloPrefs.DEFAULT_CORNERS) / 100f,
                (colors as? YoloColors)?.line ?: Color.TRANSPARENT,
                1.5f * Settings.getCurrentContext().resources.displayMetrics.density
            )
        }
    }
}

/**
 *  Press animation of the keys in a [KeyboardView].
 *  Only affects drawing: a key press is processed before the first frame of the animation.
 */
class YoloKeyPress(private val view: KeyboardView) {
    private class Press(var target: Float, var from: Float, var start: Long)

    private val enabled = ValueAnimator.areAnimatorsEnabled()
            && view.context.prefs().getBoolean(YoloPrefs.PRESS_ANIMATION, YoloPrefs.DEFAULT_PRESS_ANIMATION)
    private val presses = IdentityHashMap<Key, Press>(8)
    private val moving = ArrayList<Key>(8)
    private val nextFrame = Runnable {
        for (i in moving.indices) view.invalidateKey(moving[i])
        moving.clear()
    }

    /** the current state of [key], from 0 (released) to 1 (pressed) */
    fun progress(key: Key): Float {
        val target = if (key.isPressed) 1f else 0f
        if (!enabled) return target
        val now = SystemClock.uptimeMillis()
        val press = presses[key]
        if (press == null) {
            if (target == 0f) return 0f
            presses[key] = Press(target, 0f, now)
            moving.add(key)
            // the first frame already has to show a reaction
            return valueAt(0f, 1f, FRAME, PRESS)
        }
        if (press.target != target) {
            press.from = valueAt(press.from, press.target, now - press.start, duration(press.target))
            press.target = target
            press.start = now
        }
        val elapsed = now - press.start
        if (elapsed >= duration(target)) {
            if (target == 0f) presses.remove(key)
            return target
        }
        moving.add(key)
        return valueAt(press.from, target, elapsed, duration(target))
    }

    /** to be called after drawing */
    fun requestNextFrame() {
        if (moving.isEmpty()) return
        view.removeCallbacks(nextFrame)
        view.postOnAnimation(nextFrame)
    }

    fun reset() {
        view.removeCallbacks(nextFrame)
        presses.clear()
        moving.clear()
    }

    private fun duration(target: Float) = if (target == 1f) PRESS else RELEASE

    private fun valueAt(from: Float, to: Float, elapsed: Long, duration: Long): Float {
        val rest = 1f - (elapsed.toFloat() / duration).coerceIn(0f, 1f)
        return from + (to - from) * (1f - rest * rest * rest)
    }

    companion object {
        private const val FRAME = 16L
        private const val PRESS = 60L
        private const val RELEASE = 240L

        /** how much a pressed key shrinks */
        const val SHRINK = 0.07f
    }
}
