package com.openlane.theblock.app.track.data

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "watchlist", primaryKeys = ["buyerId", "vehicleId"])
data class WatchEntity(val buyerId: String, val vehicleId: String, val addedAt: Long)

@Dao
interface WatchlistDao {
    @Query("SELECT * FROM watchlist WHERE buyerId = :buyerId")
    fun observe(buyerId: String): Flow<List<WatchEntity>>

    @Query("SELECT * FROM watchlist WHERE buyerId = :buyerId")
    suspend fun get(buyerId: String): List<WatchEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(row: WatchEntity)

    @Query("DELETE FROM watchlist WHERE buyerId = :buyerId AND vehicleId = :vehicleId")
    suspend fun delete(buyerId: String, vehicleId: String)
}
