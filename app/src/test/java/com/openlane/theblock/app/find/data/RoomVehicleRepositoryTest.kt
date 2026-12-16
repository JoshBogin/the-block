package com.openlane.theblock.app.find.data

import androidx.test.core.app.ApplicationProvider
import com.openlane.theblock.app.data.TheBlockDatabase
import com.openlane.theblock.app.find.domain.CatalogStatus
import com.openlane.theblock.builders.T0
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.core.data.auction.AuctionSeeder
import com.openlane.theblock.core.data.auction.RoomAuctionRepository
import com.openlane.theblock.core.data.remote.VehicleFeedApi
import com.openlane.theblock.core.di.NetworkModule
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.AuctionOutcome
import com.openlane.theblock.fakes.FakeClock
import com.openlane.theblock.testing.inMemoryDatabase
import com.openlane.theblock.testing.mockClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RoomVehicleRepositoryTest {

    private val database: TheBlockDatabase = inMemoryDatabase()
    private val clock = FakeClock(T0)

    @After
    fun tearDown() = database.close()

    private fun repository(client: HttpClient) = RoomVehicleRepository(
        api = VehicleFeedApi(client),
        dao = database.vehicleDao(),
        auctionSeeder = AuctionSeeder(database.auctionDao(), clock),
        database = database,
    )

    private val bundled = repository(
        NetworkModule.provideHttpClient(ApplicationProvider.getApplicationContext(), NetworkModule.provideJson()),
    )

    private fun respondingWith(body: String) = repository(
        mockClient { respond(body, HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json")) },
    )

    private val failing = repository(mockClient { respondError(HttpStatusCode.InternalServerError) })

    @Test
    fun `PARSE-01 and CACHE-01 the bundled feed loads all 200 vehicles and their auctions`() = runTest {
        val result = bundled.refresh()

        assertTrue(result.isSuccess)
        assertEquals(200, bundled.observeAll().first().size)
        assertEquals(200, RoomAuctionRepository(database.auctionDao()).getAll().size)
        assertEquals(CatalogStatus.Ready, bundled.status.first())
    }

    @Test
    fun `CACHE-01 vehicles are listed in lot order`() = runTest {
        bundled.refresh()

        val lots = bundled.observeAll().first().map { it.lot }

        assertEquals(lots.sorted(), lots)
    }

    @Test
    fun `CACHE-02 refreshing twice adds no duplicates`() = runTest {
        bundled.refresh()
        bundled.refresh()

        assertEquals(200, bundled.observeAll().first().size)
        assertEquals(200, RoomAuctionRepository(database.auctionDao()).getAll().size)
    }

    @Test
    fun `PARSE-09 malformed JSON fails without crashing`() = runTest {
        val repository = respondingWith("[{\"id\": ")

        val result = repository.refresh()

        assertTrue(result.isFailure)
        assertEquals(CatalogStatus.Failed, repository.status.first())
    }

    @Test
    fun `PARSE-10 an HTTP error fails the refresh`() = runTest {
        val result = failing.refresh()

        assertTrue(result.isFailure)
        assertEquals(CatalogStatus.Failed, failing.status.first())
    }

    @Test
    fun `PARSE-11 an empty array is an empty catalog, not an error`() = runTest {
        val repository = respondingWith("[]")

        val result = repository.refresh()

        assertTrue(result.isSuccess)
        assertTrue(repository.observeAll().first().isEmpty())
        assertEquals(CatalogStatus.Ready, repository.status.first())
    }

    @Test
    fun `CACHE-03 cached vehicles are still served when a later refresh fails`() = runTest {
        bundled.refresh()

        val result = failing.refresh()

        assertTrue(result.isFailure)
        assertEquals(200, failing.observeAll().first().size)
    }

    @Test
    fun `CACHE-04 refreshing keeps the buyer's bids`() = runTest {
        bundled.refresh()
        val auctions = RoomAuctionRepository(database.auctionDao())
        val now = clock.now()
        val live = auctions.getAll().first { it.schedule.isLive(now) && it.buyNow == null }
        val bid = auctions.update(live.vehicleId) { it.placeBid(TheBuyer, it.minimumNextBid, now) }

        bundled.refresh()

        assertTrue(bid is AuctionOutcome.Accepted)
        val after = auctions.get(live.vehicleId)!!
        assertEquals(TheBuyer, after.highBidder)
        assertEquals(live.bids.size + 1, after.bids.size)
    }

    @Test
    fun `CACHE-05 an unknown id returns null`() = runTest {
        bundled.refresh()

        assertNull(bundled.get(VehicleId("not-a-vehicle")))
    }

    @Test
    fun `CACHE-05 a known id returns the vehicle`() = runTest {
        bundled.refresh()
        val first = bundled.observeAll().first().first()

        assertEquals(first, bundled.get(first.id))
    }
}
