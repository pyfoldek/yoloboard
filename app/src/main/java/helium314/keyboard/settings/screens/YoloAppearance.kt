// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import helium314.keyboard.settings.preferences.ListPreference
import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.graphics.ColorUtils
import helium314.keyboard.keyboard.KeyboardSwitcher
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.latin.R
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.getActivity
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.settings.Setting
import helium314.keyboard.settings.SettingsActivity
import helium314.keyboard.settings.preferences.SwitchPreference
import helium314.keyboard.yolo.YoloPalette
import helium314.keyboard.yolo.YoloPrefs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

const val TRY_KEYBOARD = "yolo_try"

fun createYoloAppearanceSettings(context: Context) = listOf(
    Setting(context, TRY_KEYBOARD, R.string.yolo_try) { TryField(it.title) },
    Setting(context, YoloPrefs.MATERIAL, R.string.yolo_design) {
        ListPreference(it, listOf(stringResource(R.string.yolo_design_new) to false, "Material" to true), false) { reload() }
    },
    Setting(context, YoloPrefs.PALETTE, R.string.yolo_palette) { PaletteStrip() },
    Setting(context, YoloPrefs.HUE, R.string.yolo_hue) {
        InlineSlider(it.title, it.key, YoloPrefs.DEFAULT_HUE, 0f..359f, { hue -> "$hue°" }, hueBrush)
    },
    Setting(context, YoloPrefs.AMOLED, R.string.yolo_amoled, R.string.yolo_amoled_summary) {
        SwitchPreference(it, YoloPrefs.DEFAULT_AMOLED) { reload() }
    },
    Setting(context, YoloPrefs.CORNERS, R.string.yolo_corners) {
        InlineSlider(it.title, it.key, YoloPrefs.DEFAULT_CORNERS, 0f..100f, { percent -> "$percent%" })
    },
    Setting(context, YoloPrefs.PRESS_ANIMATION, R.string.yolo_press_animation, R.string.yolo_press_animation_summary) {
        SwitchPreference(it, YoloPrefs.DEFAULT_PRESS_ANIMATION) { reload() }
    },
)

private fun reload() = KeyboardSwitcher.getInstance().setThemeNeedsReload()

@Composable
private fun TryField(hint: String) {
    var text by remember { mutableStateOf("") }
    TextField(
        value = text,
        onValueChange = { text = it },
        placeholder = { Text(hint) },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
    )
}

@Composable
private fun PaletteStrip() {
    val ctx = LocalContext.current
    val prefs = ctx.prefs()
    val changes = (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()?.value
    val dark = isSystemInDarkTheme()
    val current = remember(changes) { YoloPalette.current(prefs) }
    val colors = remember(changes, dark) { YoloPalette.available.map { it to it.scheme(ctx, prefs, dark) } }
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        colors.forEach { (palette, scheme) ->
            val isCurrent = palette == current
            Column(
                Modifier.clip(MaterialTheme.shapes.small)
                    .clickable(role = Role.RadioButton) { select(prefs, palette) }
                    .semantics { selected = isCurrent }
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    Modifier.size(56.dp)
                        .then(if (isCurrent) Modifier.border(3.dp, Color(scheme.primary), CircleShape) else Modifier)
                        .padding(if (isCurrent) 6.dp else 0.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(
                            0.5f to Color(scheme.primary), 0.5f to Color(scheme.primaryContainer)
                        )),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCurrent) Box(
                        Modifier.size(26.dp).background(Color(scheme.onPrimary), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { Icon(painterResource(R.drawable.yolo_check), null, Modifier.size(18.dp), tint = Color(scheme.primary)) }
                }
                Text(
                    stringResource(palette.title),
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (isCurrent) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

private fun select(prefs: SharedPreferences, palette: YoloPalette) {
    prefs.edit {
        putString(YoloPrefs.PALETTE, palette.name)
        // the palette would have no effect with one of the other themes
        putString(Settings.PREF_THEME_COLORS, KeyboardTheme.THEME_YOLO)
        putString(Settings.PREF_THEME_COLORS_NIGHT, KeyboardTheme.THEME_YOLO)
    }
    reload()
}

private val hueBrush by lazy {
    Brush.horizontalGradient((0..360 step 20).map {
        val angle = Math.toRadians(it.toDouble())
        Color(ColorUtils.LABToColor(65.0, 46 * cos(angle), 46 * sin(angle)))
    })
}

/** Slider directly in the list, the value is stored when it's released. */
@Composable
private fun InlineSlider(
    title: String,
    key: String,
    default: Int,
    range: ClosedFloatingPointRange<Float>,
    description: (Int) -> String,
    track: Brush? = null
) {
    val prefs = LocalContext.current.prefs()
    val stored = prefs.getInt(key, default)
    var value by remember(stored) { mutableFloatStateOf(stored.toFloat()) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 10.dp)) {
        Row {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Text(description(value.roundToInt()), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        Box(contentAlignment = Alignment.Center) {
            if (track != null)
                Box(Modifier.fillMaxWidth().height(16.dp).background(track, CircleShape))
            Slider(
                value = value,
                onValueChange = { value = it },
                onValueChangeFinished = {
                    prefs.edit { putInt(key, value.roundToInt()) }
                    reload()
                },
                valueRange = range,
                colors = if (track == null) SliderDefaults.colors() else SliderDefaults.colors(
                    activeTrackColor = Color.Transparent,
                    inactiveTrackColor = Color.Transparent,
                    thumbColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    }
}
