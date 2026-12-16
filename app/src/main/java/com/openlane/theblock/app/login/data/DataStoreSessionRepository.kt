package com.openlane.theblock.app.login.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.SessionRepository
import com.openlane.theblock.core.domain.BuyerId
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@Singleton
class DataStoreSessionRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SessionRepository {
    override val currentBuyer: Flow<Buyer?> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it.toBuyer() }

    override suspend fun current(): Buyer? = currentBuyer.first()

    override suspend fun setCurrent(buyer: Buyer?) {
        dataStore.edit { prefs ->
            if (buyer == null) {
                prefs.clear()
            } else {
                prefs[BUYER_ID] = buyer.id.value
                prefs[DISPLAY_NAME] = buyer.displayName
            }
        }
    }

    private fun Preferences.toBuyer(): Buyer? {
        val id = this[BUYER_ID] ?: return null
        val name = this[DISPLAY_NAME] ?: return null
        return Buyer(BuyerId(id), name)
    }

    private companion object {
        val BUYER_ID = stringPreferencesKey("buyer_id")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
    }
}
