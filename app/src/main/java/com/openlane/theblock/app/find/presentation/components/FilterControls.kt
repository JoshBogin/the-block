package com.openlane.theblock.app.find.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.then
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.app.find.domain.FilterOption
import com.openlane.theblock.app.find.domain.FilterOptions
import com.openlane.theblock.app.find.domain.VehicleQuery
import com.openlane.theblock.app.find.presentation.FilterActions
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.presentation.PreviewVehicles
import com.openlane.theblock.core.presentation.format
import com.openlane.theblock.core.presentation.formatKm
import com.openlane.theblock.ui.theme.TheBlockAppTheme
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * The slider snaps to [step] and widens [bounds] to whole steps. Values are kept locally while
 * dragging and only reported on release, so the search doesn't rerun on every frame. A thumb
 * left at its end of the track reports null, meaning no limit on that side.
 */
@Composable
fun RangeFilter(
    title: String,
    bounds: IntRange,
    selectedMin: Int?,
    selectedMax: Int?,
    step: Int,
    anyLabel: String,
    format: (Int) -> String,
    onChange: (min: Int?, max: Int?) -> Unit,
    modifier: Modifier = Modifier,
    showInputs: Boolean = false,
) {
    val low = floor(bounds.first.toFloat() / step) * step
    val high = ceil(bounds.last.toFloat() / step) * step
    var range by remember(bounds, selectedMin, selectedMax) {
        mutableStateOf((selectedMin?.toFloat() ?: low)..(selectedMax?.toFloat() ?: high))
    }
    val start = range.start.roundToInt()
    val end = range.endInclusive.roundToInt()
    val isAny = start <= low && end >= high

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        FilterHeading(title = title, value = if (isAny) anyLabel else "${format(start)} – ${format(end)}")
        if (high > low) {
            RangeSlider(
                value = range,
                onValueChange = { range = it },
                valueRange = low..high,
                steps = ((high - low) / step).toInt() - 1,
                onValueChangeFinished = {
                    onChange(
                        range.start.roundToInt().takeIf { it > low },
                        range.endInclusive.roundToInt().takeIf { it < high },
                    )
                },
                colors = sliderColors(),
            )
            BoundLabels(min = format(low.toInt()), max = format(high.toInt()))
        }
        if (showInputs) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
                BoundInput(
                    label = stringResource(R.string.filter_minimum),
                    value = start,
                    onCommit = { typed ->
                        val min = typed.coerceIn(low.toInt(), end)
                        range = min.toFloat()..range.endInclusive
                        onChange(min.takeIf { it > low }, end.takeIf { it < high })
                    },
                    modifier = Modifier.weight(1f),
                )
                BoundInput(
                    label = stringResource(R.string.filter_maximum),
                    value = end,
                    onCommit = { typed ->
                        val max = typed.coerceIn(start, high.toInt())
                        range = range.start..max.toFloat()
                        onChange(start.takeIf { it > low }, max.takeIf { it < high })
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
fun PriceFilter(
    query: VehicleQuery,
    options: FilterOptions,
    actions: FilterActions,
    modifier: Modifier = Modifier,
    showInputs: Boolean = false,
) {
    val bounds = options.priceRange ?: return
    RangeFilter(
        title = stringResource(R.string.filter_price),
        bounds = bounds.start.dollars.toInt()..bounds.endInclusive.dollars.toInt(),
        selectedMin = query.minPrice?.dollars?.toInt(),
        selectedMax = query.maxPrice?.dollars?.toInt(),
        step = 500,
        anyLabel = stringResource(R.string.filter_any_price),
        format = { Money(it.toLong()).format() },
        onChange = { min, max -> actions.onPriceRangeChange(min?.let { Money(it.toLong()) }, max?.let { Money(it.toLong()) }) },
        modifier = modifier,
        showInputs = showInputs,
    )
}

@Composable
fun YearFilter(
    query: VehicleQuery,
    options: FilterOptions,
    actions: FilterActions,
    modifier: Modifier = Modifier,
    showInputs: Boolean = false,
) {
    val bounds = options.yearRange ?: return
    RangeFilter(
        title = stringResource(R.string.filter_year),
        bounds = bounds,
        selectedMin = query.minYear,
        selectedMax = query.maxYear,
        step = 1,
        anyLabel = stringResource(R.string.filter_any_year),
        format = Int::toString,
        onChange = actions::onYearRangeChange,
        modifier = modifier,
        showInputs = showInputs,
    )
}

@Composable
fun MileageFilter(
    query: VehicleQuery,
    options: FilterOptions,
    actions: FilterActions,
    modifier: Modifier = Modifier,
    showInputs: Boolean = false,
) {
    val bounds = options.kmRange ?: return
    MaxFilter(
        title = stringResource(R.string.filter_mileage),
        bounds = 0..bounds.last,
        selectedMax = query.maxKm,
        step = 5_000,
        anyLabel = stringResource(R.string.filter_any_mileage),
        format = ::formatKm,
        onChange = { max -> actions.onKmRangeChange(null, max) },
        modifier = modifier,
        showInputs = showInputs,
    )
}

@Composable
fun MaxFilter(
    title: String,
    bounds: IntRange,
    selectedMax: Int?,
    step: Int,
    anyLabel: String,
    format: (Int) -> String,
    onChange: (max: Int?) -> Unit,
    modifier: Modifier = Modifier,
    showInputs: Boolean = false,
) {
    val low = floor(bounds.first.toFloat() / step) * step
    val high = ceil(bounds.last.toFloat() / step) * step
    var value by remember(bounds, selectedMax) { mutableFloatStateOf(selectedMax?.toFloat() ?: high) }
    val rounded = value.roundToInt()

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        FilterHeading(
            title = title,
            value = if (rounded >= high) anyLabel else stringResource(R.string.filter_up_to, format(rounded)),
        )
        if (high > low) {
            Slider(
                value = value,
                onValueChange = { value = it },
                valueRange = low..high,
                steps = ((high - low) / step).toInt() - 1,
                onValueChangeFinished = { onChange(value.roundToInt().takeIf { it < high }) },
                colors = sliderColors(),
            )
            BoundLabels(min = format(low.toInt()), max = format(high.toInt()))
        }
        if (showInputs) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 12.dp)) {
                BoundInput(
                    label = stringResource(R.string.filter_maximum),
                    value = rounded,
                    onCommit = { typed ->
                        val max = typed.coerceIn(low.toInt(), high.toInt())
                        value = max.toFloat()
                        onChange(max.takeIf { it < high })
                    },
                    modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.weight(1f))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun <T> OptionChips(
    title: String,
    options: List<FilterOption<T>>,
    selected: (T) -> Boolean,
    label: @Composable (T) -> String,
    onToggle: (T) -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = typography.titleSmall, color = colorScheme.secondary)
            if (note != null) Text(note, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
        }
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                val isSelected = selected(option.value)
                FilterChip(
                    selected = isSelected,
                    onClick = { onToggle(option.value) },
                    label = {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(label(option.value), fontWeight = FontWeight.SemiBold)
                            Text(
                                text = option.count.toString(),
                                fontWeight = FontWeight.Normal,
                                color = LocalContentColor.current.copy(alpha = 0.6f),
                            )
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = colorScheme.tertiary,
                        selectedLabelColor = colorScheme.onTertiary,
                        labelColor = colorScheme.onSurface,
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = colorScheme.outline,
                        selectedBorderColor = colorScheme.tertiary,
                    ),
                    modifier = Modifier.height(36.dp),
                )
            }
        }
    }
}

@Composable
fun OptionCheckRow(
    label: String,
    count: Int,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    indent: Dp = 0.dp,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable(role = Role.Checkbox, onClick = onToggle)
            .padding(start = 16.dp + indent, end = 16.dp),
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(checkedColor = colorScheme.tertiary),
            modifier = Modifier.size(20.dp),
        )
        Text(
            text = label,
            style = if (indent > 0.dp) typography.bodyMedium else typography.bodyLarge,
            color = colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Text(count.toString(), style = typography.bodyMedium, color = colorScheme.onSurfaceVariant)
    }
}

@Composable
fun FilterActionsBar(
    resultCount: Int?,
    onReset: () -> Unit,
    onShowResults: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 20.dp),
    ) {
        OutlinedButton(
            onClick = onReset,
            contentPadding = PaddingValues(horizontal = 20.dp),
            modifier = Modifier.height(52.dp),
        ) {
            Text(stringResource(R.string.reset), style = typography.labelLarge, color = colorScheme.secondary)
        }
        Button(
            onClick = onShowResults,
            colors = ButtonDefaults.buttonColors(containerColor = colorScheme.tertiary, contentColor = colorScheme.onTertiary),
            modifier = Modifier
                .weight(1f)
                .height(52.dp),
        ) {
            Text(
                text = resultCount?.let { pluralStringResource(R.plurals.show_results_count, it, it) }
                    ?: stringResource(R.string.show_results),
                style = typography.labelLarge,
            )
        }
    }
}

@Composable
private fun FilterHeading(title: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Text(title, style = typography.titleSmall, color = colorScheme.secondary)
        Text(value, style = typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = colorScheme.onSurface)
    }
}

@Composable
private fun BoundLabels(min: String, max: String) {
    Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(min, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
        Text(max, style = typography.bodySmall, color = colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun sliderColors() = SliderDefaults.colors(
    thumbColor = colorScheme.tertiary,
    activeTrackColor = colorScheme.tertiary,
    inactiveTrackColor = colorScheme.outline,
    activeTickColor = colorScheme.tertiary,
    inactiveTickColor = colorScheme.outline,
)

// The text resets to the applied value after every commit, so a typed value that gets clamped
// (or an empty field) shows what the filter actually uses.
@Composable
private fun BoundInput(
    label: String,
    value: Int,
    onCommit: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = rememberTextFieldState(value.toString())
    var commits by remember { mutableIntStateOf(0) }
    var focused by remember { mutableStateOf(false) }

    LaunchedEffect(value, commits) {
        state.setTextAndPlaceCursorAtEnd(value.toString())
    }
    val commit = {
        state.text.toString().toIntOrNull()?.let(onCommit)
        commits++
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = modifier) {
        Text(label, style = typography.labelMedium, color = colorScheme.onSurfaceVariant)
        OutlinedTextField(
            state = state,
            inputTransformation = DigitsOnly,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            onKeyboardAction = { performDefault ->
                commit()
                performDefault()
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = colorScheme.tertiary),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged {
                    if (focused && !it.isFocused) commit()
                    focused = it.isFocused
                },
        )
    }
}

private val DigitsOnly = InputTransformation.maxLengthReject(7).then {
    if (!asCharSequence().all(Char::isDigit)) revertAllChanges()
}

@PreviewLightDark
@Composable
private fun PriceFilterPreview() {
    TheBlockAppTheme {
        PriceFilter(
            query = VehicleQuery(),
            options = FilterOptions.from(PreviewVehicles.all, VehicleQuery()),
            actions = PreviewFilterActions,
            showInputs = true,
        )
    }
}

@PreviewLightDark
@Composable
private fun FilterActionsBarPreview() {
    TheBlockAppTheme {
        FilterActionsBar(resultCount = 24, onReset = {}, onShowResults = {})
    }
}

@PreviewLightDark
@Composable
private fun OptionCheckRowPreview() {
    TheBlockAppTheme {
        OptionCheckRow(label = PreviewVehicles.live.vehicle.make, count = 4, checked = true, onToggle = {})
    }
}
