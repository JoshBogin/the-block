package com.openlane.theblock.core.domain

@JvmInline
value class VehicleId(val value: String) {
    init {
        require(value.isNotBlank())
    }
}

@JvmInline
value class BuyerId(val value: String) {
    init {
        require(value.isNotBlank())
    }

    val isSimulated: Boolean get() = this == Rival || this == SeedBidders

    companion object {
        val Rival = BuyerId("rival")
        val SeedBidders = BuyerId("seed")
    }
}
