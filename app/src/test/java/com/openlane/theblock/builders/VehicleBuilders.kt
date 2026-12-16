package com.openlane.theblock.builders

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
import com.openlane.theblock.app.find.domain.VehicleSummary
import com.openlane.theblock.app.find.domain.Vin
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.AuctionStatus
import java.time.Duration
import java.time.Instant

fun aVehicle(
    id: VehicleId = VehicleA,
    vin: String = "CG2UAF4T8LRBBVWJY",
    year: Int = 2025,
    make: String = "Mazda",
    model: String = "CX-5",
    trim: String = "Turbo",
    bodyStyle: BodyStyle = BodyStyle.Suv,
    fuelType: FuelType = FuelType.Gasoline,
    transmission: Transmission = Transmission.Automatic,
    drivetrain: Drivetrain = Drivetrain.Fwd,
    odometerKm: Int = 24_534,
    grade: Double = 4.0,
    damageNotes: List<String> = emptyList(),
    titleStatus: TitleStatus = TitleStatus.Clean,
    dealership: String = "Highway 7 Auto Sales",
    lot: String = "A-0001",
) = Vehicle(
    id = id,
    vin = Vin(vin),
    year = ModelYear(year),
    make = make,
    model = model,
    trim = trim,
    bodyStyle = bodyStyle,
    exteriorColor = "Blue",
    interiorColor = "Light Grey",
    engine = "2.5L I4",
    transmission = transmission,
    drivetrain = drivetrain,
    odometer = Odometer(odometerKm),
    fuelType = fuelType,
    conditionGrade = ConditionGrade(grade),
    conditionReport = "Very clean vehicle inside and out.",
    damageNotes = damageNotes.map(::DamageNote),
    titleStatus = titleStatus,
    location = Location(city = "Mississauga", province = "Ontario"),
    dealership = Dealership(dealership),
    lot = lot,
    photos = listOf(PhotoUrl("https://placehold.co/800x600")),
)

fun aSummary(
    vehicle: Vehicle = aVehicle(),
    price: Long = 21_000,
    bidCount: Int = 0,
    status: AuctionStatus = AuctionStatus.Live,
    startsAt: Instant = T0 - Duration.ofHours(1),
    endsAt: Instant = T0 + Duration.ofHours(23),
) = VehicleSummary(vehicle = vehicle, price = Money(price), bidCount = bidCount, status = status, startsAt = startsAt, endsAt = endsAt)
