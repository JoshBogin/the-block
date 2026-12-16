package com.openlane.theblock.app.bids.domain

import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.app.find.domain.VehicleRepository
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class MyBidSummary(
    val vehicle: Vehicle,
    val auction: Auction,
    val myBid: Money,
    val lastBidAt: Instant,
)

class ObserveMyBids @Inject constructor(
    private val vehicles: VehicleRepository,
    private val auctions: AuctionRepository,
) {
    operator fun invoke(buyer: BuyerId): Flow<List<MyBidSummary>> =
        combine(vehicles.observeAll(), auctions.observeBidOnBy(buyer)) { vehicles, auctions ->
            val byId = vehicles.associateBy { it.id }
            auctions.mapNotNull { auction ->
                val vehicle = byId[auction.vehicleId] ?: return@mapNotNull null
                val mine = auction.bids.filter { it.bidder == buyer }
                val last = mine.maxByOrNull { it.placedAt } ?: return@mapNotNull null
                MyBidSummary(vehicle, auction, mine.maxOf { it.amount }, last.placedAt)
            }
        }
}
