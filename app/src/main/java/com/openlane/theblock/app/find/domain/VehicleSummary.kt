package com.openlane.theblock.app.find.domain

import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionResult
import com.openlane.theblock.core.domain.auction.AuctionStatus
import java.time.Instant

data class VehicleSummary(
    val vehicle: Vehicle,
    val price: Money,
    val bidCount: Int,
    val status: AuctionStatus,
    val startsAt: Instant,
    val endsAt: Instant,
    val lastExtendedAt: Instant? = null,
) {
    val title: String
        get() = listOf(vehicle.year.value.toString(), vehicle.make, vehicle.model, vehicle.trim)
            .filter { it.isNotBlank() }
            .joinToString(" ")

    val hasDamage: Boolean get() = vehicle.damageNotes.isNotEmpty()

    val hasTitleWarning: Boolean
        get() = vehicle.titleStatus == TitleStatus.Salvage || vehicle.titleStatus == TitleStatus.Rebuilt

    val hasBids: Boolean get() = bidCount > 0

    val isSold: Boolean
        get() = status == AuctionStatus.Ended(AuctionResult.Sold) || status == AuctionStatus.Ended(AuctionResult.SoldBuyNow)

    companion object {
        fun from(vehicle: Vehicle, auction: Auction, now: Instant) = VehicleSummary(
            vehicle = vehicle,
            price = auction.currentBid ?: auction.startingBid,
            bidCount = auction.bidCount,
            status = auction.statusAt(now),
            startsAt = auction.schedule.startsAt,
            endsAt = auction.schedule.endsAt,
            lastExtendedAt = auction.schedule.lastExtendedAt,
        )
    }
}
