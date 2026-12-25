package helium314.keyboard.yolo.neo

import helium314.keyboard.latin.R

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

/** The flat paints built on the accent of this generated scheme. */
fun ColorScheme.painted(dark: Boolean): ColorScheme = if (Design.material) this else scheme(primary, dark, false)

fun lineOn(dark: Boolean): Color = if (dark) Color(0xFFEDEDED) else Ink

/** The wide letters of titles. Letters it lacks come from the font of the phone. */
val WideNew = androidx.compose.ui.text.font.FontFamily(
    androidx.compose.ui.text.font.Font(R.font.unbounded, androidx.compose.ui.text.font.FontWeight.Bold),
)
val Wide: androidx.compose.ui.text.font.FontFamily get() = if (Design.material) androidx.compose.ui.text.font.FontFamily.Default else WideNew

/** Titles of this typography in wide letters, a little smaller, since these letters are wider. */
fun androidx.compose.material3.Typography.wide(): androidx.compose.material3.Typography {
    if (Design.material) return this
    fun androidx.compose.ui.text.TextStyle.w() = copy(
        fontFamily = Wide,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        fontSize = fontSize * 0.84f,
        letterSpacing = androidx.compose.ui.unit.TextUnit(-0.02f, androidx.compose.ui.unit.TextUnitType.Em),
    )
    return copy(
        displayLarge = displayLarge.w(), displayMedium = displayMedium.w(), displaySmall = displaySmall.w(),
        headlineLarge = headlineLarge.w(), headlineMedium = headlineMedium.w(), headlineSmall = headlineSmall.w(), titleLarge = titleLarge.w(),
    )
}
