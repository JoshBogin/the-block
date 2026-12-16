package com.openlane.theblock.app.find.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.openlane.theblock.R
import com.openlane.theblock.app.find.domain.FilterOptions
import com.openlane.theblock.app.find.domain.VehicleQuery
import com.openlane.theblock.app.find.presentation.FilterActions
import com.openlane.theblock.core.presentation.PreviewVehicles
import com.openlane.theblock.core.presentation.label
import com.openlane.theblock.ui.theme.TheBlockAppTheme

@Composable
fun AllFiltersDialog(
    query: VehicleQuery,
    options: FilterOptions,
    resultCount: Int?,
    actions: FilterActions,
    onOpenMakeModel: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        AllFiltersContent(
            query = query,
            options = options,
            resultCount = resultCount,
            actions = actions,
            onOpenMakeModel = onOpenMakeModel,
            onDismiss = onDismiss,
            modifier = modifier,
        )
    }
}

@Composable
private fun AllFiltersContent(
    query: VehicleQuery,
    options: FilterOptions,
    resultCount: Int?,
    actions: FilterActions,
    onOpenMakeModel: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(color = colorScheme.surface, modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.statusBarsPadding().navigationBarsPadding()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 8.dp),
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close_filters), tint = colorScheme.secondary)
                }
                Text(
                    text = stringResource(R.string.filters),
                    style = typography.headlineSmall,
                    color = colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { actions.onResetFilters() }) {
                    Text(stringResource(R.string.reset), color = colorScheme.primary)
                }
            }
            HorizontalDivider(color = colorScheme.outlineVariant)
            Column(
                verticalArrangement = Arrangement.spacedBy(28.dp),
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 28.dp),
            ) {
                PriceFilter(query, options, actions)
                YearFilter(query, options, actions)
                MileageFilter(query, options, actions)
                MakeModelRow(query = query, onClick = onOpenMakeModel)
                OptionChips(
                    title = stringResource(R.string.filter_body_type),
                    options = options.bodyStyles,
                    selected = { it in query.bodyStyles },
                    label = { stringResource(it.label) },
                    onToggle = actions::onBodyStyleToggle,
                )
                OptionChips(
                    title = stringResource(R.string.filter_drivetrain),
                    options = options.drivetrains,
                    selected = { it in query.drivetrains },
                    label = { stringResource(it.label) },
                    onToggle = actions::onDrivetrainToggle,
                )
                OptionChips(
                    title = stringResource(R.string.filter_fuel_type),
                    options = options.fuelTypes,
                    selected = { it in query.fuelTypes },
                    label = { stringResource(it.label) },
                    onToggle = actions::onFuelTypeToggle,
                )
                OptionChips(
                    title = stringResource(R.string.filter_min_condition),
                    options = options.minGrades,
                    selected = { it == query.minGrade },
                    label = { stringResource(R.string.grade_at_least, it.formatGrade()) },
                    onToggle = { actions.onMinGradeSelect(if (it == query.minGrade) null else it) },
                )
                OptionChips(
                    title = stringResource(R.string.filter_title_status),
                    options = options.titleStatuses,
                    selected = { it in query.titleStatuses },
                    label = { stringResource(it.label) },
                    onToggle = actions::onTitleStatusToggle,
                )
                OptionChips(
                    title = stringResource(R.string.filter_transmission),
                    options = options.transmissions,
                    selected = { it in query.transmissions },
                    label = { stringResource(it.label) },
                    onToggle = actions::onTransmissionToggle,
                )
            }
            HorizontalDivider(color = colorScheme.outlineVariant)
            FilterActionsBar(
                resultCount = resultCount,
                onReset = { actions.onResetFilters() },
                onShowResults = onDismiss,
            )
        }
    }
}

@Composable
private fun MakeModelRow(query: VehicleQuery, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.filter_make_model), style = typography.titleSmall, color = colorScheme.secondary)
            Text(
                text = query.makeModelSummary() ?: stringResource(R.string.filter_any_make),
                style = typography.bodyMedium,
                color = if (query.makes.isEmpty()) colorScheme.onSurfaceVariant else colorScheme.tertiary,
            )
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun VehicleQuery.makeModelSummary(): String? {
    if (makes.isEmpty()) return null
    return makes.sorted().flatMap { make ->
        val picked = models.filter { it.make == make }.map { "$make ${it.model}" }.sorted()
        picked.ifEmpty { listOf(stringResource(R.string.filter_all_make, make)) }
    }.joinToString()
}

private fun Double.formatGrade(): String = if (this % 1.0 == 0.0) toInt().toString() else toString()

@PreviewLightDark
@Composable
private fun AllFiltersContentPreview() {
    TheBlockAppTheme {
        AllFiltersContent(
            query = VehicleQuery(makes = setOf("Mazda")),
            options = FilterOptions.from(PreviewVehicles.all, VehicleQuery()),
            resultCount = 2,
            actions = PreviewFilterActions,
            onOpenMakeModel = {},
            onDismiss = {},
        )
    }
}
