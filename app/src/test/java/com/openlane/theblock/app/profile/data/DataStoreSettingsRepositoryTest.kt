package com.openlane.theblock.app.profile.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import com.openlane.theblock.app.profile.domain.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSettingsRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.repository() = DataStoreSettingsRepository(
        PreferenceDataStoreFactory.create(scope = backgroundScope) { folder.root.resolve("settings.preferences_pb") },
    )

    @Test
    fun `STORE-03 theme defaults to system`() = runTest {
        assertEquals(ThemeMode.System, repository().themeMode.first())
    }

    @Test
    fun `STORE-03 the chosen theme is saved and emitted`() = runTest {
        val repository = repository()

        repository.themeMode.test {
            assertEquals(ThemeMode.System, awaitItem())
            repository.setThemeMode(ThemeMode.Dark)
            assertEquals(ThemeMode.Dark, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
