package com.openlane.theblock.app.detail.domain

import app.cash.turbine.test
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.VehicleB
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeVehicleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ObserveVehicleDetailTest {

    private val observe = ObserveVehicleDetail(
        FakeVehicleRepository(aVehicle(id = VehicleA)),
        FakeAuctionRepository(anAuction(vehicleId = VehicleA)),
    )

    @Test
    fun `combines the vehicle with its auction`() = runTest {
        observe(VehicleA).test {
            val detail = awaitItem()!!
            assertEquals(VehicleA, detail.vehicle.id)
            assertEquals(VehicleA, detail.auction.vehicleId)
        }
    }

    @Test
    fun `emits null for an unknown vehicle`() = runTest {
        observe(VehicleB).test {
            assertNull(awaitItem())
        }
    }
}
