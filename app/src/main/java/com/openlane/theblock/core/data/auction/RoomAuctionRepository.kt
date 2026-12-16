package com.openlane.theblock.core.data.auction

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionOutcome
import com.openlane.theblock.core.domain.auction.AuctionRepository
import com.openlane.theblock.core.domain.auction.Rejection
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Singleton
class RoomAuctionRepository @Inject constructor(
    private val dao: AuctionDao,
) : AuctionRepository {
    private val mutex = Mutex()

    override fun observe(vehicleId: VehicleId): Flow<Auction?> = dao.observe(vehicleId.value).map { it?.toDomain() }

    override fun observeAll(): Flow<List<Auction>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override fun observeBidOnBy(buyer: BuyerId): Flow<List<Auction>> =
        dao.observeBidOnBy(buyer.value).map { rows -> rows.map { it.toDomain() } }

    override suspend fun get(vehicleId: VehicleId): Auction? = dao.get(vehicleId.value)?.toDomain()

    override suspend fun getAll(): List<Auction> = dao.getAll().map { it.toDomain() }

    override suspend fun update(vehicleId: VehicleId, change: (Auction) -> AuctionOutcome): AuctionOutcome =
        mutex.withLock {
            val current = get(vehicleId) ?: return@withLock AuctionOutcome.Rejected(Rejection.NotFound)
            val outcome = change(current)
            if (outcome is AuctionOutcome.Accepted) {
                val auction = outcome.auction
                dao.save(auction.toEntity(), auction.bids.map { it.toEntity(vehicleId) })
            }
            outcome
        }
}
