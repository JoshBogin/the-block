package com.openlane.theblock.app.login.domain

import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    val currentBuyer: Flow<Buyer?>
    suspend fun current(): Buyer?
    suspend fun setCurrent(buyer: Buyer?)
}
