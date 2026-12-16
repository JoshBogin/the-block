package com.openlane.theblock.app.find.domain

import app.cash.turbine.test
import com.openlane.theblock.builders.aVehicle
import com.openlane.theblock.fakes.FakeVehicleRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ObserveCatalogStatusTest {

    @Test
    fun `CAT-01 status follows the refresh while nothing is cached`() = runTest {
        val repository = FakeVehicleRepository()
        repository.refreshResult = Result.failure(IllegalStateException("offline"))

        ObserveCatalogStatus(repository)().test {
            assertEquals(CatalogStatus.Loading, awaitItem())
            RefreshVehicles(repository)()
            assertEquals(CatalogStatus.Failed, expectMostRecentItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `CAT-02 cached vehicles count as ready even when the refresh failed`() = runTest {
        val repository = FakeVehicleRepository(aVehicle())
        repository.refreshResult = Result.failure(IllegalStateException("offline"))

        RefreshVehicles(repository)()

        ObserveCatalogStatus(repository)().test {
            assertEquals(CatalogStatus.Ready, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `CAT-03 RefreshVehicles returns the repository result`() = runTest {
        val repository = FakeVehicleRepository()
        repository.refreshResult = Result.failure(IllegalStateException("offline"))

        assertTrue(RefreshVehicles(repository)().isFailure)
    }
}
