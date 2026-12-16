package com.openlane.theblock.app.login.domain

import javax.inject.Inject

class SignIn @Inject constructor(
    private val session: SessionRepository,
) {
    suspend operator fun invoke(credentials: Credentials): Buyer {
        val buyer = MockAccount.buyerFor(credentials)
        session.setCurrent(buyer)
        return buyer
    }
}
