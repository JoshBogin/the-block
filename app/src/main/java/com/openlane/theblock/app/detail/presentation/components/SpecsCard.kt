package com.openlane.theblock.app.detail.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.openlane.theblock.R
import com.openlane.theblock.app.detail.presentation.PreviewDetail
import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.core.presentation.formatKm
import com.openlane.theblock.core.presentation.label
import com.openlane.theblock.ui.theme.TheBlockAppTheme

@Composable
fun SpecsCard(vehicle: Vehicle, modifier: Modifier = Modifier) {
    val specs = listOf(
        R.string.spec_engine to vehicle.engine,
        R.string.spec_transmission to stringResource(vehicle.transmission.label),
        R.string.spec_drivetrain to stringResource(vehicle.drivetrain.label),
        R.string.spec_fuel to stringResource(vehicle.fuelType.label),
        R.string.spec_body to stringResource(vehicle.bodyStyle.label),
        R.string.spec_mileage to formatKm(vehicle.odometer.km),
        R.string.spec_exterior to vehicle.exteriorColor,
        R.string.spec_interior to vehicle.interiorColor,
    )
    DetailCard(title = stringResource(R.string.specs), modifier = modifier) {
        specs.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                row.forEach { (label, value) -> Spec(stringResource(label), value, Modifier.weight(1f)) }
            }
        }
        HorizontalDivider(color = colorScheme.outlineVariant, modifier = Modifier.padding(top = 2.dp))
        Spec(stringResource(R.string.spec_vin), vehicle.vin.value)
    }
}

@Composable
private fun Spec(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.semantics(mergeDescendants = true) {},
    ) {
        Text(label, style = typography.labelSmall, color = colorScheme.onSurfaceVariant)
        Text(value, style = typography.bodyLarge, color = colorScheme.onSurface)
    }
}

@PreviewLightDark
@Composable
private fun SpecsCardPreview() {
    TheBlockAppTheme {
        SpecsCard(vehicle = PreviewDetail.live.vehicle)
    }
}
