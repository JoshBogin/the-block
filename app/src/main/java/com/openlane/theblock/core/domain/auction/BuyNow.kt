package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.DomainEventBus
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import javax.inject.Inject

class BuyNow @Inject constructor(
    private val auctions: AuctionRepository,
    private val eventBus: DomainEventBus,
    private val clock: Clock,
) {
    suspend operator fun invoke(vehicleId: VehicleId, bidder: BuyerId): AuctionOutcome {
        val outcome = auctions.update(vehicleId) { it.buyNow(bidder, clock.now()) }
        if (outcome is AuctionOutcome.Accepted) outcome.events.forEach { eventBus.publish(it) }
        return outcome
    }
}
