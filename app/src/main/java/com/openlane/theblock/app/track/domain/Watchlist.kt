package com.openlane.theblock.app.track.domain

import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.VehicleId
import java.time.Instant

data class Watchlist(
    val buyer: BuyerId,
    val addedAt: Map<VehicleId, Instant> = emptyMap(),
) {
    val vehicleIds: Set<VehicleId> get() = addedAt.keys

    val count: Int get() = addedAt.size

    operator fun contains(vehicleId: VehicleId): Boolean = vehicleId in addedAt

    fun add(vehicleId: VehicleId, at: Instant): Watchlist =
        if (vehicleId in addedAt) this else copy(addedAt = addedAt + (vehicleId to at))

    fun toggle(vehicleId: VehicleId, at: Instant): Watchlist =
        if (vehicleId in addedAt) copy(addedAt = addedAt - vehicleId) else add(vehicleId, at)
}
