package com.openlane.theblock.app.find.data

import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.ConditionGrade
import com.openlane.theblock.app.find.domain.DamageNote
import com.openlane.theblock.app.find.domain.Dealership
import com.openlane.theblock.app.find.domain.Drivetrain
import com.openlane.theblock.app.find.domain.FuelType
import com.openlane.theblock.app.find.domain.Location
import com.openlane.theblock.app.find.domain.ModelYear
import com.openlane.theblock.app.find.domain.Odometer
import com.openlane.theblock.app.find.domain.PhotoUrl
import com.openlane.theblock.app.find.domain.TitleStatus
import com.openlane.theblock.app.find.domain.Transmission
import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.app.find.domain.Vin
import com.openlane.theblock.core.data.remote.VehicleDto
import com.openlane.theblock.core.domain.VehicleId

fun VehicleDto.toVehicleOrNull(): Vehicle? = runCatching {
    Vehicle(
        id = VehicleId(requireNotNull(id)),
        vin = Vin(requireNotNull(vin)),
        year = ModelYear(requireNotNull(year)),
        make = requireNotNull(make),
        model = requireNotNull(model),
        trim = trim.orEmpty(),
        bodyStyle = bodyStyleOf(bodyStyle),
        exteriorColor = exteriorColor.orEmpty(),
        interiorColor = interiorColor.orEmpty(),
        engine = engine.orEmpty(),
        transmission = transmissionOf(transmission),
        drivetrain = drivetrainOf(drivetrain),
        odometer = Odometer(requireNotNull(odometerKm)),
        fuelType = fuelTypeOf(fuelType),
        conditionGrade = ConditionGrade(requireNotNull(conditionGrade)),
        conditionReport = conditionReport.orEmpty(),
        damageNotes = damageNotes.map(::DamageNote),
        titleStatus = titleStatusOf(titleStatus),
        location = Location(city = city.orEmpty(), province = province.orEmpty()),
        dealership = Dealership(sellingDealership.orEmpty()),
        lot = requireNotNull(lot),
        photos = images.map(::PhotoUrl),
    )
}.getOrNull()

fun Vehicle.toEntity() = VehicleEntity(
    id = id.value,
    vin = vin.value,
    year = year.value,
    make = make,
    model = model,
    trim = trim,
    bodyStyle = bodyStyle.name,
    exteriorColor = exteriorColor,
    interiorColor = interiorColor,
    engine = engine,
    transmission = transmission.name,
    drivetrain = drivetrain.name,
    odometerKm = odometer.km,
    fuelType = fuelType.name,
    conditionGrade = conditionGrade.value,
    conditionReport = conditionReport,
    damageNotes = damageNotes.map { it.text },
    titleStatus = titleStatus.name,
    city = location.city,
    province = location.province,
    dealership = dealership.name,
    lot = lot,
    photos = photos.map { it.value },
)

fun VehicleEntity.toDomain() = Vehicle(
    id = VehicleId(id),
    vin = Vin(vin),
    year = ModelYear(year),
    make = make,
    model = model,
    trim = trim,
    bodyStyle = BodyStyle.valueOf(bodyStyle),
    exteriorColor = exteriorColor,
    interiorColor = interiorColor,
    engine = engine,
    transmission = Transmission.valueOf(transmission),
    drivetrain = Drivetrain.valueOf(drivetrain),
    odometer = Odometer(odometerKm),
    fuelType = FuelType.valueOf(fuelType),
    conditionGrade = ConditionGrade(conditionGrade),
    conditionReport = conditionReport,
    damageNotes = damageNotes.map(::DamageNote),
    titleStatus = TitleStatus.valueOf(titleStatus),
    location = Location(city = city, province = province),
    dealership = Dealership(dealership),
    lot = lot,
    photos = photos.map(::PhotoUrl),
)

private fun bodyStyleOf(raw: String?) = when (raw?.lowercase()) {
    "suv" -> BodyStyle.Suv
    "sedan" -> BodyStyle.Sedan
    "truck" -> BodyStyle.Truck
    "hatchback" -> BodyStyle.Hatchback
    "coupe" -> BodyStyle.Coupe
    else -> BodyStyle.Other
}

private fun fuelTypeOf(raw: String?) = when (raw?.lowercase()) {
    "gasoline" -> FuelType.Gasoline
    "hybrid" -> FuelType.Hybrid
    "electric" -> FuelType.Electric
    "diesel" -> FuelType.Diesel
    else -> FuelType.Other
}

private fun transmissionOf(raw: String?) = when (raw?.lowercase()) {
    "automatic" -> Transmission.Automatic
    "cvt" -> Transmission.Cvt
    "manual" -> Transmission.Manual
    "single-speed" -> Transmission.SingleSpeed
    else -> Transmission.Other
}

private fun drivetrainOf(raw: String?) = when (raw?.uppercase()) {
    "FWD" -> Drivetrain.Fwd
    "AWD" -> Drivetrain.Awd
    "4WD" -> Drivetrain.FourWd
    "RWD" -> Drivetrain.Rwd
    else -> Drivetrain.Other
}

private fun titleStatusOf(raw: String?) = when (raw?.lowercase()) {
    "clean" -> TitleStatus.Clean
    "rebuilt" -> TitleStatus.Rebuilt
    "salvage" -> TitleStatus.Salvage
    else -> TitleStatus.Other
}
