// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import helium314.keyboard.latin.R
import helium314.keyboard.latin.utils.getActivity
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.Setting
import helium314.keyboard.settings.SettingsActivity
import helium314.keyboard.settings.dialogs.TextInputDialog
import helium314.keyboard.settings.preferences.Preference
import helium314.keyboard.settings.preferences.SliderPreference
import helium314.keyboard.settings.preferences.SwitchPreference
import helium314.keyboard.yolo.SecretPhrase
import helium314.keyboard.yolo.YoloPrefs

@Composable
fun ToolsScreen(onClickBack: () -> Unit) {
    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = stringResource(R.string.yolo_tools),
        settings = listOf(
            YoloPrefs.CALCULATOR,
            YoloPrefs.CLEAN_LINKS,
            R.string.yolo_group_secret,
            YoloPrefs.SECRET_PHRASE,
            R.string.yolo_group_passwords,
            YoloPrefs.PASSWORD_LENGTH,
            YoloPrefs.PASSWORD_SYMBOLS,
        )
    )
}

fun createToolsSettings(context: Context) = listOf(
    Setting(context, YoloPrefs.CALCULATOR, R.string.yolo_calculator, R.string.yolo_calculator_summary) {
        SwitchPreference(it, YoloPrefs.DEFAULT_CALCULATOR)
    },
    Setting(context, YoloPrefs.CLEAN_LINKS, R.string.yolo_clean_links, R.string.yolo_clean_links_summary) {
        SwitchPreference(it, YoloPrefs.DEFAULT_CLEAN_LINKS)
    },
    Setting(context, YoloPrefs.PASSWORD_LENGTH, R.string.yolo_password_length) {
        SliderPreference(
            name = it.title,
            key = it.key,
            default = YoloPrefs.DEFAULT_PASSWORD_LENGTH,
            range = 8f..64f,
            description = { length -> length.toString() }
        )
    },
    Setting(context, YoloPrefs.PASSWORD_SYMBOLS, R.string.yolo_password_symbols) {
        SwitchPreference(it, YoloPrefs.DEFAULT_PASSWORD_SYMBOLS)
    },
    Setting(context, YoloPrefs.SECRET_PHRASE, R.string.yolo_secret_phrase) {
        val ctx = LocalContext.current
        (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()?.value
        // not saveable, the phrase should not end up in the saved state
        var showDialog by remember { mutableStateOf(false) }
        val isSet = SecretPhrase.isSet(ctx.prefs())
        Preference(
            name = it.title,
            description = stringResource(if (isSet) R.string.yolo_secret_phrase_set else R.string.yolo_secret_phrase_unset),
            onClick = { showDialog = true }
        )
        if (showDialog) TextInputDialog(
            onDismissRequest = { showDialog = false },
            onConfirmed = { phrase ->
                if (!SecretPhrase.set(ctx.prefs(), phrase.trim()))
                    Toast.makeText(ctx, R.string.yolo_secret_phrase_error, Toast.LENGTH_LONG).show()
            },
            title = { Text(it.title) },
            description = { Text(stringResource(R.string.yolo_secret_phrase_hint)) },
            keyboardType = KeyboardType.Password,
            checkTextValid = { true }
        )
    },
)
