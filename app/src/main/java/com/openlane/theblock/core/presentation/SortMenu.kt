package com.openlane.theblock.core.presentation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.ui.theme.LocalExtendedColors
import com.openlane.theblock.ui.theme.TheBlockAppTheme

data class SortMenuOption<T>(
    val value: T,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    @StringRes val shortLabel: Int = label,
)

@Composable
fun <T> SortMenu(
    options: List<SortMenuOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedLabel = (options.firstOrNull { it.value == selected } ?: options.first()).shortLabel
    Box(modifier = modifier) {
        TextButton(
            onClick = { expanded = true },
            enabled = enabled,
            colors = ButtonDefaults.textButtonColors(contentColor = LocalExtendedColors.current.link),
        ) {
            Icon(painterResource(R.drawable.ic_sort), contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(stringResource(selectedLabel), style = typography.labelMedium.copy(fontWeight = FontWeight.SemiBold))
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(20.dp),
            containerColor = colorScheme.surface,
            modifier = Modifier.width(240.dp),
        ) {
            options.forEach { option ->
                val isSelected = option.value == selected
                DropdownMenuItem(
                    text = {
                        Text(
                            text = stringResource(option.label),
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        )
                    },
                    leadingIcon = { Icon(painterResource(option.icon), contentDescription = null, modifier = Modifier.size(20.dp)) },
                    onClick = {
                        expanded = false
                        onSelect(option.value)
                    },
                    colors = MenuDefaults.itemColors(
                        textColor = if (isSelected) colorScheme.secondary else colorScheme.onSurface,
                        leadingIconColor = if (isSelected) LocalExtendedColors.current.accent else colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier
                        .padding(horizontal = 8.dp)
                        .height(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) colorScheme.primaryContainer else Color.Transparent)
                        .semantics { this.selected = isSelected },
                )
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SortMenuPreview() {
    TheBlockAppTheme {
        SortMenu(
            options = listOf(
                SortMenuOption(0, R.string.sort_ending_soonest, R.drawable.ic_timer),
                SortMenuOption(1, R.string.sort_price_low, R.drawable.ic_trending_up),
            ),
            selected = 0,
            onSelect = {},
        )
    }
}
