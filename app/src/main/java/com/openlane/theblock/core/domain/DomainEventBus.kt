package com.openlane.theblock.core.domain

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

interface DomainEvent

interface DomainEventBus {
    val events: Flow<DomainEvent>
    suspend fun publish(event: DomainEvent)
}

@Singleton
class InMemoryDomainEventBus @Inject constructor() : DomainEventBus {
    // add a buffer capacity to process events faster and allow slow subscribers to catch up
    private val _events = MutableSharedFlow<DomainEvent>(extraBufferCapacity = 64)
    override val events: Flow<DomainEvent> = _events
    override suspend fun publish(event: DomainEvent) = _events.emit(event)
}
