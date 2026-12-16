package com.openlane.theblock.core.presentation

import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.ConditionGrade
import com.openlane.theblock.app.find.domain.Dealership
import com.openlane.theblock.app.find.domain.Drivetrain
import com.openlane.theblock.app.find.domain.FuelType
import com.openlane.theblock.app.find.domain.Location
import com.openlane.theblock.app.find.domain.ModelYear
import com.openlane.theblock.app.find.domain.Odometer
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

internal object PreviewVehicles {
    val now: Instant = Instant.parse("2026-12-14T12:00:00Z")

    val live = VehicleSummary(
        vehicle = vehicle(id = "preview-mazda", year = 2025, make = "Mazda", model = "CX-5", trim = "Turbo", km = 24_534, lot = "A-0001"),
        price = Money(21_000),
        bidCount = 11,
        status = AuctionStatus.Live,
        startsAt = now - Duration.ofHours(20),
        endsAt = now + Duration.ofMinutes(134),
    )

    val upcomingSalvage = VehicleSummary(
        vehicle = vehicle(
            id = "preview-bmw",
            year = 2021,
            make = "BMW",
            model = "3 Series",
            trim = "330i xDrive",
            km = 69_042,
            lot = "A-0006",
            titleStatus = TitleStatus.Salvage,
        ),
        price = Money(10_500),
        bidCount = 0,
        status = AuctionStatus.Upcoming,
        startsAt = now + Duration.ofHours(3),
        endsAt = now + Duration.ofHours(27),
    )

    val all = listOf(live, upcomingSalvage)

    private fun vehicle(
        id: String,
        year: Int,
        make: String,
        model: String,
        trim: String,
        km: Int,
        lot: String,
        titleStatus: TitleStatus = TitleStatus.Clean,
    ) = Vehicle(
        id = VehicleId(id),
        vin = Vin("CG2UAF4T8LRBBVWJY"),
        year = ModelYear(year),
        make = make,
        model = model,
        trim = trim,
        bodyStyle = BodyStyle.Suv,
        exteriorColor = "Blue",
        interiorColor = "Black",
        engine = "2.5L I4",
        transmission = Transmission.Automatic,
        drivetrain = Drivetrain.Awd,
        odometer = Odometer(km),
        fuelType = FuelType.Gasoline,
        conditionGrade = ConditionGrade(4.0),
        conditionReport = "",
        damageNotes = emptyList(),
        titleStatus = titleStatus,
        location = Location("Mississauga", "ON"),
        dealership = Dealership("Highway 7 Auto Sales"),
        lot = lot,
        photos = emptyList(),
    )
}
