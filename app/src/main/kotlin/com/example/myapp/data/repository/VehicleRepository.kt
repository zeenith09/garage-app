package com.example.myapp.data.repository

import com.example.myapp.data.local.ALL_MODEL_YEARS
import com.example.myapp.data.local.MakeDao
import com.example.myapp.data.local.MakeEntity
import com.example.myapp.data.local.ModelDao
import com.example.myapp.data.local.ModelEntity
import com.example.myapp.data.local.toDomain
import com.example.myapp.data.remote.VpicApi
import com.example.myapp.domain.Make
import com.example.myapp.domain.VehicleModel
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface VehicleRepository {
  fun observeMakes(): Flow<List<Make>>
  fun searchMakes(query: String): Flow<List<Make>>
  suspend fun refreshMakes(): Result<Unit>

  fun observeModels(makeId: Int, year: Int? = null): Flow<List<VehicleModel>>
  suspend fun refreshModels(make: Make, year: Int? = null): Result<Unit>
}

internal class RoomVehicleRepository @Inject constructor(
  private val api: VpicApi,
  private val makeDao: MakeDao,
  private val modelDao: ModelDao,
) : VehicleRepository {
  override fun observeMakes(): Flow<List<Make>> =
    makeDao.observeMakes().map { rows -> rows.map(MakeEntity::toDomain) }

  override fun searchMakes(query: String): Flow<List<Make>> =
    makeDao.searchMakes(query).map { rows -> rows.map(MakeEntity::toDomain) }

  override suspend fun refreshMakes(): Result<Unit> = refresh {
    val response = api.getAllMakes()
    makeDao.upsertMakes(response.results.map { MakeEntity(id = it.makeId, name = it.makeName) })
  }

  override fun observeModels(makeId: Int, year: Int?): Flow<List<VehicleModel>> =
    modelDao.observeModels(makeId, year ?: ALL_MODEL_YEARS)
      .map { rows -> rows.map(ModelEntity::toDomain) }

  override suspend fun refreshModels(make: Make, year: Int?): Result<Unit> = refresh {
    val response = if (year == null) {
      api.getModelsForMake(make.name)
    } else {
      api.getModelsForMakeYear(make.name, year)
    }
    // vPIC matches partial make names, so keep only the selected make's rows.
    val rows = response.results.filter { it.makeId == make.id }.map {
      ModelEntity(
        id = it.modelId,
        makeId = it.makeId,
        name = it.modelName,
        filterYear = year ?: ALL_MODEL_YEARS,
      )
    }
    modelDao.upsertModels(rows)
  }

  private suspend fun refresh(write: suspend () -> Unit): Result<Unit> = try {
    write()
    Result.success(Unit)
  } catch (cancelled: CancellationException) {
    throw cancelled
  } catch (failure: Exception) {
    Result.failure(failure)
  }
}
