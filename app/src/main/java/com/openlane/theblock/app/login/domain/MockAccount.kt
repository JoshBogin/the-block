package com.openlane.theblock.app.login.domain

import com.openlane.theblock.core.domain.BuyerId

object MockAccount {
    // Every sign-in shares one id, so a typed "rival" or "seed" can't collide with the simulated bidders.
    val buyerId = BuyerId("buyer-1")

    fun buyerFor(credentials: Credentials) = Buyer(id = buyerId, displayName = credentials.username.trim())
}
