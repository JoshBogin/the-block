package com.openlane.theblock.app.find.data

import androidx.room.withTransaction
import com.openlane.theblock.app.data.TheBlockDatabase
import com.openlane.theblock.app.find.domain.CatalogStatus
import com.openlane.theblock.app.find.domain.Vehicle
import com.openlane.theblock.app.find.domain.VehicleRepository
import com.openlane.theblock.core.data.auction.AuctionSeeder
import com.openlane.theblock.core.data.remote.VehicleFeedApi
import com.openlane.theblock.core.domain.VehicleId
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map

@Singleton
class RoomVehicleRepository @Inject constructor(
    private val api: VehicleFeedApi,
    private val dao: VehicleDao,
    private val auctionSeeder: AuctionSeeder,
    private val database: TheBlockDatabase,
) : VehicleRepository {
    private val _status = MutableStateFlow(CatalogStatus.Loading)
    override val status: Flow<CatalogStatus> = _status.asStateFlow()

    override fun observeAll(): Flow<List<Vehicle>> = dao.observeAll().map { rows -> rows.map { it.toDomain() } }

    override suspend fun get(vehicleId: VehicleId): Vehicle? = dao.get(vehicleId.value)?.toDomain()

    override suspend fun refresh(): Result<Unit> {
        _status.value = CatalogStatus.Loading
        val result = try {
            val feed = api.fetchVehicles()
            database.withTransaction {
                dao.upsertAll(feed.mapNotNull { it.toVehicleOrNull() }.map { it.toEntity() })
                auctionSeeder.seed(feed)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
        _status.value = if (result.isSuccess) CatalogStatus.Ready else CatalogStatus.Failed
        return result
    }
}
