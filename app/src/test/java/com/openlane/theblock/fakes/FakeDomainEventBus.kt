package com.openlane.theblock.fakes

import com.openlane.theblock.core.domain.DomainEvent
import com.openlane.theblock.core.domain.DomainEventBus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

class FakeDomainEventBus : DomainEventBus {
    val published = mutableListOf<DomainEvent>()
    private val _events = MutableSharedFlow<DomainEvent>(extraBufferCapacity = 64)
    override val events: Flow<DomainEvent> = _events

    override suspend fun publish(event: DomainEvent) {
        published += event
        _events.emit(event)
    }
}
