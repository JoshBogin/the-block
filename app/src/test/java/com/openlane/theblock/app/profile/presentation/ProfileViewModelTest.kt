package com.openlane.theblock.app.profile.presentation

import app.cash.turbine.test
import com.openlane.theblock.app.bids.domain.ObserveMyBids
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.login.domain.SignOut
import com.openlane.theblock.app.profile.domain.ObserveThemeMode
import com.openlane.theblock.app.profile.domain.SetThemeMode
import com.openlane.theblock.app.profile.domain.ThemeMode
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
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeSessionRepository
import com.openlane.theblock.fakes.FakeSettingsRepository
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.rules.MainDispatcherRule
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class ProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val live = VehicleId("live")
    private val won = VehicleId("won")
    private val lost = VehicleId("lost")
    private val boughtNow = VehicleId("bought-now")

    private val buyer = Buyer(TheBuyer, "Josh")
    private val session = FakeSessionRepository(buyer)
    private val settings = FakeSettingsRepository()
    private val viewModel = ProfileViewModel(
        observeCurrentBuyer = ObserveCurrentBuyer(session),
        observeMyBids = ObserveMyBids(
            FakeVehicleRepository(*listOf(live, won, lost, boughtNow).map { aVehicle(id = it) }.toTypedArray()),
            FakeAuctionRepository(
                auction(live, endsAt = T0 + Duration.ofHours(2), TheBuyer to 12_000),
                auction(won, endsAt = T0 - Duration.ofHours(3), TheBuyer to 10_000),
                auction(lost, endsAt = T0 - Duration.ofHours(1), TheBuyer to 11_000, OtherBuyer to 11_500),
                auction(boughtNow, endsAt = T0 - Duration.ofHours(2), TheBuyer to 33_500, boughtNow = true),
            ),
        ),
        clock = FakeClock(T0),
        observeThemeMode = ObserveThemeMode(settings),
        setThemeMode = SetThemeMode(settings),
        signOut = SignOut(session),
    )

    @Test
    fun `VM-PROFILE-01 shows the signed-in buyer`() = runTest {
        viewModel.buyer.test {
            assertEquals(buyer, awaitItem() ?: awaitItem())
        }
    }

    @Test
    fun `VM-PROFILE-02 sign out clears the session`() = runTest {
        viewModel.buyer.test {
            assertEquals(buyer, awaitItem() ?: awaitItem())

            viewModel.onSignOut()

            assertNull(awaitItem())
        }
        assertNull(session.current())
    }

    @Test
    fun `VM-PROFILE-03 purchases list won lots, newest first`() = runTest {
        viewModel.purchases.test {
            val purchases = awaitItem().ifEmpty { awaitItem() }
            assertEquals(listOf(boughtNow, won), purchases.map { it.bid.vehicle.id })
            assertEquals(listOf(true, false), purchases.map { it.boughtNow })
        }
    }

    @Test
    fun `VM-PROFILE-04 stats count purchases, cars bid on and spend`() = runTest {
        viewModel.stats.test {
            var stats = awaitItem()
            if (stats == ProfileStats()) stats = awaitItem()
            assertEquals(ProfileStats(carsBought = 2, carsBidOn = 3, totalSpent = Money(43_500)), stats)
        }
    }

    @Test
    fun `VM-PROFILE-05 selecting a theme saves it`() = runTest {
        viewModel.themeMode.test {
            assertEquals(ThemeMode.System, awaitItem())

            viewModel.onThemeSelect(ThemeMode.Dark)

            assertEquals(ThemeMode.Dark, awaitItem())
        }
    }

    private fun auction(
        id: VehicleId,
        endsAt: Instant,
        vararg bids: Pair<BuyerId, Long>,
        boughtNow: Boolean = false,
    ): Auction = anAuction(
        vehicleId = id,
        schedule = AuctionSchedule(endsAt - AuctionSchedule.Length, endsAt),
        startingBid = Money(1_000),
        buyNow = if (boughtNow) Money(33_500) else null,
        bids = bids.map { (bidder, amount) -> aBid(bidder = bidder, amount = Money(amount), placedAt = endsAt - Duration.ofMinutes(5)) },
        boughtNow = boughtNow,
    )

    @Test
    fun `a failed theme save shows a message until it is handled`() = runTest {
        settings.failWrites = true

        viewModel.onThemeSelect(ThemeMode.Dark)

        assertEquals(ProfileMessage.ThemeNotSaved, viewModel.message.value)
        viewModel.onMessageShown()
        assertNull(viewModel.message.value)
    }

    @Test
    fun `a failed sign out keeps the buyer and shows a message`() = runTest {
        session.failWrites = true

        viewModel.onSignOut()

        assertEquals(ProfileMessage.SignOutFailed, viewModel.message.value)
        assertEquals(buyer, session.current())
    }
}
