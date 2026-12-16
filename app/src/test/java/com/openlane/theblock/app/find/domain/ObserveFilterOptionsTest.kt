package com.openlane.theblock.app.find.domain

import app.cash.turbine.test
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeVehicleRepository
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ObserveFilterOptionsTest {

    private val live = VehicleId("live")
    private val sold = VehicleId("sold")
    private val ended = AuctionSchedule(T0 - Duration.ofDays(2), T0 - Duration.ofDays(1))

    private val vehicles = FakeVehicleRepository(
        aVehicle(id = live, make = "Mazda", lot = "A-0001"),
        aVehicle(id = sold, make = "Ford", lot = "A-0002"),
    )
    private val auctions = FakeAuctionRepository(
        anAuction(vehicleId = live),
        anAuction(vehicleId = sold, schedule = ended, bids = listOf(aBid(amount = Money(21_000)))),
    )
    private val observe = ObserveFilterOptions(SearchVehicles(vehicles, auctions, FakeClock(T0)))

    @Test
    fun `FIND-16 sold lots are left out of the options`() = runTest {
        observe(VehicleQuery()).test {
            assertEquals(listOf(FilterOption("Mazda", 1)), awaitItem().makes)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
