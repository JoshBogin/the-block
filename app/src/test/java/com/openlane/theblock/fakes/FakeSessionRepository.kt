package com.openlane.theblock.fakes

import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.SessionRepository
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSessionRepository(initial: Buyer? = null) : SessionRepository {
    private val buyer = MutableStateFlow(initial)

    var failWrites = false

    override val currentBuyer: Flow<Buyer?> = buyer

    override suspend fun current(): Buyer? = buyer.value

    override suspend fun setCurrent(buyer: Buyer?) {
        if (failWrites) throw IOException("write failed")
        this.buyer.value = buyer
    }
}
