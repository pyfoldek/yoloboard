// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin.utils

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import helium314.keyboard.settings.SettingsActivity
import helium314.keyboard.yolo.YoloPalette
import helium314.keyboard.yolo.YoloScheme

/** Settings use the same palette as the keyboard. */
@Composable
fun Theme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val changes = (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()?.value
    val scheme = remember(changes, dark, ctx) { YoloPalette.currentScheme(ctx, ctx.prefs(), dark) }
    val colorScheme = remember(scheme) { scheme.toColorScheme() }
    val material3 = Typography()
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            headlineMedium = material3.headlineMedium.copy(fontWeight = FontWeight.Bold),
            titleLarge = material3.titleLarge.copy(fontWeight = FontWeight.Bold),
            titleMedium = material3.titleMedium.copy(fontWeight = FontWeight.Bold),
            titleSmall = material3.titleSmall.copy(fontWeight = FontWeight.Bold),
            bodyLarge = material3.bodyLarge.copy(fontWeight = FontWeight.Medium, letterSpacing = 0.sp),
            bodyMedium = material3.bodyMedium.copy(letterSpacing = 0.sp)
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(16.dp),
            small = RoundedCornerShape(16.dp),
            medium = RoundedCornerShape(28.dp),
            large = RoundedCornerShape(28.dp),
        ),
        content = content
    )
}

private fun YoloScheme.toColorScheme(): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = Color(primary),
        onPrimary = Color(onPrimary),
        primaryContainer = Color(primaryContainer),
        onPrimaryContainer = Color(onPrimaryContainer),
        secondary = Color(primary),
        onSecondary = Color(onPrimary),
        secondaryContainer = Color(secondaryContainer),
        onSecondaryContainer = Color(onSecondaryContainer),
        tertiary = Color(primary),
        onTertiary = Color(onPrimary),
        tertiaryContainer = Color(primaryContainer),
        onTertiaryContainer = Color(onPrimaryContainer),
        background = Color(background),
        onBackground = Color(text),
        surface = Color(background),
        onSurface = Color(text),
        surfaceVariant = Color(popup),
        onSurfaceVariant = Color(hint),
        surfaceTint = Color(primary),
        surfaceContainerLowest = Color(background),
        surfaceContainerLow = Color(card),
        surfaceContainer = Color(card),
        surfaceContainerHigh = Color(if (dark) key else card),
        surfaceContainerHighest = Color(popup),
        outline = Color(outline),
        outlineVariant = Color(outline).copy(alpha = 0.4f),
    )
}

const val previewDark = true
