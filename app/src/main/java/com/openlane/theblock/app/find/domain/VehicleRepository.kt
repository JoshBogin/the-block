package com.openlane.theblock.app.find.domain

import com.openlane.theblock.core.domain.VehicleId
import kotlinx.coroutines.flow.Flow

enum class CatalogStatus { Loading, Ready, Failed }

interface VehicleRepository {
    fun observeAll(): Flow<List<Vehicle>>
    suspend fun get(vehicleId: VehicleId): Vehicle?
    suspend fun refresh(): Result<Unit>

    /** The result of the latest refresh: Loading until the first one finishes and while a retry runs. */
    val status: Flow<CatalogStatus>
}
