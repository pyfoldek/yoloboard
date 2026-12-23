// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.core.graphics.drawable.toBitmap
import helium314.keyboard.latin.R
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.getActivity
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.settings.SearchSettingsScreen
import helium314.keyboard.settings.Setting
import helium314.keyboard.settings.SettingsActivity
import helium314.keyboard.settings.dialogs.ConfirmationDialog
import helium314.keyboard.settings.dialogs.ThreeButtonAlertDialog
import helium314.keyboard.settings.preferences.ListPreference
import helium314.keyboard.settings.preferences.Preference
import helium314.keyboard.settings.preferences.SwitchPreference
import helium314.keyboard.yolo.YoloActions
import helium314.keyboard.yolo.YoloPrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val OFFLINE = "yolo_offline"

@Composable
fun PrivacyScreen(onClickBack: () -> Unit) {
    val ctx = LocalContext.current
    (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()?.value // recompose on changes
    val history = ctx.prefs().getBoolean(Settings.PREF_ENABLE_CLIPBOARD_HISTORY, Defaults.PREF_ENABLE_CLIPBOARD_HISTORY)
    SearchSettingsScreen(
        onClickBack = onClickBack,
        title = stringResource(R.string.yolo_privacy),
        settings = listOf(
            OFFLINE,
            R.string.yolo_group_incognito,
            Settings.PREF_ALWAYS_INCOGNITO_MODE,
            YoloPrefs.INCOGNITO_APPS,
            R.string.yolo_group_protection,
            YoloPrefs.HIDE_FROM_SCREENSHOTS,
            YoloPrefs.SKIP_SENSITIVE_CLIPS,
            R.string.yolo_group_data,
            Settings.PREF_ENABLE_CLIPBOARD_HISTORY,
            if (history) Settings.PREF_CLIPBOARD_HISTORY_RETENTION_TIME else null,
            YoloPrefs.WIPE,
        )
    )
}

fun createPrivacySettings(context: Context) = listOf(
    Setting(context, OFFLINE, R.string.yolo_offline, R.string.yolo_offline_summary) {
        Preference(name = it.title, description = it.description, onClick = { }, icon = R.drawable.yolo_offline)
    },
    Setting(context, YoloPrefs.INCOGNITO_APPS, R.string.yolo_incognito_apps, R.string.yolo_incognito_apps_summary) {
        val ctx = LocalContext.current
        (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()?.value
        val count = YoloPrefs.incognitoApps(ctx.prefs()).size
        var showDialog by rememberSaveable { mutableStateOf(false) }
        Preference(name = it.title, description = it.description, onClick = { showDialog = true }) {
            if (count > 0) Text(count.toString(), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
        }
        if (showDialog) IncognitoAppsDialog(it.title) { showDialog = false }
    },
    Setting(context, YoloPrefs.HIDE_FROM_SCREENSHOTS, R.string.yolo_hide_from_screenshots) {
        ListPreference(
            it,
            listOf(
                stringResource(R.string.yolo_hide_never) to YoloPrefs.HideFromScreenshots.NEVER.name,
                stringResource(R.string.yolo_hide_passwords) to YoloPrefs.HideFromScreenshots.PASSWORDS.name,
                stringResource(R.string.yolo_hide_always) to YoloPrefs.HideFromScreenshots.ALWAYS.name,
            ),
            YoloPrefs.DEFAULT_HIDE_FROM_SCREENSHOTS
        )
    },
    Setting(context, YoloPrefs.SKIP_SENSITIVE_CLIPS, R.string.yolo_skip_sensitive_clips, R.string.yolo_skip_sensitive_clips_summary) {
        SwitchPreference(it, YoloPrefs.DEFAULT_SKIP_SENSITIVE_CLIPS)
    },
    Setting(context, YoloPrefs.WIPE, R.string.yolo_wipe, R.string.yolo_wipe_summary) {
        val ctx = LocalContext.current
        val scope = rememberCoroutineScope()
        var showDialog by rememberSaveable { mutableStateOf(false) }
        Preference(name = it.title, description = it.description, onClick = { showDialog = true })
        if (showDialog) ConfirmationDialog(
            onDismissRequest = { showDialog = false },
            onConfirmed = {
                scope.launch {
                    withContext(Dispatchers.IO) { YoloActions.wipe(ctx) }
                    Toast.makeText(ctx, R.string.yolo_wipe_done, Toast.LENGTH_SHORT).show()
                }
            },
            title = { Text(it.title) },
            content = { Text(stringResource(R.string.yolo_wipe_confirm)) },
            confirmButtonText = stringResource(R.string.yolo_wipe_action)
        )
    },
)

private class App(val packageName: String, val name: String)

private fun loadApps(context: Context, selected: Set<String>): List<App> {
    val pm = context.packageManager
    val launcher = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    return pm.queryIntentActivities(launcher, 0)
        .distinctBy { it.activityInfo.packageName }
        .filter { it.activityInfo.packageName != context.packageName }
        .map { App(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
        .sortedWith(compareBy({ it.packageName !in selected }, { it.name.lowercase() }))
}

@Composable
private fun IncognitoAppsDialog(title: String, onDismissRequest: () -> Unit) {
    val ctx = LocalContext.current
    var selected by remember { mutableStateOf(YoloPrefs.incognitoApps(ctx.prefs())) }
    val apps by produceState<List<App>?>(null) { value = withContext(Dispatchers.IO) { loadApps(ctx, selected) } }
    ThreeButtonAlertDialog(
        onDismissRequest = onDismissRequest,
        onConfirmed = { ctx.prefs().edit { putStringSet(YoloPrefs.INCOGNITO_APPS, selected) } },
        title = { Text(title) },
        content = {
            val list = apps
            if (list == null)
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            else LazyColumn {
                items(list, { it.packageName }) { app ->
                    val checked = app.packageName in selected
                    fun toggle() { selected = if (checked) selected - app.packageName else selected + app.packageName }
                    Row(
                        Modifier.fillMaxWidth().clickable { toggle() }.heightIn(min = 52.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppIcon(app.packageName)
                        Text(app.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge,
                            maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Checkbox(checked, { toggle() })
                    }
                }
            }
        }
    )
}

@Composable
private fun AppIcon(packageName: String) {
    val ctx = LocalContext.current
    val icon by produceState<ImageBitmap?>(null, packageName) {
        value = withContext(Dispatchers.IO) {
            runCatching { ctx.packageManager.getApplicationIcon(packageName).toBitmap(96, 96).asImageBitmap() }.getOrNull()
        }
    }
    Box(Modifier.size(36.dp)) { icon?.let { Image(it, null, Modifier.size(36.dp)) } }
}
