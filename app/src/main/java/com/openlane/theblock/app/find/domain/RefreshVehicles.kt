package com.openlane.theblock.app.find.domain

import javax.inject.Inject

class RefreshVehicles @Inject constructor(private val vehicles: VehicleRepository) {
    suspend operator fun invoke(): Result<Unit> = vehicles.refresh()
}
