package helium314.keyboard.yolo.neo

import android.content.SharedPreferences
import helium314.keyboard.yolo.YoloPrefs
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/** Which of the two looks the app wears: neobrutalism or the Material it had before. */
object Design {
    var material by mutableStateOf(false)
        private set

    /** The keyboard works before the phone is unlocked, so the choice lies in the preferences of the keyboard. */
    fun load(prefs: SharedPreferences) {
        val saved = prefs.getBoolean(YoloPrefs.MATERIAL, false)
        if (saved != material) material = saved
    }

    /** [bright] in the new look, the colour the place had before in Material. */
    @Composable
    fun pick(bright: Color, calm: @Composable ColorScheme.() -> Color): Color = if (material) MaterialTheme.colorScheme.calm() else bright
}
