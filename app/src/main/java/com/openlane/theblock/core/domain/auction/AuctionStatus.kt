package com.openlane.theblock.core.domain.auction

sealed interface AuctionStatus {
    data object Upcoming : AuctionStatus
    data object Live : AuctionStatus
    data class Ended(val result: AuctionResult) : AuctionStatus
}

enum class AuctionResult { Sold, SoldBuyNow, ReserveNotMet, NoBids }

enum class Milestone { Started, EndingSoon, Closed }
