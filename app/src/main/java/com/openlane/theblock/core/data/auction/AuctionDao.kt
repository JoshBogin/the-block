package com.openlane.theblock.core.data.auction

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AuctionDao {
    @Transaction
    @Query("SELECT * FROM auctions WHERE vehicleId = :vehicleId")
    fun observe(vehicleId: String): Flow<AuctionWithBids?>

    @Transaction
    @Query("SELECT * FROM auctions")
    fun observeAll(): Flow<List<AuctionWithBids>>

    @Transaction
    @Query("SELECT * FROM auctions WHERE vehicleId IN (SELECT DISTINCT vehicleId FROM bids WHERE bidder = :bidder)")
    fun observeBidOnBy(bidder: String): Flow<List<AuctionWithBids>>

    @Transaction
    @Query("SELECT * FROM auctions WHERE vehicleId = :vehicleId")
    suspend fun get(vehicleId: String): AuctionWithBids?

    @Transaction
    @Query("SELECT * FROM auctions")
    suspend fun getAll(): List<AuctionWithBids>

    // Upsert updates in place; a REPLACE would delete the row and cascade-delete its bids.
    @Upsert
    suspend fun upsertAuction(auction: AuctionEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAuctions(auctions: List<AuctionEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertBids(bids: List<BidEntity>)

    @Transaction
    suspend fun save(auction: AuctionEntity, bids: List<BidEntity>) {
        upsertAuction(auction)
        insertBids(bids)
    }

    @Transaction
    suspend fun insertSeed(auctions: List<AuctionEntity>, bids: List<BidEntity>) {
        insertAuctions(auctions)
        insertBids(bids)
    }
}
