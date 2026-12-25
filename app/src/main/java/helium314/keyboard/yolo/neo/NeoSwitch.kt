package helium314.keyboard.yolo.neo

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** A switch with a black line: bright when on, grey when off. */
@Composable
fun neoSwitchColors(): SwitchColors = if (Design.material) SwitchDefaults.colors() else SwitchDefaults.colors(
    checkedTrackColor = MaterialTheme.colorScheme.secondaryContainer,
    checkedThumbColor = Ink,
    checkedIconColor = MaterialTheme.colorScheme.secondaryContainer,
    checkedBorderColor = LocalLine.current,
    uncheckedBorderColor = LocalLine.current,
)

@Composable
fun NeoSwitch(checked: Boolean, modifier: Modifier = Modifier, enabled: Boolean = true, onCheckedChange: ((Boolean) -> Unit)? = null) =
    Switch(checked, onCheckedChange, modifier, enabled = enabled, colors = neoSwitchColors())
