package helium314.keyboard.yolo.neo

import androidx.compose.ui.geometry.Offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.node.CompositionLocalConsumerModifierNode
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.currentValueOf
import androidx.compose.ui.node.invalidateDraw
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.dp

/** The colour of outlines: black on paint, light where everything around is black. */
val LocalLine = staticCompositionLocalOf { Ink }

/** A flat piece of [color] with a black line around it: what everything here is made of. */
fun Modifier.slab(
    shape: Shape,
    color: Color,
    joined: Boolean = false,
): Modifier = clip(shape).background(color).let { if (color.alpha < 0.1f) it else it.outlined(shape, joined) }

/** The line alone. A [joined] piece lies right under another one of the same card and shares the line between them. */
fun Modifier.outlined(
    shape: Shape,
    joined: Boolean = false,
): Modifier = this then LineElement(shape, joined)

/** The line of a Material surface. What fills the screen or can be seen through has none. */
@Composable
fun edge(
    shape: Shape,
    color: Color,
): BorderStroke? = if (Design.material || shape == RectangleShape || color.alpha < 0.5f) null else BorderStroke(2.dp, LocalLine.current)

private data class LineElement(
    val shape: Shape,
    val joined: Boolean,
) : ModifierNodeElement<LineNode>() {
    override fun create() = LineNode(shape, joined)

    override fun update(node: LineNode) {
        node.shape = shape
        node.joined = joined
        node.invalidateDraw()
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "outlined"
    }
}

private class LineNode(
    var shape: Shape,
    var joined: Boolean,
) : Modifier.Node(),
    DrawModifierNode,
    CompositionLocalConsumerModifierNode {
    override fun ContentDrawScope.draw() {
        drawContent()
        if (Design.material) return
        // small things get a thinner line, or nothing would be left of them
        val w = minOf(2.dp.toPx(), size.minDimension * 0.1f)
        if (w <= 0f) return
        // half of the stroke is outside, so the outer half is cut off
        val up = if (joined) w else 0f
        val p =
            Path().apply {
                addOutline(shape.createOutline(size.copy(height = size.height + up), layoutDirection, this@draw))
                translate(Offset(0f, -up))
            }
        clipPath(p) { drawPath(p, currentValueOf(LocalLine), style = Stroke(w * 2)) }
    }
}

/** The black bar at the bottom of the apps. */
object DockPaint {
    val back: Color @Composable get() = Design.pick(Color(0xFF1C1C1C)) { surfaceContainerHigh }
    val chosen: Color @Composable get() = Design.pick(Color.White) { secondaryContainer }

    @Composable
    fun ink(on: Boolean): Color = Design.pick(if (on) Ink else Color.White) { if (on) onSecondaryContainer else onSurfaceVariant }
}
