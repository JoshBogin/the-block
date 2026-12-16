package com.openlane.theblock.core.di

import android.util.Log
import com.openlane.theblock.core.domain.Clock
import com.openlane.theblock.core.domain.DomainEventBus
import com.openlane.theblock.core.domain.InMemoryDomainEventBus
import com.openlane.theblock.core.domain.auction.RandomRivalBidder
import com.openlane.theblock.core.domain.auction.RivalBidder
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Qualifier
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope

@Module
@InstallIn(SingletonComponent::class)
abstract class CoreModule {
    @Binds abstract fun bindEventBus(impl: InMemoryDomainEventBus): DomainEventBus

    @Binds abstract fun bindRivalBidder(impl: RandomRivalBidder): RivalBidder

    companion object {
        @Provides
        fun provideClock(): Clock = Clock.System

        @Provides
        @Singleton
        @ApplicationScope
        fun provideApplicationScope(): CoroutineScope =
            CoroutineScope(
                SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, error ->
                    Log.e(
                        "ApplicationScope",
                        "Uncaught error",
                        error,
                    )
                },
            )
    }
}
