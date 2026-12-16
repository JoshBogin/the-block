package com.openlane.theblock.app.login.domain

import javax.inject.Inject

class SignOut @Inject constructor(
    private val session: SessionRepository,
) {
    suspend operator fun invoke() = session.setCurrent(null)
}
