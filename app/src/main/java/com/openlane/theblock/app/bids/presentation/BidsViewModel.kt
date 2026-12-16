package com.openlane.theblock.app.bids.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.openlane.theblock.app.bids.domain.MyBidSummary
import com.openlane.theblock.app.bids.domain.ObserveMyBids
import com.openlane.theblock.app.login.domain.ObserveCurrentBuyer
import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.auction.AuctionResult
import com.openlane.theblock.core.domain.auction.AuctionStatus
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn

enum class BidsTab { Active, Ended }

enum class BidSort { EndingSoon, MostRecent, HighestBid, LowestBid }

enum class BidFilter { All, Winning, Outbid, Won, Lost }

data class BidItem(val bid: MyBidSummary, val status: AuctionStatus, val standing: BuyerStanding) {
    val tab: BidsTab get() = if (status is AuctionStatus.Ended) BidsTab.Ended else BidsTab.Active

    val isPurchased: Boolean
        get() = standing == BuyerStanding.Won && status == AuctionStatus.Ended(AuctionResult.SoldBuyNow)

    val endedAt: Instant
        get() = if (bid.auction.boughtNow) bid.auction.bids.last().placedAt else bid.auction.schedule.endsAt
}

data class BidStats(
    val active: Int = 0,
    val ended: Int = 0,
    val winning: Int = 0,
    val outbid: Int = 0,
    val won: Int = 0,
    val lost: Int = 0,
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class BidsViewModel @Inject constructor(
    observeMyBids: ObserveMyBids,
    observeCurrentBuyer: ObserveCurrentBuyer,
    clock: Clock,
) : ViewModel() {

    private val buyer = observeCurrentBuyer().filterNotNull().map { it.id }

    private val _tab = MutableStateFlow(BidsTab.Active)
    val tab: StateFlow<BidsTab> = _tab.asStateFlow()

    private val _sort = MutableStateFlow(BidSort.EndingSoon)
    val sort: StateFlow<BidSort> = _sort.asStateFlow()

    private val _filter = MutableStateFlow(BidFilter.All)
    val filter: StateFlow<BidFilter> = _filter.asStateFlow()

    private val myBids = buyer
        .flatMapLatest { buyerId -> observeMyBids(buyerId).map { buyerId to it } }
        .shareIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    val now: StateFlow<Instant> = clock
        .ticks(myBids.map { (_, bids) -> bids.flatMap { listOf(it.auction.schedule.startsAt, it.auction.schedule.endsAt) } })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), clock.now())

    private val items: StateFlow<List<BidItem>?> = combine(myBids, now) { (buyerId, bids), now ->
        bids.map { BidItem(it, it.auction.statusAt(now), it.auction.standingOf(buyerId, now)) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val bids: StateFlow<List<BidItem>?> = combine(items, _tab, _filter, _sort) { items, tab, filter, sort ->
        items?.filter { it.tab == tab && filter.matches(it) }?.sortedWith(sort.comparator(tab))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val stats: StateFlow<BidStats> = items
        .map { it.orEmpty().toStats() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), BidStats())

    fun onTabSelect(tab: BidsTab) {
        if (tab != _tab.value) _filter.value = BidFilter.All
        _tab.value = tab
    }

    fun onFilterSelect(filter: BidFilter) {
        _filter.value = filter
    }

    fun onSortSelect(sort: BidSort) {
        _sort.value = sort
    }
}

// Won includes Buy now purchases, and Lost includes lots that ended unsold, since both go to the Won/Lost standing.
private fun BidFilter.matches(item: BidItem): Boolean = when (this) {
    BidFilter.All -> true
    BidFilter.Winning -> item.standing == BuyerStanding.Winning
    BidFilter.Outbid -> item.standing == BuyerStanding.Outbid
    BidFilter.Won -> item.standing == BuyerStanding.Won
    BidFilter.Lost -> item.standing == BuyerStanding.Lost
}

private fun BidSort.comparator(tab: BidsTab): Comparator<BidItem> = when (this) {
    BidSort.EndingSoon -> if (tab == BidsTab.Ended) {
        compareByDescending { it.endedAt }
    } else {
        compareBy { it.bid.auction.schedule.endsAt }
    }
    BidSort.MostRecent -> compareByDescending { it.bid.lastBidAt }
    BidSort.HighestBid -> compareByDescending { it.bid.myBid }
    BidSort.LowestBid -> compareBy { it.bid.myBid }
}

private fun List<BidItem>.toStats() = BidStats(
    active = count { it.tab == BidsTab.Active },
    ended = count { it.tab == BidsTab.Ended },
    winning = count { it.standing == BuyerStanding.Winning },
    outbid = count { it.standing == BuyerStanding.Outbid },
    won = count { it.standing == BuyerStanding.Won },
    lost = count { it.standing == BuyerStanding.Lost },
)
