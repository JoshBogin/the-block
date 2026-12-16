package com.openlane.theblock.app.find.di

import com.openlane.theblock.app.data.TheBlockDatabase
import com.openlane.theblock.app.find.data.RoomVehicleRepository
import com.openlane.theblock.app.find.data.VehicleDao
import com.openlane.theblock.app.find.domain.VehicleRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class FindDataModule {
    @Binds abstract fun bindVehicleRepository(impl: RoomVehicleRepository): VehicleRepository

    companion object {
        @Provides fun provideVehicleDao(database: TheBlockDatabase): VehicleDao = database.vehicleDao()
    }
}
