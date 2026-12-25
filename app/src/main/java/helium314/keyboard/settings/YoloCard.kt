// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings

import helium314.keyboard.yolo.neo.Design
import helium314.keyboard.yolo.neo.Ink
import helium314.keyboard.yolo.neo.Paint
import helium314.keyboard.yolo.neo.slab
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import helium314.keyboard.yolo.neo.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import helium314.keyboard.settings.preferences.PreferenceCategory

private val CORNER = 28.dp

/** A big rounded card that groups settings, with an optional title above. */
@Composable
fun YoloCard(title: String? = null, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().padding(horizontal = 12.dp).padding(bottom = 10.dp)) {
        if (title != null) PreferenceCategory(title)
        Surface(
            shape = RoundedCornerShape(CORNER),
            color = MaterialTheme.colorScheme.surfaceContainer,
            contentColor = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(vertical = 4.dp), content = content)
        }
    }
}

/** Shape of an item in a long list, so that all items together look like one card. */
fun listItemShape(index: Int, count: Int): Shape {
    val top = if (index == 0) CORNER else 0.dp
    val bottom = if (index == count - 1) CORNER else 0.dp
    return RoundedCornerShape(top, top, bottom, bottom)
}

val listPadding = PaddingValues(start = 12.dp, end = 12.dp, bottom = 12.dp)

/** Icon on a coloured rounded square. */
@Composable
fun IconTile(@DrawableRes icon: Int, size: Int = 44) {
    Box(
        Modifier.size(size.dp).slab(RoundedCornerShape((size / 3).dp), Design.pick(Paint.of(icon)) { primaryContainer }),
        contentAlignment = Alignment.Center
    ) {
        Icon(painterResource(icon), null, Modifier.size((size / 2 + 2).dp), tint = Design.pick(Ink) { onPrimaryContainer })
    }
}

/** Round button of the top bar. */
@Composable
fun RoundButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.size(52.dp)
    ) {
        Box(contentAlignment = Alignment.Center) { content() }
    }
}
