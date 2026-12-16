package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import java.time.Instant
import java.util.UUID

@JvmInline
value class BidId(val value: String) {
    init {
        require(value.isNotBlank())
    }

    companion object {
        fun new() = BidId(UUID.randomUUID().toString())
    }
}

data class Bid(
    val id: BidId,
    val bidder: BuyerId,
    val amount: Money,
    val placedAt: Instant,
)
