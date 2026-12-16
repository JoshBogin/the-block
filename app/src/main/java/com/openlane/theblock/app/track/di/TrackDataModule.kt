package com.openlane.theblock.app.track.di

import com.openlane.theblock.app.data.TheBlockDatabase
import com.openlane.theblock.app.track.data.RoomWatchlistRepository
import com.openlane.theblock.app.track.data.WatchlistDao
import com.openlane.theblock.app.track.domain.WatchlistRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class TrackDataModule {
    @Binds abstract fun bindWatchlistRepository(impl: RoomWatchlistRepository): WatchlistRepository

    companion object {
        @Provides fun provideWatchlistDao(database: TheBlockDatabase): WatchlistDao = database.watchlistDao()
    }
}
