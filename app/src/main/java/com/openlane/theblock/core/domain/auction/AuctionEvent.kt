package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.DomainEvent
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId

sealed interface AuctionEvent : DomainEvent {
    val vehicleId: VehicleId
}

data class BidPlaced(override val vehicleId: VehicleId, val bid: Bid) : AuctionEvent
data class Outbid(override val vehicleId: VehicleId, val outbidBuyer: BuyerId, val bidId: BidId) : AuctionEvent
data class ReserveMet(override val vehicleId: VehicleId) : AuctionEvent
data class AuctionStarting(override val vehicleId: VehicleId) : AuctionEvent
data class AuctionEndingSoon(override val vehicleId: VehicleId) : AuctionEvent
data class AuctionWon(override val vehicleId: VehicleId, val winner: BuyerId, val price: Money) : AuctionEvent
data class AuctionLost(override val vehicleId: VehicleId, val buyer: BuyerId) : AuctionEvent
