package com.openlane.theblock.core.presentation

import com.openlane.theblock.builders.OtherBuyer
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.Money
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BuyerStandingTest {

    private val myBid = aBid(bidder = TheBuyer, amount = Money(21_000))
    private val theirBid = aBid(bidder = OtherBuyer, amount = Money(21_250))

    @Test
    fun `none when the buyer hasn't bid`() {
        assertEquals(BuyerStanding.None, anAuction(bids = listOf(theirBid)).standingOf(TheBuyer, T0))
    }

    @Test
    fun `none when signed out`() {
        assertEquals(BuyerStanding.None, anAuction(bids = listOf(myBid)).standingOf(null, T0))
    }

    @Test
    fun `winning while the buyer holds the high bid`() {
        assertEquals(BuyerStanding.Winning, anAuction(bids = listOf(myBid)).standingOf(TheBuyer, T0))
    }

    @Test
    fun `outbid once someone else bids higher`() {
        assertEquals(BuyerStanding.Outbid, anAuction(bids = listOf(myBid, theirBid)).standingOf(TheBuyer, T0))
    }

    @Test
    fun `won or lost after the auction ends`() {
        val later = T0 + Duration.ofDays(2)
        assertEquals(BuyerStanding.Won, anAuction(bids = listOf(myBid)).standingOf(TheBuyer, later))
        assertEquals(BuyerStanding.Lost, anAuction(bids = listOf(myBid, theirBid)).standingOf(TheBuyer, later))
    }

    @Test
    fun `bids are accepted only while the minimum is below buy now`() {
        assertTrue(anAuction(buyNow = null).acceptsBids)
        assertTrue(anAuction(startingBid = Money(1_000), buyNow = Money(30_000)).acceptsBids)
        assertFalse(anAuction(startingBid = Money(30_000), buyNow = Money(30_000)).acceptsBids)
    }
}
