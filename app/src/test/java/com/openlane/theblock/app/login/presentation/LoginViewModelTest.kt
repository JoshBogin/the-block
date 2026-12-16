package com.openlane.theblock.app.login.presentation

import app.cash.turbine.test
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.MockAccount
import com.openlane.theblock.app.login.domain.SignIn
import com.openlane.theblock.fakes.FakeSessionRepository
import com.openlane.theblock.rules.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class LoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val session = FakeSessionRepository()
    private val viewModel = LoginViewModel(SignIn(session))

    @Test
    fun `VM-LOGIN-01 submit is enabled only when both fields are filled`() = runTest {
        viewModel.canSubmit.test {
            assertEquals(false, awaitItem())

            viewModel.onUsernameChange("Josh")
            expectNoEvents()

            viewModel.onPasswordChange("secret")
            assertEquals(true, awaitItem())

            viewModel.onPasswordChange("   ")
            assertEquals(false, awaitItem())
        }
    }

    @Test
    fun `VM-LOGIN-01 submit signs in with the trimmed username`() = runTest {
        viewModel.onUsernameChange(" Josh ")
        viewModel.onPasswordChange("secret")

        viewModel.onSubmit()

        assertEquals(Buyer(MockAccount.buyerId, "Josh"), session.current())
        assertFalse(viewModel.isSigningIn.value)
        assertFalse(viewModel.invalidCredentials.value)
    }

    @Test
    fun `VM-LOGIN-01 submit with a blank field does nothing`() = runTest {
        viewModel.onUsernameChange("Josh")

        viewModel.onSubmit()

        assertNull(session.current())
    }

    @Test
    fun `a failed sign-in shows an error and lets the user retry`() = runTest {
        session.failWrites = true
        viewModel.onUsernameChange("Josh")
        viewModel.onPasswordChange("secret")

        viewModel.onSubmit()

        assertTrue(viewModel.signInFailed.value)
        assertFalse(viewModel.isSigningIn.value)

        viewModel.onPasswordChange("secret2")
        assertFalse(viewModel.signInFailed.value)
    }
}
