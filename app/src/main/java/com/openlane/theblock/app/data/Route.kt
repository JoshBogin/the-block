package com.openlane.theblock.app.data

import kotlinx.serialization.Serializable

sealed interface Route {
    @Serializable
    data object Find : Route

    @Serializable
    data object Bids : Route

    @Serializable
    data object Track : Route

    @Serializable
    data object Profile : Route

    @Serializable
    data class Detail(val vehicleId: String) : Route
}
