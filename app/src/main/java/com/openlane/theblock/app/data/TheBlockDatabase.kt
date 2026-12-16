package com.openlane.theblock.app.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.openlane.theblock.app.find.data.VehicleDao
import com.openlane.theblock.app.find.data.VehicleEntity
import com.openlane.theblock.app.track.data.WatchEntity
import com.openlane.theblock.app.track.data.WatchlistDao
import com.openlane.theblock.core.data.auction.AuctionDao
import com.openlane.theblock.core.data.auction.AuctionEntity
import com.openlane.theblock.core.data.auction.BidEntity
import kotlinx.serialization.json.Json

@Database(
    entities = [
        VehicleEntity::class,
        AuctionEntity::class,
        BidEntity::class,
        WatchEntity::class,
    ],
    version = 4,
    exportSchema = false,
)
@TypeConverters(Converters::class)
abstract class TheBlockDatabase : RoomDatabase() {
    abstract fun vehicleDao(): VehicleDao
    abstract fun auctionDao(): AuctionDao
    abstract fun watchlistDao(): WatchlistDao
}

class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = Json.encodeToString(value)

    @TypeConverter
    fun toStringList(value: String): List<String> = Json.decodeFromString(value)
}
