package com.openlane.theblock.core.data.auction

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "auctions")
data class AuctionEntity(
    @PrimaryKey val vehicleId: String,
    val lot: String,
    val startsAtMillis: Long,
    val endsAtMillis: Long,
    val lastExtendedAtMillis: Long?,
    val startingBid: Long,
    val reserve: Long?,
    val buyNow: Long?,
    val seedBidCount: Int,
    val boughtNow: Boolean,
    val milestones: String,
)

@Entity(
    tableName = "bids",
    foreignKeys = [
        ForeignKey(
            entity = AuctionEntity::class,
            parentColumns = ["vehicleId"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("vehicleId"), Index("bidder")],
)
data class BidEntity(
    @PrimaryKey val id: String,
    val vehicleId: String,
    val bidder: String,
    val amount: Long,
    val placedAtMillis: Long,
)

data class AuctionWithBids(
    @Embedded val auction: AuctionEntity,
    @Relation(parentColumn = "vehicleId", entityColumn = "vehicleId")
    val bids: List<BidEntity>,
)
