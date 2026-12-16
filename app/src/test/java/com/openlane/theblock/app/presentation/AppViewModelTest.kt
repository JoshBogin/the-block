package com.openlane.theblock.app.presentation

import app.cash.turbine.test
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.profile.domain.ObserveThemeMode
import com.openlane.theblock.app.profile.domain.ThemeMode
import com.openlane.theblock.builders.TheBuyer
import com.openlane.theblock.fakes.FakeSessionRepository
import com.openlane.theblock.fakes.FakeSettingsRepository
import com.openlane.theblock.rules.MainDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AppViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val session = FakeSessionRepository()
    private val settings = FakeSettingsRepository()
    private val viewModel = AppViewModel(ObserveCurrentBuyer(session), ObserveThemeMode(settings))

    @Test
    fun `APP-01 no buyer means not authenticated`() = runTest {
        viewModel.authState.test {
            assertEquals(AppAuthState.NotAuthenticated, expectMostRecentItem())
        }
    }

    @Test
    fun `APP-02 signing in and out switches the auth state`() = runTest {
        viewModel.authState.test {
            assertEquals(AppAuthState.NotAuthenticated, expectMostRecentItem())

            session.setCurrent(Buyer(TheBuyer, "Josh"))
            assertEquals(AppAuthState.Authenticated, awaitItem())

            session.setCurrent(null)
            assertEquals(AppAuthState.NotAuthenticated, awaitItem())
        }
    }

    @Test
    fun `APP-03 theme mode follows the saved setting`() = runTest {
        viewModel.themeMode.test {
            assertEquals(ThemeMode.System, expectMostRecentItem())

            settings.setThemeMode(ThemeMode.Dark)

            assertEquals(ThemeMode.Dark, awaitItem())
        }
    }
}
