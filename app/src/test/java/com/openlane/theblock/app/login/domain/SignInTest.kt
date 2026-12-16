package com.openlane.theblock.app.login.domain

import app.cash.turbine.test
import com.openlane.theblock.fakes.FakeSessionRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SignInTest {

    private val session = FakeSessionRepository()
    private val signIn = SignIn(session)

    @Test
    fun `AUTH-01 any credentials sign in with the username as display name`() = runTest {
        val expected = Buyer(MockAccount.buyerId, "Josh")

        val result = signIn(Credentials("  Josh ", "anything"))

        assertEquals(SignInResult.Success(expected), result)
        assertEquals(expected, session.current())
    }

    @Test
    fun `AUTH-02 any password signs in as the demo buyer`() = runTest {
        val result = signIn(Credentials("buyer", "wrong"))

        assertEquals(SignInResult.Success(Buyer(MockAccount.buyerId, "buyer")), result)
    }

    @Test
    fun `AUTH-04 rival username keeps the demo buyer id`() = runTest {
        signIn(Credentials("rival", "anything"))

        assertEquals(MockAccount.buyerId, session.current()?.id)
        assertEquals("rival", session.current()?.displayName)
    }

    @Test
    fun `AUTH-05 sign out clears the session`() = runTest {
        signIn(Credentials("anyone", "anything"))

        session.currentBuyer.test {
            assertEquals(MockAccount.buyerId, awaitItem()?.id)
            SignOut(session)()
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
