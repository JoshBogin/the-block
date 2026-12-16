package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.core.domain.Money

sealed interface AuctionOutcome {
    data class Accepted(val auction: Auction, val events: List<AuctionEvent>) : AuctionOutcome
    data class Rejected(val reason: Rejection) : AuctionOutcome
}

sealed interface Rejection {
    data object NotFound : Rejection
    data object NotLive : Rejection
    data object AlreadyHighBidder : Rejection
    data object BuyNowUnavailable : Rejection
    data class BelowMinimum(val minimum: Money) : Rejection
    data class AtOrAboveBuyNow(val buyNow: Money) : Rejection
}
