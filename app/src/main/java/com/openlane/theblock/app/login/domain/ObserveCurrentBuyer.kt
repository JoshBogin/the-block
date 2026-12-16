package com.openlane.theblock.app.login.domain

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveCurrentBuyer @Inject constructor(
    private val session: SessionRepository,
) {
    operator fun invoke(): Flow<Buyer?> = session.currentBuyer
}
