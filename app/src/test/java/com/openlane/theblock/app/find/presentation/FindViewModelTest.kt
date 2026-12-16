package com.openlane.theblock.app.find.presentation

import app.cash.turbine.ReceiveTurbine
import app.cash.turbine.test
import com.openlane.theblock.app.find.domain.BodyStyle
import com.openlane.theblock.app.find.domain.CatalogStatus
import com.openlane.theblock.app.find.domain.MakeModel
import com.openlane.theblock.app.find.domain.ObserveCatalogStatus
import com.openlane.theblock.app.find.domain.ObserveFilterOptions
import com.openlane.theblock.app.find.domain.RefreshVehicles
import com.openlane.theblock.app.find.domain.SearchVehicles
import com.openlane.theblock.app.find.domain.VehicleSort
import com.openlane.theblock.app.find.domain.VehicleSummary
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.track.domain.ObserveWatchlist
import com.openlane.theblock.app.track.domain.ToggleWatch
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.builders.anAuction
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.fakes.FakeAuctionRepository
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.fakes.FakeSessionRepository
import com.openlane.theblock.fakes.FakeVehicleRepository
import com.openlane.theblock.fakes.FakeWatchlistRepository
import com.openlane.theblock.rules.MainDispatcherRule
import java.io.IOException
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class FindViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val mazdaId = VehicleId("mazda")
    private val teslaId = VehicleId("tesla")

    private val vehicles = FakeVehicleRepository(
        aVehicle(id = mazdaId, make = "Mazda", model = "CX-5", lot = "A-0001"),
        aVehicle(id = teslaId, make = "Tesla", model = "Model 3", bodyStyle = BodyStyle.Sedan, lot = "A-0002", vin = "5YJ3E1EA7KF300001"),
    )
    private val auctions = FakeAuctionRepository(
        anAuction(vehicleId = mazdaId, lot = "A-0001"),
        anAuction(vehicleId = teslaId, lot = "A-0002"),
    )
    private val watchlists = FakeWatchlistRepository()

    private val viewModel = findViewModel(vehicles)

    private fun findViewModel(repo: FakeVehicleRepository): FindViewModel {
        val search = SearchVehicles(repo, auctions, FakeClock(T0))
        return FindViewModel(
            searchVehicles = search,
            observeFilterOptions = ObserveFilterOptions(search),
            observeWatchlist = ObserveWatchlist(watchlists),
            observeCatalogStatus = ObserveCatalogStatus(repo),
            observeCurrentBuyer = ObserveCurrentBuyer(FakeSessionRepository(Buyer(TheBuyer, "Josh"))),
            toggleWatch = ToggleWatch(watchlists, repo, FakeClock(T0)),
            refreshVehicles = RefreshVehicles(repo),
            clock = FakeClock(T0),
        )
    }

    private suspend fun ReceiveTurbine<List<VehicleSummary>?>.awaitIds(): List<String> =
        (awaitItem() ?: awaitItem())!!.map { it.vehicle.id.value }

    @Test
    fun `VM-FIND-01 vehicles start loading then hold the search results`() = runTest {
        assertNull(viewModel.vehicles.value)

        viewModel.vehicles.test {
            assertEquals(setOf("mazda", "tesla"), awaitIds().toSet())
        }
    }

    @Test
    fun `VM-FIND-02 query text filters the vehicles`() = runTest {
        viewModel.vehicles.test {
            awaitIds()

            viewModel.onQueryChange("tesla")

            assertEquals(listOf("tesla"), awaitIds())
            assertEquals("tesla", viewModel.query.value.text)
        }
    }

    @Test
    fun `VM-FIND-03 rapid typing settles on the latest query`() = runTest {
        viewModel.vehicles.test {
            awaitIds()

            viewModel.onQueryChange("t")
            viewModel.onQueryChange("te")
            viewModel.onQueryChange("mazda")

            assertEquals(listOf("mazda"), expectMostRecentItem()!!.map { it.vehicle.id.value })
            assertEquals("mazda", viewModel.query.value.text)
        }
    }

    @Test
    fun `VM-FIND-04 toggling a filter updates the query and the vehicles`() = runTest {
        viewModel.vehicles.test {
            awaitIds()

            viewModel.onMakeToggle("Mazda")
            assertEquals(listOf("mazda"), awaitIds())

            viewModel.onMakeToggle("Mazda")
            assertEquals(setOf("mazda", "tesla"), awaitIds().toSet())
        }
    }

    @Test
    fun `VM-FIND-05 reset clears filters but keeps text and sort`() = runTest {
        viewModel.onQueryChange("mazda")
        viewModel.onSortSelected(VehicleSort.PriceLowToHigh)
        viewModel.onBodyStyleToggle(BodyStyle.Sedan)
        viewModel.onKmRangeChange(0, 50_000)

        viewModel.onResetFilters()

        val query = viewModel.query.value
        assertEquals("mazda", query.text)
        assertEquals(VehicleSort.PriceLowToHigh, query.sort)
        assertEquals(0, query.activeFilterCount)
    }

    @Test
    fun `VM-FIND-05 resetting a group clears only that group`() = runTest {
        viewModel.onMakeToggle("Mazda")
        viewModel.onBodyStyleToggle(BodyStyle.Suv)

        viewModel.onResetFilters(FilterGroup.MakeModel)

        assertEquals(emptySet<String>(), viewModel.query.value.makes)
        assertEquals(setOf(BodyStyle.Suv), viewModel.query.value.bodyStyles)
        assertEquals(1, viewModel.query.value.activeFilterCount)
    }

    @Test
    fun `unselecting a make drops its picked models`() = runTest {
        viewModel.onMakeToggle("Mazda")
        viewModel.onModelToggle(MakeModel("Mazda", "CX-5"))

        viewModel.onMakeToggle("Mazda")

        assertEquals(emptySet<MakeModel>(), viewModel.query.value.models)
        assertEquals(0, viewModel.query.value.activeFilterCount)
    }

    @Test
    fun `VM-TRACK-01 toggling watch adds and removes the vehicle`() = runTest {
        viewModel.watchedIds.test {
            assertEquals(emptySet<VehicleId>(), awaitItem())

            viewModel.onWatchToggle(teslaId)
            assertEquals(setOf(teslaId), awaitItem())

            viewModel.onWatchToggle(teslaId)
            assertEquals(emptySet<VehicleId>(), awaitItem())
        }
    }

    @Test
    fun `VM-FIND-06 a failed load with nothing cached shows the error until a retry succeeds`() = runTest {
        val empty = FakeVehicleRepository().apply {
            refreshResult = Result.failure(IOException())
            refresh()
        }
        val viewModel = findViewModel(empty)

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.catalogStatus.collect() }
        assertEquals(CatalogStatus.Failed, viewModel.catalogStatus.value)

        empty.refreshResult = Result.success(Unit)
        viewModel.onRetry()
        assertEquals(CatalogStatus.Ready, viewModel.catalogStatus.value)
    }

    @Test
    fun `VM-FIND-06 cached cars hide a failed refresh`() = runTest {
        vehicles.refreshResult = Result.failure(IOException())
        vehicles.refresh()

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.catalogStatus.collect() }
        assertEquals(CatalogStatus.Ready, viewModel.catalogStatus.value)
    }

    @Test
    fun `VM-TRACK-06 adding to the watchlist flags a message but removing does not`() = runTest {
        viewModel.onWatchToggle(teslaId)
        assertEquals(true, viewModel.watchAdded.value)

        viewModel.onWatchAddedShown()
        viewModel.onWatchToggle(teslaId)
        assertEquals(false, viewModel.watchAdded.value)
    }
}
