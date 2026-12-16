package com.openlane.theblock.core.presentation

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.res.stringResource
import com.openlane.theblock.R
import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.Drivetrain
import com.openlane.theblock.app.find.domain.FuelType
import com.openlane.theblock.app.find.domain.TitleStatus
import com.openlane.theblock.app.find.domain.Transmission
import com.openlane.theblock.app.find.domain.Vehicle

@get:StringRes
val BodyStyle.label: Int
    get() = when (this) {
        BodyStyle.Suv -> R.string.body_suv
        BodyStyle.Sedan -> R.string.body_sedan
        BodyStyle.Truck -> R.string.body_truck
        BodyStyle.Hatchback -> R.string.body_hatchback
        BodyStyle.Coupe -> R.string.body_coupe
        BodyStyle.Other -> R.string.other
    }

@get:StringRes
val FuelType.label: Int
    get() = when (this) {
        FuelType.Gasoline -> R.string.fuel_gasoline
        FuelType.Hybrid -> R.string.fuel_hybrid
        FuelType.Electric -> R.string.fuel_electric
        FuelType.Diesel -> R.string.fuel_diesel
        FuelType.Other -> R.string.other
    }

@get:StringRes
val Transmission.label: Int
    get() = when (this) {
        Transmission.Automatic -> R.string.transmission_automatic
        Transmission.Cvt -> R.string.transmission_cvt
        Transmission.Manual -> R.string.transmission_manual
        Transmission.SingleSpeed -> R.string.transmission_single_speed
        Transmission.Other -> R.string.other
    }

@get:StringRes
val Drivetrain.label: Int
    get() = when (this) {
        Drivetrain.Fwd -> R.string.drivetrain_fwd
        Drivetrain.Awd -> R.string.drivetrain_awd
        Drivetrain.FourWd -> R.string.drivetrain_4wd
        Drivetrain.Rwd -> R.string.drivetrain_rwd
        Drivetrain.Other -> R.string.other
    }

@get:StringRes
val TitleStatus.label: Int
    get() = when (this) {
        TitleStatus.Clean -> R.string.title_clean
        TitleStatus.Rebuilt -> R.string.title_rebuilt
        TitleStatus.Salvage -> R.string.title_salvage
        TitleStatus.Other -> R.string.other
    }

@Composable
@ReadOnlyComposable
fun vehicleTitle(vehicle: Vehicle): String = stringResource(R.string.vehicle_title, vehicle.year.value, vehicle.make, vehicle.model)
