package com.openlane.theblock.core.domain.auction

import com.openlane.theblock.builders.OtherBuyer
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.accepted
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.builders.rejected
import com.openlane.theblock.builders.withBid
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuctionTest {

    private val seeded = anAuction(bids = listOf(aBid(amount = Money(21_000))), seedBidCount = 11)

    @Test
    fun `BID-01 first bid at starting bid is accepted`() {
        val auction = anAuction(startingBid = Money(20_000))

        val result = auction.placeBid(TheBuyer, Money(20_000), T0).accepted()

        assertEquals(Money(20_000), result.auction.currentBid)
        assertEquals(TheBuyer, result.auction.highBidder)
        val placed = result.events.filterIsInstance<BidPlaced>().single()
        assertEquals(VehicleA, placed.vehicleId)
        assertEquals(TheBuyer, placed.bid.bidder)
        assertEquals(Money(20_000), placed.bid.amount)
        assertEquals(T0, placed.bid.placedAt)
    }

    @Test
    fun `BID-02 first bid below starting bid is rejected`() {
        val auction = anAuction(startingBid = Money(20_000))

        val result = auction.placeBid(TheBuyer, Money(19_999), T0).rejected()

        assertEquals(Rejection.BelowMinimum(Money(20_000)), result.reason)
        assertNull(auction.currentBid)
        assertTrue(auction.bids.isEmpty())
    }

    @Test
    fun `BID-03 next bid at minimum is accepted`() {
        val result = seeded.placeBid(TheBuyer, Money(21_250), T0).accepted()

        assertEquals(Money(21_250), result.auction.currentBid)
        assertEquals(TheBuyer, result.auction.highBidder)
    }

    @Test
    fun `BID-04 next bid below minimum is rejected with the minimum`() {
        val result = seeded.placeBid(TheBuyer, Money(21_249), T0).rejected()

        assertEquals(Rejection.BelowMinimum(Money(21_250)), result.reason)
        assertEquals(Money(21_000), seeded.currentBid)
    }

    @Test
    fun `BID-05 minimum next bid is starting bid when there are no bids`() {
        assertEquals(Money(20_000), anAuction(startingBid = Money(20_000)).minimumNextBid)
    }

    @Test
    fun `BID-05 minimum next bid is current bid plus increment`() {
        assertEquals(Money(21_250), seeded.minimumNextBid)
    }

    @Test
    fun `BID-05a minimum next bid follows the increment tiers`() {
        val expected = mapOf(
            9_999L to 10_099L,
            10_000L to 10_250L,
            29_999L to 30_249L,
            30_000L to 30_500L,
        )

        expected.forEach { (current, minimum) ->
            val auction = anAuction(startingBid = Money(1_000), bids = listOf(aBid(amount = Money(current))))
            assertEquals("current $current", Money(minimum), auction.minimumNextBid)
        }
    }

    @Test
    fun `BID-06 bid on an upcoming auction is rejected`() {
        val auction = anAuction()
        val beforeStart = auction.schedule.startsAt - Duration.ofSeconds(1)

        val result = auction.placeBid(TheBuyer, Money(20_000), beforeStart).rejected()

        assertEquals(Rejection.NotLive, result.reason)
    }

    @Test
    fun `BID-06 bid on an ended auction is rejected`() {
        val auction = anAuction()
        val afterEnd = auction.schedule.endsAt + Duration.ofSeconds(1)

        val result = auction.placeBid(TheBuyer, Money(20_000), afterEnd).rejected()

        assertEquals(Rejection.NotLive, result.reason)
    }

    @Test
    fun `BID-07 bid exactly at endsAt is rejected`() {
        val auction = anAuction()

        val result = auction.placeBid(TheBuyer, Money(20_000), auction.schedule.endsAt).rejected()

        assertEquals(Rejection.NotLive, result.reason)
    }

    @Test
    fun `BID-08 high bidder cannot bid again`() {
        val auction = anAuction(bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000))))

        val result = auction.placeBid(TheBuyer, Money(21_250), T0).rejected()

        assertEquals(Rejection.AlreadyHighBidder, result.reason)
    }

    @Test
    fun `BID-09 seeded bids start with an anonymous high bidder`() {
        assertEquals(Money(21_000), seeded.currentBid)
        assertEquals(BuyerId.SeedBidders, seeded.highBidder)
        assertEquals(11, seeded.bidCount)
    }

    @Test
    fun `BID-09 outbidding seed bidders raises no Outbid`() {
        val result = seeded.placeBid(TheBuyer, Money(21_250), T0).accepted()

        assertEquals(12, result.auction.bidCount)
        assertTrue(result.events.none { it is Outbid })
    }

    @Test
    fun `BID-10 bid history is append-only and ordered by placedAt`() {
        val start = anAuction(startingBid = Money(20_000))

        val first = start.withBid(TheBuyer, Money(20_000), T0)
        val second = first.withBid(OtherBuyer, Money(20_250), T0 + Duration.ofMinutes(1))
        val third = second.withBid(TheBuyer, Money(20_500), T0 + Duration.ofMinutes(2))

        assertEquals(listOf(20_000L, 20_250L, 20_500L), third.bids.map { it.amount.dollars })
        assertEquals(third.bids.sortedBy { it.placedAt }, third.bids)
        assertEquals(first.bids, third.bids.take(1))
        assertEquals(second.bids, third.bids.take(2))
        assertTrue(start.bids.isEmpty())
    }

    @Test
    fun `BID-11 zero bid is rejected as below minimum`() {
        val auction = anAuction(startingBid = Money(20_000))

        val result = auction.placeBid(TheBuyer, Money.Zero, T0).rejected()

        assertEquals(Rejection.BelowMinimum(Money(20_000)), result.reason)
        assertTrue(auction.bids.isEmpty())
    }

    @Test
    fun `BID-12 reserve amount has no public getter`() {
        val getters = Auction::class.java.methods.map { it.name }

        assertFalse(getters.contains("getReserve"))
        assertTrue(getters.contains("getReserveMet"))
    }

    @Test
    fun `BID-13 crossing the reserve raises ReserveMet once`() {
        val auction = anAuction(startingBid = Money(20_000), reserve = Money(20_250))

        val below = auction.placeBid(TheBuyer, Money(20_000), T0).accepted()
        val crossing = below.auction.placeBid(OtherBuyer, Money(20_250), T0).accepted()
        val after = crossing.auction.placeBid(TheBuyer, Money(20_500), T0).accepted()

        assertFalse(below.auction.reserveMet)
        assertTrue(below.events.none { it is ReserveMet })
        assertTrue(crossing.auction.reserveMet)
        assertEquals(listOf(ReserveMet(VehicleA)), crossing.events.filterIsInstance<ReserveMet>())
        assertTrue(after.events.none { it is ReserveMet })
    }

    @Test
    fun `BID-14 no reserve is met from the first bid`() {
        val result = anAuction(reserve = null).placeBid(TheBuyer, Money(20_000), T0).accepted()

        assertTrue(result.auction.reserveMet)
    }

    @Test
    fun `BID-14 no reserve and no bids is not met`() {
        assertFalse(anAuction(reserve = null).reserveMet)
    }

    @Test
    fun `OUT-01 rival bid outbids the buyer and raises Outbid`() {
        val auction = anAuction(bids = listOf(aBid(bidder = TheBuyer, amount = Money(21_000))))

        val result = auction.placeBid(BuyerId.Rival, Money(21_250), T0).accepted()

        assertEquals(BuyerId.Rival, result.auction.highBidder)
        val newBid = result.auction.bids.last()
        assertEquals(listOf(Outbid(VehicleA, TheBuyer, newBid.id)), result.events.filterIsInstance<Outbid>())
    }

    @Test
    fun `OUT-07 buyer re-bids after being outbid and leads again`() {
        val outbid = anAuction(
            bids = listOf(
                aBid(bidder = TheBuyer, amount = Money(21_000)),
                aBid(bidder = BuyerId.Rival, amount = Money(21_250)),
            ),
        )

        val result = outbid.placeBid(TheBuyer, outbid.minimumNextBid, T0).accepted()

        assertEquals(TheBuyer, result.auction.highBidder)
        assertEquals(Money(21_500), result.auction.currentBid)
        assertTrue(result.events.none { it is Outbid })
    }

    @Test
    fun `BUY-01 buy now ends the auction and the buyer wins`() {
        val auction = anAuction(buyNow = Money(30_000), bids = listOf(aBid(amount = Money(21_000))))

        val result = auction.buyNow(TheBuyer, T0).accepted()

        assertEquals(AuctionStatus.Ended(AuctionResult.SoldBuyNow), result.auction.statusAt(T0))
        assertEquals(TheBuyer, result.auction.winnerAt(T0))
        assertEquals(Money(30_000), result.auction.currentBid)
        assertEquals(listOf(AuctionWon(VehicleA, TheBuyer, Money(30_000))), result.events)
    }

    @Test
    fun `BUY-01 buy now raises AuctionLost for other real bidders`() {
        val auction = anAuction(buyNow = Money(30_000), bids = listOf(aBid(bidder = OtherBuyer, amount = Money(21_000))))

        val result = auction.buyNow(TheBuyer, T0).accepted()

        assertTrue(result.events.contains(AuctionLost(VehicleA, OtherBuyer)))
    }

    @Test
    fun `BUY-02 buy now without a price is rejected`() {
        val result = anAuction(buyNow = null).buyNow(TheBuyer, T0).rejected()

        assertEquals(Rejection.BuyNowUnavailable, result.reason)
    }

    @Test
    fun `BUY-03 buy now is rejected when current bid reaches the price`() {
        val auction = anAuction(buyNow = Money(25_000), bids = listOf(aBid(amount = Money(25_000))))

        val result = auction.buyNow(TheBuyer, T0).rejected()

        assertEquals(Rejection.BuyNowUnavailable, result.reason)
    }

    @Test
    fun `BUY-04 bid at buy now price is rejected`() {
        val auction = anAuction(startingBid = Money(20_000), buyNow = Money(25_000))

        val result = auction.placeBid(TheBuyer, Money(25_000), T0).rejected()

        assertEquals(Rejection.AtOrAboveBuyNow(Money(25_000)), result.reason)
        assertTrue(auction.bids.isEmpty())
    }

    @Test
    fun `BUY-04 bid above buy now price is rejected`() {
        val auction = anAuction(startingBid = Money(20_000), buyNow = Money(25_000))

        val result = auction.placeBid(TheBuyer, Money(25_001), T0).rejected()

        assertEquals(Rejection.AtOrAboveBuyNow(Money(25_000)), result.reason)
    }

    @Test
    fun `BUY-06 bid just below buy now is accepted`() {
        val auction = anAuction(startingBid = Money(20_000), buyNow = Money(25_000))

        val result = auction.placeBid(TheBuyer, Money(24_999), T0).accepted()

        assertEquals(Money(24_999), result.auction.currentBid)
    }

    @Test
    fun `BUY-05 buy now on an ended auction is rejected`() {
        val auction = anAuction(buyNow = Money(30_000))

        val result = auction.buyNow(TheBuyer, auction.schedule.endsAt).rejected()

        assertEquals(Rejection.NotLive, result.reason)
    }

    @Test
    fun `BUY-05 bid after buy now is rejected`() {
        val bought = anAuction(buyNow = Money(30_000)).buyNow(TheBuyer, T0).accepted().auction

        val result = bought.placeBid(OtherBuyer, Money(29_000), T0).rejected()

        assertEquals(Rejection.NotLive, result.reason)
    }

    @Test
    fun `EXT-01 bid under 5 minutes left adds a minute`() {
        val auction = endingIn(Duration.ofMinutes(4).plusSeconds(30))

        val result = auction.placeBid(TheBuyer, Money(21_250), T0).accepted()

        assertEquals(T0 + Duration.ofSeconds(330), result.auction.schedule.endsAt)
        assertEquals(T0, result.auction.schedule.lastExtendedAt)
    }

    @Test
    fun `EXT-02 bid with 5 minutes or more left keeps the end time`() {
        val auction = endingIn(Duration.ofMinutes(5))

        val result = auction.placeBid(TheBuyer, Money(21_250), T0).accepted()

        assertEquals(auction.schedule, result.auction.schedule)
        assertFalse(result.auction.schedule.isExtended)
    }

    @Test
    fun `EXT-03 a bid after an extension past 5 minutes doesn't extend again`() {
        val extended = endingIn(Duration.ofMinutes(4).plusSeconds(30)).placeBid(TheBuyer, Money(21_250), T0).accepted().auction
        val later = T0 + Duration.ofSeconds(1)

        val result = extended.placeBid(OtherBuyer, Money(21_500), later).accepted()

        assertEquals(extended.schedule.endsAt, result.auction.schedule.endsAt)
        assertEquals(T0, result.auction.schedule.lastExtendedAt)
    }

    @Test
    fun `EXT-04 rejected bid doesn't extend`() {
        val auction = endingIn(Duration.ofMinutes(1))

        auction.placeBid(TheBuyer, Money(1), T0).rejected()

        assertFalse(auction.schedule.isExtended)
    }

    @Test
    fun `EXT-05 buy now doesn't extend`() {
        val auction = endingIn(Duration.ofMinutes(1), buyNow = Money(30_000))

        val result = auction.buyNow(TheBuyer, T0).accepted()

        assertEquals(auction.schedule.endsAt, result.auction.schedule.endsAt)
    }

    private fun endingIn(left: Duration, buyNow: Money? = null) = anAuction(
        schedule = AuctionSchedule(T0 - Duration.ofHours(1), T0 + left),
        buyNow = buyNow,
        bids = listOf(aBid(amount = Money(21_000))),
    )
}
