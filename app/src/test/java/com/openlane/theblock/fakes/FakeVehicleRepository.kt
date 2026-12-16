package com.openlane.theblock.fakes

import com.openlane.theblock.app.find.domain.CatalogStatus
import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.app.find.domain.VehicleRepository
import com.openlane.theblock.core.domain.VehicleId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeVehicleRepository(vararg initial: Vehicle) : VehicleRepository {
    val vehicles = MutableStateFlow(initial.toList())
    var refreshResult: Result<Unit> = Result.success(Unit)
    override val status = MutableStateFlow(CatalogStatus.Loading)

    override fun observeAll(): Flow<List<Vehicle>> = vehicles

    override suspend fun get(vehicleId: VehicleId): Vehicle? = vehicles.value.find { it.id == vehicleId }

    override suspend fun refresh(): Result<Unit> {
        status.value = CatalogStatus.Loading
        status.value = if (refreshResult.isSuccess) CatalogStatus.Ready else CatalogStatus.Failed
        return refreshResult
    }
}
