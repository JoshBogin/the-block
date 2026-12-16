package com.openlane.theblock.core.data.remote

import com.openlane.theblock.core.di.NetworkModule
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.respondError
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.http.isSuccess
import java.io.File
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VehicleFeedApiTest {

    private fun api(body: String, status: HttpStatusCode = HttpStatusCode.OK): VehicleFeedApi {
        val engine = MockEngine {
            if (status.isSuccess()) {
                respond(body, status, headersOf(HttpHeaders.ContentType, "application/json"))
            } else {
                respondError(status)
            }
        }
        return VehicleFeedApi(NetworkModule.createClient(engine, NetworkModule.provideJson()))
    }

    @Test
    fun `PARSE-01 the bundled file parses`() = runTest {
        val vehicles = api(File("../data/vehicles.json").readText()).fetchVehicles()

        assertEquals(200, vehicles.size)
    }

    @Test
    fun `PARSE-07 unknown keys are ignored`() = runTest {
        val vehicles = api("""[{"id":"a","lot":"A-0001","unexpected":true}]""").fetchVehicles()

        assertEquals("a", vehicles.single().id)
    }

    @Test
    fun `PARSE-09 a malformed body fails the request`() = runTest {
        assertTrue(runCatching { api("[{").fetchVehicles() }.isFailure)
    }

    @Test
    fun `PARSE-10 an HTTP error fails the request`() = runTest {
        assertTrue(runCatching { api("", HttpStatusCode.InternalServerError).fetchVehicles() }.isFailure)
    }

    @Test
    fun `PARSE-11 an empty array is an empty list`() = runTest {
        assertEquals(emptyList<VehicleDto>(), api("[]").fetchVehicles())
    }
}
