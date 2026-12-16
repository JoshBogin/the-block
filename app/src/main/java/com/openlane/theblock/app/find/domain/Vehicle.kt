package com.openlane.theblock.app.find.domain

import com.openlane.theblock.core.domain.VehicleId

data class Vehicle(
    val id: VehicleId,
    val vin: Vin,
    val year: ModelYear,
    val make: String,
    val model: String,
    val trim: String,
    val bodyStyle: BodyStyle,
    val exteriorColor: String,
    val interiorColor: String,
    val engine: String,
    val transmission: Transmission,
    val drivetrain: Drivetrain,
    val odometer: Odometer,
    val fuelType: FuelType,
    val conditionGrade: ConditionGrade,
    val conditionReport: String,
    val damageNotes: List<DamageNote>,
    val titleStatus: TitleStatus,
    val location: Location,
    val dealership: Dealership,
    val lot: String,
    val photos: List<PhotoUrl>,
)
