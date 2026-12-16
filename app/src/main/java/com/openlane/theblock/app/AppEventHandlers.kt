package com.openlane.theblock.app

import android.database.sqlite.SQLiteException
import android.util.Log
import com.openlane.theblock.app.find.domain.VehicleRepository
import com.openlane.theblock.app.track.domain.WatchOnBid
import com.openlane.theblock.core.di.ApplicationScope
import com.openlane.theblock.core.domain.DomainEventBus
import com.openlane.theblock.core.domain.auction.AdvanceAuctions
import com.openlane.theblock.core.domain.auction.BidPlaced
import com.openlane.theblock.core.domain.auction.RivalResponder
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Singleton
class AppEventHandlers @Inject constructor(
    @ApplicationScope private val scope: CoroutineScope,
    private val eventBus: DomainEventBus,
    private val rivalResponder: RivalResponder,
    private val watchOnBid: WatchOnBid,
    private val advanceAuctions: AdvanceAuctions,
    private val vehicles: VehicleRepository,
) {
    fun start() {
        // Undispatched so the collector subscribes before the ticker can publish; the bus has no replay.
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            eventBus.events.filterIsInstance<BidPlaced>().collect { event ->
                scope.launch { watchOnBid.onBidPlaced(event) }
                scope.launch { rivalResponder.onBidPlaced(event) }
            }
        }
        scope.launch {
            vehicles.refresh()
            while (isActive) {
                try {
                    advanceAuctions()
                } catch (e: SQLiteException) {
                    Log.e("AppEventHandlers", "Auction tick failed", e)
                }
                delay(TickInterval)
            }
        }
    }

    private companion object {
        val TickInterval = 30.seconds
    }
}
