package com.openlane.theblock.app.find.domain

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.aSummary
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.AuctionStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleSummaryTest {

    @Test
    fun `FIND-10 price is the current bid when there are bids`() {
        val auction = anAuction(startingBid = Money(20_000), bids = listOf(aBid(amount = Money(21_000))))

        val summary = VehicleSummary.from(aVehicle(), auction, T0)

        assertEquals(Money(21_000), summary.price)
    }

    @Test
    fun `FIND-10 price falls back to the starting bid`() {
        val summary = VehicleSummary.from(aVehicle(), anAuction(startingBid = Money(20_500)), T0)

        assertEquals(Money(20_500), summary.price)
    }

    @Test
    fun `FIND-10 summary carries status, start and end time from the auction`() {
        val auction = anAuction()

        val summary = VehicleSummary.from(aVehicle(), auction, T0)

        assertEquals(AuctionStatus.Live, summary.status)
        assertEquals(auction.schedule.startsAt, summary.startsAt)
        assertEquals(auction.schedule.endsAt, summary.endsAt)
    }

    @Test
    fun `FIND-10 bid count includes seeded and placed bids`() {
        val auction = anAuction(seedBidCount = 3, bids = listOf(aBid(bidder = BuyerId("buyer-1"))))

        val summary = VehicleSummary.from(aVehicle(), auction, T0)

        assertEquals(4, summary.bidCount)
        assertTrue(summary.hasBids)
    }

    @Test
    fun `FIND-10 no bids means hasBids is false`() {
        assertFalse(aSummary(bidCount = 0).hasBids)
    }

    @Test
    fun `FIND-12 salvage and rebuilt titles have a warning`() {
        assertTrue(aSummary(aVehicle(titleStatus = TitleStatus.Salvage)).hasTitleWarning)
        assertTrue(aSummary(aVehicle(titleStatus = TitleStatus.Rebuilt)).hasTitleWarning)
        assertFalse(aSummary(aVehicle(titleStatus = TitleStatus.Clean)).hasTitleWarning)
    }

    @Test
    fun `FIND-12 damage notes set has damage`() {
        assertTrue(aSummary(aVehicle(damageNotes = listOf("Scratch on rear bumper"))).hasDamage)
    }

    @Test
    fun `PARSE-05 empty damage notes mean no damage`() {
        assertFalse(aSummary(aVehicle(damageNotes = emptyList())).hasDamage)
    }
}
