package com.openlane.theblock.app.find.domain

import app.cash.turbine.test
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.AuctionResult
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import com.openlane.theblock.core.domain.auction.AuctionStatus
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeVehicleRepository
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchVehiclesTest {

    private val ended = AuctionSchedule(T0 - Duration.ofDays(2), T0 - Duration.ofDays(1))

    private val live = VehicleId("live")
    private val sold = VehicleId("sold")
    private val boughtNow = VehicleId("bought-now")
    private val reserveNotMet = VehicleId("reserve-not-met")
    private val noBids = VehicleId("no-bids")

    private val vehicles = FakeVehicleRepository(
        aVehicle(id = live, lot = "A-0001"),
        aVehicle(id = sold, lot = "A-0002"),
        aVehicle(id = boughtNow, lot = "A-0003"),
        aVehicle(id = reserveNotMet, lot = "A-0004"),
        aVehicle(id = noBids, lot = "A-0005"),
    )
    private val auctions = FakeAuctionRepository(
        anAuction(vehicleId = live),
        anAuction(vehicleId = sold, schedule = ended, bids = listOf(aBid(amount = Money(21_000)))),
        anAuction(
            vehicleId = boughtNow,
            buyNow = Money(30_000),
            bids = listOf(aBid(bidder = TheBuyer, amount = Money(30_000))),
            boughtNow = true,
        ),
        anAuction(vehicleId = reserveNotMet, schedule = ended, reserve = Money(50_000), bids = listOf(aBid(amount = Money(21_000)))),
        anAuction(vehicleId = noBids, schedule = ended),
    )
    private val search = SearchVehicles(vehicles, auctions, FakeClock(T0))

    @Test
    fun `FIND-13 sold lots are hidden`() = runTest {
        search(VehicleQuery()).test {
            val ids = awaitItem().map { it.vehicle.id }
            assertEquals(false, sold in ids)
            assertEquals(false, boughtNow in ids)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `FIND-14 unsold ended lots stay visible with an ended status`() = runTest {
        search(VehicleQuery()).test {
            val byId = awaitItem().associateBy { it.vehicle.id }
            assertEquals(setOf(live, reserveNotMet, noBids), byId.keys)
            assertEquals(AuctionStatus.Ended(AuctionResult.ReserveNotMet), byId.getValue(reserveNotMet).status)
            assertEquals(AuctionStatus.Ended(AuctionResult.NoBids), byId.getValue(noBids).status)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `FIND-07 the query is applied to the visible lots`() = runTest {
        search(VehicleQuery(text = "A-0001")).test {
            assertEquals(listOf(live), awaitItem().map { it.vehicle.id })
            cancelAndIgnoreRemainingEvents()
        }
    }
}
