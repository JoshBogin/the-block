package com.openlane.theblock.core.data.auction

import app.cash.turbine.test
import com.openlane.theblock.builders.OtherBuyer
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.VehicleB
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.data.remote.VehicleDto
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionOutcome
import com.openlane.theblock.core.domain.auction.Rejection
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.testing.inMemoryDatabase
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomAuctionRepositoryTest {

    private val database = inMemoryDatabase()
    private val dao = database.auctionDao()
    private val repository = RoomAuctionRepository(dao)

    @After
    fun tearDown() = database.close()

    private suspend fun insert(vararg auctions: Auction) =
        dao.insertSeed(auctions.map { it.toEntity() }, auctions.flatMap { a -> a.bids.map { it.toEntity(a.vehicleId) } })

    @Test
    fun `REPO-AUC-03 get returns null for an unknown auction`() = runTest {
        assertNull(repository.get(VehicleA))
    }

    @Test
    fun `REPO-AUC-03 update on an unknown auction is rejected as not found`() = runTest {
        val outcome = repository.update(VehicleId("missing")) { error("must not be called") }

        assertEquals(AuctionOutcome.Rejected(Rejection.NotFound), outcome)
    }

    @Test
    fun `REPO-AUC-04 an accepted update saves the new bid`() = runTest {
        insert(anAuction(vehicleId = VehicleA, bids = listOf(aBid(amount = Money(21_000)))))

        repository.update(VehicleA) { it.placeBid(TheBuyer, Money(21_250), T0) }

        val saved = repository.get(VehicleA)!!
        assertEquals(TheBuyer, saved.highBidder)
        assertEquals(Money(21_250), saved.currentBid)
        assertEquals(2, saved.bids.size)
    }

    @Test
    fun `REPO-AUC-04 a rejected update saves nothing`() = runTest {
        insert(anAuction(vehicleId = VehicleA, bids = listOf(aBid(amount = Money(21_000)))))

        val outcome = repository.update(VehicleA) { it.placeBid(TheBuyer, Money(1), T0) }

        assertTrue(outcome is AuctionOutcome.Rejected)
        assertEquals(1, repository.get(VehicleA)!!.bids.size)
    }

    @Test
    fun `REPO-AUC-05 concurrent bids are applied one after the other`() = runTest {
        insert(anAuction(vehicleId = VehicleA, startingBid = Money(20_000)))

        val outcomes = listOf(TheBuyer, OtherBuyer).map { bidder ->
            async { repository.update(VehicleA) { it.placeBid(bidder, it.minimumNextBid, T0) } }
        }.awaitAll()

        assertTrue(outcomes.all { it is AuctionOutcome.Accepted })
        assertEquals(listOf(20_000L, 20_250L), repository.get(VehicleA)!!.bids.map { it.amount.dollars })
    }

    @Test
    fun `REPO-AUC-06 observe emits after each saved change`() = runTest {
        insert(anAuction(vehicleId = VehicleA))

        repository.observe(VehicleA).test {
            assertNull(awaitItem()!!.currentBid)
            repository.update(VehicleA) { it.placeBid(TheBuyer, Money(20_000), T0) }
            assertEquals(Money(20_000), awaitItem()!!.currentBid)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `REPO-AUC-07 observeBidOnBy lists only auctions the buyer bid on`() = runTest {
        insert(
            anAuction(vehicleId = VehicleA, bids = listOf(aBid(bidder = TheBuyer))),
            anAuction(vehicleId = VehicleB, lot = "A-0002", bids = listOf(aBid(bidder = OtherBuyer))),
        )

        repository.observeBidOnBy(TheBuyer).test {
            assertEquals(listOf(VehicleA), awaitItem().map { it.vehicleId })
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `SEED-05 seeding again keeps auctions the buyer has bid on`() = runTest {
        val seeder = AuctionSeeder(dao, FakeClock(T0))
        // Index 1 of 4 lands in the "live, just started" slot of seedStart.
        val feed = (0 until 4).map { VehicleDto(id = "vehicle-$it", lot = "A-000$it", startingBid = 20_000) }
        val live = VehicleId("vehicle-1")
        seeder.seed(feed)
        val bid = repository.update(live) { it.placeBid(TheBuyer, it.minimumNextBid, T0) }
        val before = repository.get(live)!!

        seeder.seed(feed)

        assertTrue(bid is AuctionOutcome.Accepted)
        val after = repository.get(live)!!
        assertEquals(before.schedule, after.schedule)
        assertEquals(before.bids, after.bids)
    }

    @Test
    fun `SEED-06 the seeder stores one auction per valid record`() = runTest {
        val feed = listOf(
            VehicleDto(id = VehicleA.value, lot = "A-0001", startingBid = 20_000),
            VehicleDto(id = VehicleB.value, lot = "A-0002", startingBid = 15_000, currentBid = 16_000, bidCount = 3),
            VehicleDto(id = null, lot = "A-0003", startingBid = 15_000),
        )

        AuctionSeeder(dao, FakeClock(T0)).seed(feed)

        assertEquals(setOf(VehicleA, VehicleB), repository.getAll().map { it.vehicleId }.toSet())
    }
}
