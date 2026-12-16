package com.openlane.theblock.app.bids.presentation

import app.cash.turbine.test
import com.openlane.theblock.app.bids.domain.ObserveMyBids
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.builders.OtherBuyer
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.aBid
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.Auction
import com.openlane.theblock.core.domain.auction.AuctionSchedule
import com.openlane.theblock.core.presentation.BuyerStanding
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeSessionRepository
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.rules.MainDispatcherRule
import java.time.Duration
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BidsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val winning = VehicleId("winning")
    private val outbid = VehicleId("outbid")
    private val won = VehicleId("won")
    private val lost = VehicleId("lost")
    private val purchased = VehicleId("purchased")

    private val auctions = FakeAuctionRepository(
        live(winning, endsIn = Duration.ofHours(5), TheBuyer to 21_000, bidAgo = Duration.ofMinutes(40)),
        live(outbid, endsIn = Duration.ofHours(2), TheBuyer to 12_000, OtherBuyer to 12_500, bidAgo = Duration.ofMinutes(10)),
        ended(won, endedAgo = Duration.ofHours(3), TheBuyer to 10_000),
        ended(lost, endedAgo = Duration.ofHours(1), TheBuyer to 11_000, OtherBuyer to 11_500),
        ended(purchased, endedAgo = Duration.ofHours(2), TheBuyer to 33_500, boughtNow = true),
        live(VehicleId("not-mine"), endsIn = Duration.ofHours(1), OtherBuyer to 9_000),
    )

    private val viewModel = BidsViewModel(
        observeMyBids = ObserveMyBids(
            FakeVehicleRepository(
                *listOf(winning, outbid, won, lost, purchased).map { aVehicle(id = it) }.toTypedArray(),
            ),
            auctions,
        ),
        observeCurrentBuyer = ObserveCurrentBuyer(FakeSessionRepository(Buyer(TheBuyer, "Josh"))),
        clock = FakeClock(T0),
    )

    @Test
    fun `VM-BIDS-01 active tab lists live bids, ending soonest first`() = runTest {
        viewModel.bids.test {
            val bids = awaitItem() ?: awaitItem()
            assertEquals(listOf(outbid, winning), bids!!.ids())
            assertEquals(listOf(BuyerStanding.Outbid, BuyerStanding.Winning), bids.map { it.standing })
        }
    }

    @Test
    fun `VM-BIDS-02 ended tab lists closed bids, most recently ended first`() = runTest {
        viewModel.onTabSelect(BidsTab.Ended)

        viewModel.bids.test {
            val bids = awaitItem() ?: awaitItem()
            assertEquals(listOf(lost, purchased, won), bids!!.ids())
            assertTrue(bids.single { it.bid.vehicle.id == purchased }.isPurchased)
        }
    }

    @Test
    fun `VM-BIDS-03 stats count each tab and standing`() = runTest {
        viewModel.stats.test {
            var stats = awaitItem()
            if (stats == BidStats()) stats = awaitItem()
            assertEquals(BidStats(active = 2, ended = 3, winning = 1, outbid = 1, won = 2, lost = 1), stats)
        }
    }

    @Test
    fun `VM-BIDS-04 sort options reorder the list`() = runTest {
        viewModel.bids.test {
            assertEquals(listOf(outbid, winning), (awaitItem() ?: awaitItem())!!.ids())

            viewModel.onSortSelect(BidSort.HighestBid)
            assertEquals(listOf(winning, outbid), awaitItem()!!.ids())

            viewModel.onSortSelect(BidSort.MostRecent)
            assertEquals(listOf(outbid, winning), awaitItem()!!.ids())
        }
    }

    @Test
    fun `VM-BIDS-05 a rival bid turns winning into outbid`() = runTest {
        viewModel.bids.test {
            val before = (awaitItem() ?: awaitItem())!!.single { it.bid.vehicle.id == winning }
            assertEquals(BuyerStanding.Winning, before.standing)

            auctions.put(
                live(winning, endsIn = Duration.ofHours(5), TheBuyer to 21_000, OtherBuyer to 21_250, bidAgo = Duration.ofMinutes(40)),
            )

            val after = awaitItem()!!.single { it.bid.vehicle.id == winning }
            assertEquals(BuyerStanding.Outbid, after.standing)
            assertEquals(Money(21_000), after.bid.myBid)
        }
    }

    @Test
    fun `VM-BIDS-06 status chips filter the tab and reset on tab switch`() = runTest {
        viewModel.bids.test {
            assertEquals(listOf(outbid, winning), (awaitItem() ?: awaitItem())!!.ids())

            viewModel.onFilterSelect(BidFilter.Outbid)
            assertEquals(listOf(outbid), awaitItem()!!.ids())

            viewModel.onTabSelect(BidsTab.Ended)
            assertEquals(BidFilter.All, viewModel.filter.value)
            assertEquals(listOf(lost, purchased, won), expectMostRecentItem()!!.ids())

            viewModel.onFilterSelect(BidFilter.Won)
            assertEquals(listOf(purchased, won), awaitItem()!!.ids())

            viewModel.onFilterSelect(BidFilter.Lost)
            assertEquals(listOf(lost), awaitItem()!!.ids())
        }
    }

    private fun List<BidItem>.ids() = map { it.bid.vehicle.id }

    private fun live(
        id: VehicleId,
        endsIn: Duration,
        vararg bids: Pair<BuyerId, Long>,
        bidAgo: Duration = Duration.ofMinutes(1),
    ): Auction = anAuction(
        vehicleId = id,
        schedule = AuctionSchedule(T0 + endsIn - AuctionSchedule.Length, T0 + endsIn),
        startingBid = Money(1_000),
        bids = bids.map { (bidder, amount) -> aBid(bidder = bidder, amount = Money(amount), placedAt = T0 - bidAgo) },
    )

    private fun ended(
        id: VehicleId,
        endedAgo: Duration,
        vararg bids: Pair<BuyerId, Long>,
        boughtNow: Boolean = false,
    ): Auction {
        val endsAt = T0 - endedAgo
        return anAuction(
            vehicleId = id,
            schedule = AuctionSchedule(endsAt - AuctionSchedule.Length, endsAt),
            startingBid = Money(1_000),
            buyNow = if (boughtNow) Money(33_500) else null,
            bids = bids.map { (bidder, amount) ->
                aBid(bidder = bidder, amount = Money(amount), placedAt = endsAt - Duration.ofMinutes(5))
            },
            boughtNow = boughtNow,
        )
    }
}
