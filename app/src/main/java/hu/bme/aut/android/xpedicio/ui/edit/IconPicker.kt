package hu.bme.aut.android.xpedicio.ui.edit

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.FilledIconToggleButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import hu.bme.aut.android.xpedicio.R
import hu.bme.aut.android.xpedicio.ui.icons.HabitIconGroup
import hu.bme.aut.android.xpedicio.ui.icons.HabitIcons

/**
 * Icon chooser grouped by theme. Collapsed, it only shows the group of the selected icon;
 * "All icons" unfolds every group.
 */
@Composable
internal fun IconPicker(selectedKey: String, onSelect: (String) -> Unit) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val selectedGroup = HabitIcons.groups.firstOrNull { group ->
        group.icons.any { it.first == selectedKey }
    } ?: HabitIcons.groups.first()
    val arrowRotation by animateFloatAsState(if (expanded) 180f else 0f, label = "iconArrow")

    Column(
        modifier = Modifier.animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val shownGroups = if (expanded) HabitIcons.groups else listOf(selectedGroup)
        shownGroups.forEach { group ->
            IconGroup(group = group, selectedKey = selectedKey, onSelect = onSelect)
        }
        TextButton(onClick = { expanded = !expanded }) {
            Text(
                stringResource(
                    if (expanded) R.string.icon_picker_less
                    else R.string.icon_picker_all,
                    HabitIcons.entries.size,
                ),
            )
            Icon(
                Icons.Filled.ExpandMore,
                contentDescription = null,
                modifier = Modifier.graphicsLayer { rotationZ = arrowRotation },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun IconGroup(group: HabitIconGroup, selectedKey: String, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(group.titleRes),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            group.icons.forEach { (key, icon) ->
                FilledIconToggleButton(
                    checked = key == selectedKey,
                    onCheckedChange = { onSelect(key) },
                ) {
                    Icon(icon, contentDescription = key)
                }
            }
        }
    }
}
