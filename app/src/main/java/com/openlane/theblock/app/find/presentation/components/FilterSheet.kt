package com.openlane.theblock.app.find.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.app.find.domain.FilterOptions
import com.openlane.theblock.app.find.domain.MakeModel
import com.openlane.theblock.app.find.domain.VehicleQuery
import com.openlane.theblock.app.find.presentation.FilterActions
import com.openlane.theblock.app.find.presentation.FilterGroup
import com.openlane.theblock.app.find.presentation.title
import com.openlane.theblock.core.presentation.PreviewVehicles
import com.openlane.theblock.core.presentation.label
import com.openlane.theblock.ui.theme.TheBlockAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterSheet(
    group: FilterGroup,
    query: VehicleQuery,
    options: FilterOptions,
    resultCount: Int?,
    actions: FilterActions,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val searchState = rememberTextFieldState()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colorScheme.surface,
        modifier = modifier,
    ) {
        Column {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 24.dp, end = 12.dp),
            ) {
                Text(
                    text = stringResource(group.title),
                    style = typography.titleLarge,
                    color = colorScheme.secondary,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close), tint = colorScheme.onSurfaceVariant)
                }
            }
            when (group) {
                FilterGroup.Price -> PriceFilter(query, options, actions, Modifier.padding(SliderPadding), showInputs = true)
                FilterGroup.Year -> YearFilter(query, options, actions, Modifier.padding(SliderPadding), showInputs = true)
                FilterGroup.Mileage -> MileageFilter(query, options, actions, Modifier.padding(SliderPadding), showInputs = true)
                FilterGroup.MakeModel -> {
                    SheetSearchField(searchState, R.string.filter_search_makes)
                    MakeModelList(query, options, actions, searchState.text.trim().toString(), Modifier.weight(1f, fill = false))
                }
                FilterGroup.BodyType -> {
                    SheetSearchField(searchState, R.string.filter_search_body_types)
                    BodyTypeList(query, options, actions, searchState.text.trim().toString(), Modifier.weight(1f, fill = false))
                }
            }
            HorizontalDivider(color = colorScheme.outlineVariant)
            FilterActionsBar(
                resultCount = resultCount,
                onReset = { actions.onResetFilters(group) },
                onShowResults = onDismiss,
            )
        }
    }
}

private val SliderPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp)

@Composable
private fun SheetSearchField(state: TextFieldState, @StringRes hint: Int, modifier: Modifier = Modifier) {
    TextField(
        state = state,
        placeholder = { Text(stringResource(hint)) },
        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
        lineLimits = TextFieldLineLimits.SingleLine,
        shape = RoundedCornerShape(24.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colorScheme.surfaceVariant,
            unfocusedContainerColor = colorScheme.surfaceVariant,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 8.dp),
    )
}

@Composable
private fun MakeModelList(
    query: VehicleQuery,
    options: FilterOptions,
    actions: FilterActions,
    search: String,
    modifier: Modifier = Modifier,
) {
    LazyColumn(modifier = modifier.padding(horizontal = 8.dp)) {
        options.makes.forEach { make ->
            val models = options.modelsByMake[make.value].orEmpty()
            val makeMatches = make.value.contains(search, ignoreCase = true)
            val shownModels = if (makeMatches) models else models.filter { it.value.contains(search, ignoreCase = true) }
            if (!makeMatches && shownModels.isEmpty()) return@forEach
            val isSelected = make.value in query.makes
            item(key = make.value) {
                OptionCheckRow(
                    label = make.value,
                    count = make.count,
                    checked = isSelected,
                    onToggle = { actions.onMakeToggle(make.value) },
                )
            }
            if (isSelected) {
                items(shownModels, key = { "${make.value}/${it.value}" }) { model ->
                    val makeModel = MakeModel(make.value, model.value)
                    OptionCheckRow(
                        label = model.value,
                        count = model.count,
                        checked = makeModel in query.models,
                        onToggle = { actions.onModelToggle(makeModel) },
                        indent = 36.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun BodyTypeList(
    query: VehicleQuery,
    options: FilterOptions,
    actions: FilterActions,
    search: String,
    modifier: Modifier = Modifier,
) {
    val labels = options.bodyStyles.associate { it.value to stringResource(it.value.label) }
    val shown = options.bodyStyles.filter { labels.getValue(it.value).contains(search, ignoreCase = true) }
    LazyColumn(modifier = modifier.padding(horizontal = 8.dp)) {
        items(shown, key = { it.value }) { option ->
            OptionCheckRow(
                label = labels.getValue(option.value),
                count = option.count,
                checked = option.value in query.bodyStyles,
                onToggle = { actions.onBodyStyleToggle(option.value) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun FilterSheetPreview() {
    TheBlockAppTheme {
        FilterSheet(
            group = FilterGroup.BodyType,
            query = VehicleQuery(),
            options = FilterOptions.from(PreviewVehicles.all, VehicleQuery()),
            resultCount = 2,
            actions = PreviewFilterActions,
            onDismiss = {},
        )
    }
}
