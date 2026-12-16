package com.openlane.theblock.app.detail.presentation

import com.openlane.theblock.app.detail.domain.VehicleDetail
import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.ConditionGrade
import com.openlane.theblock.app.find.domain.DamageNote
import com.openlane.theblock.app.find.domain.Dealership
import com.openlane.theblock.app.find.domain.Drivetrain
import com.openlane.theblock.app.find.domain.FuelType
import com.openlane.theblock.app.find.domain.Location
import com.openlane.theblock.app.find.domain.ModelYear
import com.openlane.theblock.app.find.domain.Odometer
import com.openlane.theblock.app.find.domain.TitleStatus
import com.openlane.theblock.app.find.domain.Transmission
import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.app.find.domain.Vin
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import com.openlane.theblock.core.domain.auction.Bid
import com.openlane.theblock.core.domain.auction.BidId
import java.time.Duration
import java.time.Instant

internal object PreviewDetail {
    val now: Instant = Instant.parse("2026-12-14T12:00:00Z")
    val buyer = BuyerId("buyer-1")

    private val vehicle = Vehicle(
        id = VehicleId("preview-ram"),
        vin = Vin("73RF5U464EX3GNV9T"),
        year = ModelYear(2023),
        make = "Ram",
        model = "1500",
        trim = "Laramie",
        bodyStyle = BodyStyle.Truck,
        exteriorColor = "Dark Green",
        interiorColor = "White",
        engine = "5.7L HEMI V8",
        transmission = Transmission.Cvt,
        drivetrain = Drivetrain.FourWd,
        odometer = Odometer(58_993),
        fuelType = FuelType.Gasoline,
        conditionGrade = ConditionGrade(3.8),
        conditionReport = "Fair condition overall. Interior has some wear but no major damage.",
        damageNotes = listOf(DamageNote("Light hail damage on roof")),
        titleStatus = TitleStatus.Clean,
        location = Location("Surrey", "BC"),
        dealership = Dealership("Fraser Valley Auto Group"),
        lot = "A-0004",
        photos = emptyList(),
    )

    val live = VehicleDetail(
        vehicle = vehicle,
        auction = Auction(
            vehicleId = vehicle.id,
            lot = vehicle.lot,
            schedule = AuctionSchedule(now - Duration.ofHours(20), now + Duration.ofMinutes(252)),
            startingBid = Money(26_500),
            reserve = Money(40_000),
            buyNow = Money(51_500),
            bids = listOf(
                Bid(BidId("1"), buyer, Money(34_000), now - Duration.ofMinutes(20)),
                Bid(BidId("2"), BuyerId.Rival, Money(34_500), now - Duration.ofMinutes(10)),
            ),
            seedBidCount = 8,
            boughtNow = false,
            milestones = emptySet(),
        ),
    )
}
