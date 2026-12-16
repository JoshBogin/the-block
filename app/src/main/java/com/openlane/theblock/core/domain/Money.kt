package com.openlane.theblock.core.domain

@JvmInline
value class Money(val dollars: Long) : Comparable<Money> {
    init {
        require(dollars >= 0)
    }

    operator fun plus(other: Money) = Money(dollars + other.dollars)
    override fun compareTo(other: Money) = dollars.compareTo(other.dollars)

    companion object {
        val Zero = Money(0)
    }
}

object BidIncrement {
    fun forBid(currentBid: Money): Money = when {
        currentBid.dollars < 10_000 -> Money(100)
        currentBid.dollars < 30_000 -> Money(250)
        else -> Money(500)
    }
}
