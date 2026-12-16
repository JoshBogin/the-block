package com.openlane.theblock.core.di

import com.openlane.theblock.core.data.auction.RoomAuctionRepository
import com.openlane.theblock.core.domain.auction.AuctionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AuctionDataModule {
    @Binds abstract fun bindAuctionRepository(impl: RoomAuctionRepository): AuctionRepository
}
