package com.openlane.theblock.app.find.domain

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

// Cached cars count as Ready, so a failed refresh only surfaces when there is nothing to show offline.
class ObserveCatalogStatus @Inject constructor(private val vehicles: VehicleRepository) {
    operator fun invoke(): Flow<CatalogStatus> =
        combine(vehicles.status, vehicles.observeAll()) { status, all ->
            if (all.isNotEmpty()) CatalogStatus.Ready else status
        }
}
