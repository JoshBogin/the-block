package com.openlane.theblock.app.login.domain

import javax.inject.Inject

sealed interface SignInResult {
    data class Success(val buyer: Buyer) : SignInResult
    data object InvalidCredentials : SignInResult
}

class SignIn @Inject constructor(
    private val session: SessionRepository,
) {
    suspend operator fun invoke(credentials: Credentials): SignInResult {
        val buyer = MockAccount.buyerFor(credentials)
        session.setCurrent(buyer)
        return SignInResult.Success(buyer)
    }
}
