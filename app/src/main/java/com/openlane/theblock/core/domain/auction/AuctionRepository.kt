package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.VehicleId
import kotlinx.coroutines.flow.Flow

interface AuctionRepository {
    fun observe(vehicleId: VehicleId): Flow<Auction?>
    fun observeAll(): Flow<List<Auction>>
    fun observeBidOnBy(buyer: BuyerId): Flow<List<Auction>>
    suspend fun get(vehicleId: VehicleId): Auction?
    suspend fun getAll(): List<Auction>
    suspend fun update(vehicleId: VehicleId, change: (Auction) -> AuctionOutcome): AuctionOutcome
}
