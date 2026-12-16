package com.openlane.theblock.app.login.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import app.cash.turbine.test
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.builders.TheBuyer
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DataStoreSessionRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun TestScope.repository() =
        DataStoreSessionRepository(
            PreferenceDataStoreFactory.create(scope = backgroundScope) { folder.root.resolve("session.preferences_pb") },
        )

    @Test
    fun `STORE-01 no buyer is signed in at first`() = runTest {
        assertNull(repository().current())
    }

    @Test
    fun `STORE-01 the signed-in buyer is saved and read back`() = runTest {
        val repository = repository()

        repository.setCurrent(Buyer(TheBuyer, "Josh"))

        assertEquals(Buyer(TheBuyer, "Josh"), repository.current())
    }

    @Test
    fun `STORE-02 clearing the session signs the buyer out`() = runTest {
        val repository = repository()
        repository.setCurrent(Buyer(TheBuyer, "Josh"))

        repository.currentBuyer.test {
            assertEquals(Buyer(TheBuyer, "Josh"), awaitItem())
            repository.setCurrent(null)
            assertNull(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
