package com.openlane.theblock.app.bids.domain

import app.cash.turbine.test
import com.openlane.theblock.builders.OtherBuyer
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.VehicleA
import com.openlane.theblock.builders.VehicleB
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeVehicleRepository
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveMyBidsTest {

    private val earlier = T0 - Duration.ofMinutes(20)
    private val later = T0 - Duration.ofMinutes(5)

    @Test
    fun `lists only auctions the buyer bid on`() = runTest {
        val observe = ObserveMyBids(
            FakeVehicleRepository(aVehicle(id = VehicleA), aVehicle(id = VehicleB)),
            FakeAuctionRepository(
                anAuction(vehicleId = VehicleA, bids = listOf(aBid(bidder = TheBuyer))),
                anAuction(vehicleId = VehicleB, bids = listOf(aBid(bidder = OtherBuyer))),
            ),
        )

        observe(TheBuyer).test {
            assertEquals(listOf(VehicleA), awaitItem().map { it.vehicle.id })
        }
    }

    @Test
    fun `uses the buyer's highest bid and latest bid time`() = runTest {
        val observe = ObserveMyBids(
            FakeVehicleRepository(aVehicle(id = VehicleA)),
            FakeAuctionRepository(
                anAuction(
                    vehicleId = VehicleA,
                    bids = listOf(
                        aBid(bidder = TheBuyer, amount = Money(20_000), placedAt = earlier),
                        aBid(bidder = OtherBuyer, amount = Money(20_250), placedAt = earlier),
                        aBid(bidder = TheBuyer, amount = Money(20_500), placedAt = later),
                        aBid(bidder = OtherBuyer, amount = Money(20_750), placedAt = later),
                    ),
                ),
            ),
        )

        observe(TheBuyer).test {
            val bid = awaitItem().single()
            assertEquals(Money(20_500), bid.myBid)
            assertEquals(later, bid.lastBidAt)
            assertEquals(Money(20_750), bid.auction.currentBid)
        }
    }

    @Test
    fun `skips auctions without a matching vehicle`() = runTest {
        val observe = ObserveMyBids(
            FakeVehicleRepository(),
            FakeAuctionRepository(anAuction(vehicleId = VehicleA, bids = listOf(aBid(bidder = TheBuyer)))),
        )

        observe(TheBuyer).test {
            assertTrue(awaitItem().isEmpty())
        }
    }

    @Test
    fun `updates when a rival outbids the buyer`() = runTest {
        val auctions = FakeAuctionRepository(
            anAuction(vehicleId = VehicleA, bids = listOf(aBid(bidder = TheBuyer, amount = Money(20_000)))),
        )
        val observe = ObserveMyBids(FakeVehicleRepository(aVehicle(id = VehicleA)), auctions)

        observe(TheBuyer).test {
            assertEquals(Money(20_000), awaitItem().single().auction.currentBid)

            auctions.put(
                anAuction(
                    vehicleId = VehicleA,
                    bids = listOf(aBid(bidder = TheBuyer, amount = Money(20_000)), aBid(bidder = OtherBuyer, amount = Money(20_250))),
                ),
            )

            assertEquals(Money(20_250), awaitItem().single().auction.currentBid)
        }
    }
}
