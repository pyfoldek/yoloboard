// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import helium314.keyboard.yolo.neo.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import helium314.keyboard.latin.BuildConfig
import helium314.keyboard.latin.R
import helium314.keyboard.latin.utils.JniUtils
import helium314.keyboard.latin.utils.SubtypeLocaleUtils.displayName
import helium314.keyboard.latin.utils.SubtypeSettings
import helium314.keyboard.latin.utils.Theme
import helium314.keyboard.latin.utils.previewDark
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.SettingsDestination
import helium314.keyboard.settings.YoloCard
import helium314.keyboard.settings.initPreview
import helium314.keyboard.settings.preferences.Preference

@Composable
fun MainSettingsScreen(
    navigate: (String) -> Unit,
    onClickBack: () -> Unit,
) {
    @Composable fun Item(name: Int, icon: Int, target: String, description: String? = null) =
        Preference(name = stringResource(name), description = description, onClick = { navigate(target) }, icon = icon)

    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = "",
        settings = emptyList(),
    ) {
        val enabledSubtypes = SubtypeSettings.getEnabledSubtypes(true)
        Scaffold(contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)) { innerPadding ->
            Column(
                Modifier.verticalScroll(rememberScrollState()).then(Modifier.padding(innerPadding))
            ) {
                AppHeader(Modifier.fillMaxWidth().padding(bottom = 20.dp))
                YoloCard {
                    Item(R.string.yolo_privacy, R.drawable.yolo_shield, SettingsDestination.Privacy, stringResource(R.string.yolo_privacy_summary))
                    Item(R.string.settings_screen_appearance, R.drawable.ic_settings_appearance, SettingsDestination.Appearance,
                        stringResource(R.string.yolo_appearance_summary))
                    Item(R.string.yolo_tools, R.drawable.yolo_tools, SettingsDestination.Tools, stringResource(R.string.yolo_tools_summary))
                }
                YoloCard(stringResource(R.string.yolo_group_typing)) {
                    Item(R.string.language_and_layouts_title, R.drawable.ic_settings_languages, SettingsDestination.Languages,
                        enabledSubtypes.joinToString(", ") { it.displayName() })
                    Item(R.string.settings_screen_correction, R.drawable.ic_settings_correction, SettingsDestination.TextCorrection,
                        stringResource(R.string.yolo_correction_summary))
                    Item(R.string.settings_screen_toolbar, R.drawable.ic_settings_toolbar, SettingsDestination.Toolbar,
                        stringResource(R.string.yolo_toolbar_summary))
                    if (JniUtils.sHaveGestureLib)
                        Item(R.string.settings_screen_gesture, R.drawable.ic_settings_gesture, SettingsDestination.GestureTyping)
                    Item(R.string.settings_screen_preferences, R.drawable.ic_settings_preferences, SettingsDestination.Preferences,
                        stringResource(R.string.yolo_preferences_summary))
                }
                YoloCard(stringResource(R.string.yolo_group_more)) {
                    Item(R.string.settings_screen_secondary_layouts, R.drawable.ic_settings_layout, SettingsDestination.Layouts)
                    Item(R.string.dictionary_settings_category, R.drawable.ic_dictionary, SettingsDestination.Dictionaries)
                    Item(R.string.settings_screen_advanced, R.drawable.ic_settings_advanced, SettingsDestination.Advanced)
                    Item(R.string.settings_screen_about, R.drawable.ic_settings_about, SettingsDestination.About)
                }
            }
        }
    }
}

/** Logo, name and version */
@Composable
fun AppHeader(modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        AppLogo()
        Text(
            stringResource(LocalContext.current.applicationInfo.labelRes),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 12.dp)
        )
        Text(
            BuildConfig.VERSION_NAME + " · " + stringResource(R.string.yolo_slogan),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun AppLogo(size: Int = 104) {
    Box(
        Modifier.size(size.dp)
            .clip(RoundedCornerShape((size * 0.31f).dp))
            .background(Brush.linearGradient(listOf(Color(0xFF7F67BE), Color(0xFF4F378B)))),
        contentAlignment = Alignment.Center
    ) {
        // the outer part of an adaptive icon is not visible
        Image(painterResource(R.drawable.ic_launcher_foreground), null, Modifier.requiredSize((size * 1.5f).dp))
    }
}

@Preview
@Composable
private fun PreviewScreen() {
    initPreview(LocalContext.current)
    Theme(previewDark) {
        Surface {
            MainSettingsScreen({}, {})
        }
    }
}
