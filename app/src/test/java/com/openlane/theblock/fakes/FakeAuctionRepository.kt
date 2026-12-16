package com.openlane.theblock.fakes

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionOutcome
import com.openlane.theblock.core.domain.auction.AuctionRepository
import com.openlane.theblock.core.domain.auction.Rejection
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeAuctionRepository(vararg initial: Auction) : AuctionRepository {
    private val auctions = MutableStateFlow(initial.associateBy { it.vehicleId })

    override fun observe(vehicleId: VehicleId): Flow<Auction?> = auctions.map { it[vehicleId] }

    override fun observeAll(): Flow<List<Auction>> = auctions.map { it.values.toList() }

    override fun observeBidOnBy(buyer: BuyerId): Flow<List<Auction>> =
        auctions.map { all -> all.values.filter { auction -> auction.bids.any { it.bidder == buyer } } }

    override suspend fun get(vehicleId: VehicleId): Auction? = auctions.value[vehicleId]

    override suspend fun getAll(): List<Auction> = auctions.value.values.toList()

    override suspend fun update(vehicleId: VehicleId, change: (Auction) -> AuctionOutcome): AuctionOutcome {
        val auction = auctions.value[vehicleId] ?: return AuctionOutcome.Rejected(Rejection.NotFound)
        val outcome = change(auction)
        if (outcome is AuctionOutcome.Accepted) auctions.value += vehicleId to outcome.auction
        return outcome
    }

    fun put(auction: Auction) {
        auctions.value += auction.vehicleId to auction
    }
}
