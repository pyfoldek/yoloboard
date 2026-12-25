// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.utils

import helium314.keyboard.yolo.neo.wide
import helium314.keyboard.yolo.neo.lineOn
import helium314.keyboard.yolo.neo.LocalLine
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import helium314.keyboard.settings.SettingsActivity
import helium314.keyboard.yolo.YoloPalette

/** Settings use the same palette as the keyboard. */
@Composable
fun Theme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val changes = (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()?.value
    val scheme = remember(changes, dark, ctx) { YoloPalette.currentScheme(ctx, ctx.prefs(), dark) }
    val material3 = Typography()
    CompositionLocalProvider(LocalLine provides lineOn(dark)) { MaterialTheme(
        colorScheme = scheme.colors,
        typography = Typography(
            headlineMedium = material3.headlineMedium.copy(fontWeight = FontWeight.Bold),
            titleLarge = material3.titleLarge.copy(fontWeight = FontWeight.Bold),
            titleMedium = material3.titleMedium.copy(fontWeight = FontWeight.Bold),
            titleSmall = material3.titleSmall.copy(fontWeight = FontWeight.Bold),
            bodyLarge = material3.bodyLarge.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.sp),
            bodyMedium = material3.bodyMedium.copy(letterSpacing = 0.sp)
        ).wide(),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(16.dp),
            small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(28.dp),
            large = RoundedCornerShape(28.dp),
        ),
        content = content
    ) }
}

const val previewDark = true
