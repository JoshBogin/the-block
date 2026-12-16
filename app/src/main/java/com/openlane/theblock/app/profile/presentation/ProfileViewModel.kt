package com.openlane.theblock.app.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openlane.theblock.app.bids.domain.ObserveMyBids
import com.openlane.theblock.app.bids.domain.Purchase
import com.openlane.theblock.app.bids.domain.carsBidOnBy
import com.openlane.theblock.app.bids.domain.purchasesBy
import com.openlane.theblock.app.login.domain.Buyer
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.login.domain.SignOut
import com.openlane.theblock.app.profile.domain.ObserveThemeMode
import com.openlane.theblock.app.profile.domain.SetThemeMode
import com.openlane.theblock.app.profile.domain.ThemeMode
import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.presentation.minuteTicks
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileStats(val carsBought: Int = 0, val carsBidOn: Int = 0, val totalSpent: Money = Money.Zero)

enum class ProfileMessage { ThemeNotSaved, SignOutFailed }

private data class ProfileActivity(val purchases: List<Purchase> = emptyList(), val stats: ProfileStats = ProfileStats())

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeCurrentBuyer: ObserveCurrentBuyer,
    observeMyBids: ObserveMyBids,
    clock: Clock,
    observeThemeMode: ObserveThemeMode,
    private val setThemeMode: SetThemeMode,
    private val signOut: SignOut,
) : ViewModel() {

    val buyer: StateFlow<Buyer?> = observeCurrentBuyer()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val activity: StateFlow<ProfileActivity> = observeCurrentBuyer()
        .filterNotNull()
        .flatMapLatest { buyer ->
            combine(observeMyBids(buyer.id), clock.minuteTicks()) { bids, now ->
                val purchases = bids.purchasesBy(buyer.id, now)
                ProfileActivity(
                    purchases = purchases,
                    stats = ProfileStats(
                        carsBought = purchases.size,
                        carsBidOn = bids.carsBidOnBy(buyer.id),
                        totalSpent = purchases.fold(Money.Zero) { total, purchase -> total + purchase.price },
                    ),
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileActivity())

    val purchases: StateFlow<List<Purchase>> = activity
        .map { it.purchases }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val stats: StateFlow<ProfileStats> = activity
        .map { it.stats }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileStats())

    val themeMode: StateFlow<ThemeMode> = observeThemeMode()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ThemeMode.System)

    private val _message = MutableStateFlow<ProfileMessage?>(null)
    val message: StateFlow<ProfileMessage?> = _message.asStateFlow()

    fun onThemeSelect(mode: ThemeMode) {
        viewModelScope.launch {
            try {
                setThemeMode(mode)
            } catch (expected: IOException) {
                _message.value = ProfileMessage.ThemeNotSaved
            }
        }
    }

    fun onSignOut() {
        viewModelScope.launch {
            try {
                signOut()
            } catch (expected: IOException) {
                _message.value = ProfileMessage.SignOutFailed
            }
        }
    }

    fun onMessageShown() {
        _message.value = null
    }
}
