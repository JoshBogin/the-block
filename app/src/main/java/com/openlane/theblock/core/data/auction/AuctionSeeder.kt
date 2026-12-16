package com.openlane.theblock.core.data.auction

import com.openlane.theblock.core.data.remote.VehicleDto
import com.openlane.theblock.core.domain.Clock
import javax.inject.Inject

class AuctionSeeder @Inject constructor(
    private val dao: AuctionDao,
    private val clock: Clock,
) {
    suspend fun seed(feed: List<VehicleDto>) {
        val now = clock.now()
        val auctions = feed.mapIndexedNotNull { index, dto -> dto.toAuctionOrNull(seedStart(index, feed.size, now), now) }
        dao.insertSeed(
            auctions = auctions.map { it.toEntity() },
            bids = auctions.flatMap { auction -> auction.bids.map { it.toEntity(auction.vehicleId) } },
        )
    }
}
