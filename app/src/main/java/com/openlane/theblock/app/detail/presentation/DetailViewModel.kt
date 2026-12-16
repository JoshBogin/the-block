package com.openlane.theblock.app.detail.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openlane.theblock.app.data.Route
import com.openlane.theblock.app.detail.domain.ObserveVehicleDetail
import com.openlane.theblock.app.detail.domain.VehicleDetail
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.app.track.domain.IsWatched
import com.openlane.theblock.app.track.domain.ToggleWatch
import com.openlane.theblock.core.domain.BuyerId
import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.Money
import com.openlane.theblock.core.domain.VehicleId
import com.openlane.theblock.core.domain.auction.AuctionOutcome
import com.openlane.theblock.core.domain.auction.BuyNow
import com.openlane.theblock.core.domain.auction.PlaceBid
import com.openlane.theblock.core.domain.auction.Rejection
import com.openlane.theblock.core.presentation.BuyerStanding
import com.openlane.theblock.core.presentation.standingOf
import com.openlane.theblock.core.presentation.ticks
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import javax.inject.Inject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DetailMessage {
    data class BidPlaced(val amount: Money) : DetailMessage
    data object Purchased : DetailMessage
    data object Watched : DetailMessage
    data class Rejected(val reason: Rejection) : DetailMessage
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    observeVehicleDetail: ObserveVehicleDetail,
    isWatched: IsWatched,
    observeCurrentBuyer: ObserveCurrentBuyer,
    private val toggleWatch: ToggleWatch,
    private val placeBid: PlaceBid,
    private val buyNow: BuyNow,
    clock: Clock,
) : ViewModel() {

    // Typed routes keep each field under its property name. Reading it directly, instead of
    // toRoute(), keeps this ViewModel testable without Robolectric.
    private val vehicleId = VehicleId(checkNotNull(savedStateHandle.get<String>(Route.Detail::vehicleId.name)))

    private val buyer = observeCurrentBuyer().filterNotNull().map { it.id }

    val buyerId: StateFlow<BuyerId?> = buyer
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val detail: StateFlow<VehicleDetail?> = observeVehicleDetail(vehicleId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val now: StateFlow<Instant> = clock.ticks(detail.map { listOfNotNull(it?.auction?.schedule?.startsAt, it?.auction?.schedule?.endsAt) })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), clock.now())

    val isWatched: StateFlow<Boolean> = buyer
        .flatMapLatest { isWatched(it, vehicleId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val standing: StateFlow<BuyerStanding> = combine(detail, buyerId, now) { detail, buyer, now ->
        detail?.auction?.standingOf(buyer, now) ?: BuyerStanding.None
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BuyerStanding.None)

    private var isSubmitting = false

    private val _message = MutableStateFlow<DetailMessage?>(null)
    val message: StateFlow<DetailMessage?> = _message.asStateFlow()

    fun onWatchToggle() {
        viewModelScope.launch {
            if (toggleWatch(currentBuyer(), vehicleId)) _message.value = DetailMessage.Watched
        }
    }

    fun onPlaceBid(amount: Money) = submit {
        when (val outcome = placeBid(vehicleId, currentBuyer(), amount)) {
            is AuctionOutcome.Accepted -> DetailMessage.BidPlaced(amount)
            is AuctionOutcome.Rejected -> DetailMessage.Rejected(outcome.reason)
        }
    }

    fun onBuyNow() = submit {
        when (val outcome = buyNow(vehicleId, currentBuyer())) {
            is AuctionOutcome.Accepted -> DetailMessage.Purchased
            is AuctionOutcome.Rejected -> DetailMessage.Rejected(outcome.reason)
        }
    }

    fun onMessageShown() {
        _message.value = null
    }

    private suspend fun currentBuyer(): BuyerId = buyer.first()

    private fun submit(action: suspend () -> DetailMessage) {
        if (isSubmitting) return
        isSubmitting = true
        viewModelScope.launch {
            try {
                _message.value = action()
            } finally {
                isSubmitting = false
            }
        }
    }
}
