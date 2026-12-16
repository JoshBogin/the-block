package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.DomainEventBus
import java.time.Duration
import javax.inject.Inject

class AdvanceAuctions @Inject constructor(
    private val auctions: AuctionRepository,
    private val eventBus: DomainEventBus,
    private val clock: Clock,
) {
    suspend operator fun invoke() {
        val now = clock.now()
        auctions.getAll()
            .filter { it.dueMilestones(now, EndingSoonWithin).isNotEmpty() }
            .forEach { auction ->
                val outcome = auctions.update(auction.vehicleId) { it.advance(now, EndingSoonWithin) }
                if (outcome is AuctionOutcome.Accepted) outcome.events.forEach { eventBus.publish(it) }
            }
    }

    companion object {
        val EndingSoonWithin: Duration = Duration.ofHours(1)
    }
}
