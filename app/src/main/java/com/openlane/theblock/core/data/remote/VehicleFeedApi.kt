package com.openlane.theblock.core.data.remote

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import javax.inject.Inject

class VehicleFeedApi @Inject constructor(private val client: HttpClient) {
    suspend fun fetchVehicles(): List<VehicleDto> = client.get(VEHICLES_URL).body()

    companion object {
        const val VEHICLES_URL = "https://api.theblock.local/vehicles"
    }
}
