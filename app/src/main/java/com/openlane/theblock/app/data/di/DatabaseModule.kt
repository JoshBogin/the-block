package com.openlane.theblock.app.data.di

import android.content.Context
import androidx.room.Room
import com.openlane.theblock.app.data.TheBlockDatabase
import com.openlane.theblock.core.data.auction.AuctionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TheBlockDatabase =
        Room.databaseBuilder(context, TheBlockDatabase::class.java, "the-block.db")
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    @Provides
    fun provideAuctionDao(database: TheBlockDatabase): AuctionDao = database.auctionDao()
}
