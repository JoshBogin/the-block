package com.openlane.theblock.app.track.domain

import com.openlane.theblock.app.find.domain.VehicleRepository
import com.openlane.theblock.app.find.domain.VehicleSummary
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.auction.AuctionRepository
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class TrackedVehicle(val summary: VehicleSummary, val addedAt: Instant)

class ObserveTrackedVehicles @Inject constructor(
    private val watchlists: WatchlistRepository,
    private val vehicles: VehicleRepository,
    private val auctions: AuctionRepository,
    private val clock: Clock,
) {
    operator fun invoke(buyer: BuyerId): Flow<List<TrackedVehicle>> =
        combine(watchlists.observe(buyer), vehicles.observeAll(), auctions.observeAll()) { watchlist, vehicles, auctions ->
            val now = clock.now()
            val auctionsById = auctions.associateBy { it.vehicleId }
            vehicles.mapNotNull { vehicle ->
                val addedAt = watchlist.addedAt[vehicle.id] ?: return@mapNotNull null
                val auction = auctionsById[vehicle.id] ?: return@mapNotNull null
                TrackedVehicle(VehicleSummary.from(vehicle, auction, now), addedAt)
            }
        }
}
