package io.github.zeenith09.garage.data.repository

import io.github.zeenith09.garage.BuildConfig
import io.github.zeenith09.garage.data.local.ALL_MODEL_YEARS
import io.github.zeenith09.garage.data.local.FavoriteDao
import io.github.zeenith09.garage.data.local.FavoriteEntity
import io.github.zeenith09.garage.data.local.FavoriteType
import io.github.zeenith09.garage.data.local.MakeDao
import io.github.zeenith09.garage.data.local.MakeEntity
import io.github.zeenith09.garage.data.local.ModelDao
import io.github.zeenith09.garage.data.local.ModelEntity
import io.github.zeenith09.garage.data.local.toDomain
import io.github.zeenith09.garage.data.remote.VpicApi
import io.github.zeenith09.garage.domain.FavoriteModelKey
import io.github.zeenith09.garage.domain.Make
import io.github.zeenith09.garage.domain.VehicleModel
import com.google.firebase.crashlytics.FirebaseCrashlytics
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface VehicleRepository {
  fun observeMakes(): Flow<List<Make>>
  fun searchMakes(query: String): Flow<List<Make>>
  suspend fun refreshMakes(): Result<Unit>
  fun observeFavoriteMakes(): Flow<List<Make>>
  fun observeFavoriteMakeIds(): Flow<Set<Int>>
  suspend fun setMakeFavorite(makeId: Int, isFavorite: Boolean): Result<Unit>

  fun observeModels(makeId: Int, year: Int? = null): Flow<List<VehicleModel>>
  suspend fun refreshModels(make: Make, year: Int? = null): Result<Unit>
  fun observeFavoriteModels(): Flow<List<VehicleModel>>
  fun observeFavoriteModelKeys(): Flow<Set<FavoriteModelKey>>
  suspend fun setModelFavorite(modelId: Int, year: Int?, isFavorite: Boolean): Result<Unit>
}

internal class RoomVehicleRepository @Inject constructor(
  private val api: VpicApi,
  private val makeDao: MakeDao,
  private val modelDao: ModelDao,
  private val favoriteDao: FavoriteDao,
) : VehicleRepository {
  override fun observeMakes(): Flow<List<Make>> =
    makeDao.observeMakes().map { rows -> rows.map(MakeEntity::toDomain) }

  override fun searchMakes(query: String): Flow<List<Make>> =
    makeDao.searchMakes(query).map { rows -> rows.map(MakeEntity::toDomain) }

  override suspend fun refreshMakes(): Result<Unit> = writeResult {
    val response = api.getAllMakes()
    makeDao.upsertMakes(response.results.map { MakeEntity(id = it.makeId, name = it.makeName) })
  }

  override fun observeFavoriteMakes(): Flow<List<Make>> =
    favoriteDao.observeFavoriteMakes(FavoriteType.MAKE).map { rows -> rows.map(MakeEntity::toDomain) }

  override fun observeFavoriteMakeIds(): Flow<Set<Int>> = observeFavoriteIds(FavoriteType.MAKE)

  override suspend fun setMakeFavorite(makeId: Int, isFavorite: Boolean): Result<Unit> =
    setFavorite(FavoriteType.MAKE, makeId, ALL_MODEL_YEARS, isFavorite)

  override fun observeFavoriteModels(): Flow<List<VehicleModel>> =
    favoriteDao.observeFavoriteModels(FavoriteType.MODEL).map { rows -> rows.map(ModelEntity::toDomain) }

  override fun observeFavoriteModelKeys(): Flow<Set<FavoriteModelKey>> =
    favoriteDao.observeFavorites().map { favorites ->
      favorites.filter { it.type == FavoriteType.MODEL }
        .mapTo(mutableSetOf()) { FavoriteModelKey(it.itemId, it.year.takeIf { y -> y != ALL_MODEL_YEARS }) }
    }

  override suspend fun setModelFavorite(modelId: Int, year: Int?, isFavorite: Boolean): Result<Unit> =
    setFavorite(FavoriteType.MODEL, modelId, year ?: ALL_MODEL_YEARS, isFavorite)

  private fun observeFavoriteIds(type: FavoriteType): Flow<Set<Int>> =
    favoriteDao.observeFavorites().map { favorites ->
      favorites.filter { it.type == type }.map { it.itemId }.toSet()
    }

  private suspend fun setFavorite(type: FavoriteType, id: Int, year: Int, isFavorite: Boolean): Result<Unit> =
    writeResult {
      if (isFavorite) {
        favoriteDao.upsertFavorite(FavoriteEntity(type, id, year))
      } else {
        favoriteDao.removeFavorite(type, id, year)
      }
    }

  override fun observeModels(makeId: Int, year: Int?): Flow<List<VehicleModel>> =
    modelDao.observeModels(makeId, year ?: ALL_MODEL_YEARS)
      .map { rows -> rows.map(ModelEntity::toDomain) }

  override suspend fun refreshModels(make: Make, year: Int?): Result<Unit> = writeResult {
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

  private suspend fun writeResult(write: suspend () -> Unit): Result<Unit> = try {
    write()
    Result.success(Unit)
  } catch (cancelled: CancellationException) {
    throw cancelled
  } catch (failure: Exception) {
    if (BuildConfig.FIREBASE_CONFIGURED) {
      FirebaseCrashlytics.getInstance().log("Vehicle repository operation failed")
    }
    Result.failure(failure)
  }
}
