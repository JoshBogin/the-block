package com.openlane.theblock.core.presentation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.ui.theme.TheBlockAppTheme

data class SegmentedTab<T>(val value: T, val label: String, val count: Int? = null)

@Composable
fun <T> SegmentedTabs(
    tabs: List<SegmentedTab<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier) {
        tabs.forEachIndexed { index, tab ->
            SegmentedButton(
                selected = tab.value == selected,
                onClick = { onSelect(tab.value) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = tabs.size),
                colors = SegmentedButtonDefaults.colors(
                    activeContainerColor = colorScheme.tertiary,
                    activeContentColor = colorScheme.onTertiary,
                    activeBorderColor = colorScheme.tertiary,
                    inactiveContainerColor = colorScheme.surface,
                    inactiveContentColor = colorScheme.onSurface,
                    inactiveBorderColor = colorScheme.outline,
                ),
                icon = {},
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tab.label, style = typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                    if (tab.count != null) {
                        Spacer(Modifier.width(6.dp))
                        Text(tab.count.toString(), style = typography.labelLarge)
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SegmentedTabsPreview() {
    TheBlockAppTheme {
        SegmentedTabs(
            tabs = listOf(SegmentedTab(0, stringResource(R.string.nav_find), 12), SegmentedTab(1, stringResource(R.string.nav_track), 3)),
            selected = 0,
            onSelect = {},
        )
    }
}
