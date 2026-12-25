@file:OptIn(ExperimentalMaterial3Api::class)

/** Material parts with the outline of neobrutalism. They are called exactly like the originals, so a screen changes only its imports. */
package helium314.keyboard.yolo.neo

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonElevation
import androidx.compose.material3.CardColors
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CardElevation
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button as MButton
import androidx.compose.material3.Card as MCard
import androidx.compose.material3.FilledTonalButton as MTonal
import androidx.compose.material3.OutlinedIconButton as MIcon
import androidx.compose.material3.Surface as MSurface

@Composable
fun Surface(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = edge(shape, color),
    content: @Composable () -> Unit,
) = MSurface(modifier, shape, color, contentColor, if (Design.material) tonalElevation else 0.dp, if (Design.material) shadowElevation else 0.dp, border, content)

@Composable
fun Surface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = edge(shape, color),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = MSurface(onClick, modifier, enabled, shape, color, contentColor, if (Design.material) tonalElevation else 0.dp, if (Design.material) shadowElevation else 0.dp, border, interactionSource, content)

@Composable
fun Surface(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = RectangleShape,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = contentColorFor(color),
    tonalElevation: Dp = 0.dp,
    shadowElevation: Dp = 0.dp,
    border: BorderStroke? = edge(shape, color),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = MSurface(selected, onClick, modifier, enabled, shape, color, contentColor, if (Design.material) tonalElevation else 0.dp, if (Design.material) shadowElevation else 0.dp, border, interactionSource, content)

@Composable
fun Card(
    modifier: Modifier = Modifier,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = if (Design.material) CardDefaults.cardElevation() else CardDefaults.cardElevation(0.dp),
    border: BorderStroke? = edge(shape, colors.containerColor),
    content: @Composable ColumnScope.() -> Unit,
) = MCard(modifier, shape, colors, elevation, border, content)

@Composable
fun Card(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = CardDefaults.shape,
    colors: CardColors = CardDefaults.cardColors(),
    elevation: CardElevation = if (Design.material) CardDefaults.cardElevation() else CardDefaults.cardElevation(0.dp),
    border: BorderStroke? = edge(shape, colors.containerColor),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable ColumnScope.() -> Unit,
) = MCard(onClick, modifier, enabled, shape, colors, elevation, border, interactionSource, content)

/** The main button is black, whatever the accent is. */
@Composable
fun mainButtonColors(): ButtonColors =
    if (Design.material) ButtonDefaults.buttonColors() else ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    )

@Composable
fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = mainButtonColors(),
    elevation: ButtonElevation? = if (Design.material) ButtonDefaults.buttonElevation() else null,
    border: BorderStroke? = if (enabled) edge(shape, colors.containerColor) else null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = MButton(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)

@Composable
fun FilledTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = ButtonDefaults.filledTonalShape,
    colors: ButtonColors = ButtonDefaults.filledTonalButtonColors(),
    elevation: ButtonElevation? = if (Design.material) ButtonDefaults.buttonElevation() else null,
    border: BorderStroke? = if (enabled) edge(shape, colors.containerColor) else null,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) = MTonal(onClick, modifier, enabled, shape, colors, elevation, border, contentPadding, interactionSource, content)

@Composable
fun FilledIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = IconButtonDefaults.filledShape,
    colors: IconButtonColors = IconButtonDefaults.filledIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = MIcon(onClick, modifier, enabled, shape, colors, edge(shape, colors.containerColor), interactionSource, content)

@Composable
fun FilledTonalIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    shape: Shape = IconButtonDefaults.filledShape,
    colors: IconButtonColors = IconButtonDefaults.filledTonalIconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable () -> Unit,
) = MIcon(onClick, modifier, enabled, shape, colors, edge(shape, colors.containerColor), interactionSource, content)

