package com.openlane.theblock.core.data.auction

import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.data.remote.VehicleDto
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import com.openlane.theblock.core.domain.auction.Milestone
import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuctionMappersTest {

    private val dto = VehicleDto(
        id = "vehicle-a",
        lot = "A-0001",
        startingBid = 20_500,
        reservePrice = 29_000,
        buyNowPrice = 35_000,
        currentBid = 21_000,
        bidCount = 11,
    )

    @Test
    fun `SEED-01 a started lot keeps its seeded bid and count`() {
        val startsAt = T0 - Duration.ofHours(2)

        val auction = dto.toAuctionOrNull(startsAt, T0)!!

        assertEquals(VehicleA, auction.vehicleId)
        assertEquals(AuctionSchedule.startingAt(startsAt), auction.schedule)
        assertEquals(Money(20_500), auction.startingBid)
        assertEquals(Money(35_000), auction.buyNow)
        assertEquals(Money(21_000), auction.currentBid)
        assertEquals(BuyerId.SeedBidders, auction.highBidder)
        assertEquals(11, auction.bidCount)
        assertEquals(startsAt, auction.bids.single().placedAt)
    }

    @Test
    fun `SEED-02 an upcoming lot drops its seeded bids`() {
        val auction = dto.toAuctionOrNull(T0 + Duration.ofHours(1), T0)!!

        assertTrue(auction.bids.isEmpty())
        assertEquals(0, auction.bidCount)
        assertEquals(Money(20_500), auction.minimumNextBid)
    }

    @Test
    fun `SEED-03 a lot with no current bid starts with no bids`() {
        val auction = dto.copy(currentBid = null, bidCount = 0).toAuctionOrNull(T0 - Duration.ofHours(2), T0)!!

        assertTrue(auction.bids.isEmpty())
        assertNull(auction.highBidder)
    }

    @Test
    fun `SEED-04 a record without id, lot or starting bid is skipped`() {
        assertNull(dto.copy(id = null).toAuctionOrNull(T0, T0))
        assertNull(dto.copy(lot = null).toAuctionOrNull(T0, T0))
        assertNull(dto.copy(startingBid = null).toAuctionOrNull(T0, T0))
    }

    @Test
    fun `REPO-AUC-01 auction survives the entity round trip`() {
        val auction = anAuction(
            reserve = Money(25_000),
            buyNow = Money(30_000),
            bids = listOf(aBid(amount = Money(21_000)), aBid(bidder = TheBuyer, amount = Money(21_250), placedAt = T0)),
            seedBidCount = 11,
            milestones = setOf(Milestone.Started, Milestone.EndingSoon),
            schedule = AuctionSchedule(T0 - Duration.ofHours(1), T0 + Duration.ofHours(1), lastExtendedAt = T0),
        )

        val restored = AuctionWithBids(auction.toEntity(), auction.bids.map { it.toEntity(auction.vehicleId) }).toDomain()

        assertEquals(auction.schedule, restored.schedule)
        assertEquals(auction.bids, restored.bids)
        assertEquals(auction.milestones, restored.milestones)
        assertEquals(Money(25_000), restored.reserve)
        assertEquals(auction.buyNow, restored.buyNow)
        assertEquals(auction.bidCount, restored.bidCount)
        assertEquals(auction.boughtNow, restored.boughtNow)
    }

    @Test
    fun `REPO-AUC-02 bids are restored in the order they were placed`() {
        val first = aBid(amount = Money(21_000), placedAt = T0)
        val second = aBid(bidder = TheBuyer, amount = Money(21_250), placedAt = T0 + Duration.ofSeconds(1))
        val auction = anAuction(bids = listOf(first, second))

        val restored = AuctionWithBids(auction.toEntity(), listOf(second, first).map { it.toEntity(auction.vehicleId) }).toDomain()

        assertEquals(listOf(first, second), restored.bids)
    }

    @Test
    fun `REPO-AUC-02 bids placed in the same millisecond are ordered by amount`() {
        val lower = aBid(amount = Money(21_000), placedAt = T0)
        val higher = aBid(bidder = TheBuyer, amount = Money(21_250), placedAt = T0)
        val auction = anAuction(bids = listOf(lower, higher))

        val restored = AuctionWithBids(auction.toEntity(), listOf(higher, lower).map { it.toEntity(auction.vehicleId) }).toDomain()

        assertEquals(TheBuyer, restored.highBidder)
    }
}
