package io.github.zeenith09.garage.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import io.github.zeenith09.garage.domain.Make
import io.github.zeenith09.garage.domain.VehicleModel
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "makes")
data class MakeEntity(@PrimaryKey val id: Int, val name: String)

// vPIC filters by year without returning a year field. Zero identifies the unfiltered result.
const val ALL_MODEL_YEARS = 0

@Entity(tableName = "models", primaryKeys = ["makeId", "filterYear", "id"])
data class ModelEntity(
  val id: Int,
  val makeId: Int,
  val name: String,
  val filterYear: Int = ALL_MODEL_YEARS,
)

enum class FavoriteType { MAKE, MODEL }

// Makes have no year, so they use ALL_MODEL_YEARS. A model is saved once per year it was viewed under.
@Entity(tableName = "favorites", primaryKeys = ["type", "itemId", "year"])
data class FavoriteEntity(
  val type: FavoriteType,
  val itemId: Int,
  val year: Int = ALL_MODEL_YEARS,
)

@Dao
interface MakeDao {
  @Query("SELECT * FROM makes ORDER BY name COLLATE NOCASE, id")
  fun observeMakes(): Flow<List<MakeEntity>>

  @Query(
    """
    SELECT * FROM makes
    WHERE name LIKE '%' || replace(replace(replace(:query, '!', '!!'), '%', '!%'), '_', '!_') || '%'
      ESCAPE '!'
    ORDER BY name COLLATE NOCASE, id
    """
  )
  fun searchMakes(query: String): Flow<List<MakeEntity>>

  @Upsert
  suspend fun upsertMakes(makes: List<MakeEntity>)
}

@Dao
interface ModelDao {
  @Query(
    """
    SELECT * FROM models WHERE makeId = :makeId AND filterYear = :filterYear
    ORDER BY name COLLATE NOCASE, id
    """
  )
  fun observeModels(makeId: Int, filterYear: Int = ALL_MODEL_YEARS): Flow<List<ModelEntity>>

  @Upsert
  suspend fun upsertModels(models: List<ModelEntity>)
}

@Dao
interface FavoriteDao {
  @Query("SELECT * FROM favorites ORDER BY type, itemId")
  fun observeFavorites(): Flow<List<FavoriteEntity>>

  @Query(
    """
    SELECT make.* FROM favorites AS favorite
    JOIN makes AS make ON make.id = favorite.itemId
    WHERE favorite.type = :type
    ORDER BY make.name COLLATE NOCASE, make.id
    """
  )
  fun observeFavoriteMakes(type: FavoriteType): Flow<List<MakeEntity>>

  // A model can have several cache rows, so pick one consistently for each favorite year.
  @Query(
    """
    SELECT model.* FROM favorites AS favorite
    JOIN models AS model ON model.rowid = (
      SELECT cached.rowid FROM models AS cached
      WHERE cached.id = favorite.itemId AND cached.filterYear = favorite.year
      ORDER BY cached.makeId
      LIMIT 1
    )
    WHERE favorite.type = :type
    ORDER BY model.name COLLATE NOCASE, model.id, model.filterYear
    """
  )
  fun observeFavoriteModels(type: FavoriteType): Flow<List<ModelEntity>>

  @Upsert
  suspend fun upsertFavorite(favorite: FavoriteEntity)

  @Query("DELETE FROM favorites WHERE type = :type AND itemId = :itemId AND year = :year")
  suspend fun removeFavorite(type: FavoriteType, itemId: Int, year: Int)
}

@Database(
  entities = [MakeEntity::class, ModelEntity::class, FavoriteEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class GarageDatabase : RoomDatabase() {
  abstract fun makeDao(): MakeDao
  abstract fun modelDao(): ModelDao
  abstract fun favoriteDao(): FavoriteDao
}

// Favorites gained a year column. Existing model favorites take the year of the cache row
// they already displayed, and make favorites take ALL_MODEL_YEARS.
val MIGRATION_1_2 = object : Migration(1, 2) {
  override fun migrate(db: SupportSQLiteDatabase) {
    db.execSQL("ALTER TABLE favorites RENAME TO favorites_v1")
    db.execSQL(
      """
      CREATE TABLE favorites (
        type TEXT NOT NULL,
        itemId INTEGER NOT NULL,
        year INTEGER NOT NULL,
        PRIMARY KEY(type, itemId, year)
      )
      """.trimIndent()
    )
    db.execSQL(
      """
      INSERT INTO favorites (type, itemId, year)
      SELECT favorite.type, favorite.itemId,
        CASE WHEN favorite.type = 'MODEL' THEN COALESCE((
          SELECT cached.filterYear FROM models AS cached
          WHERE cached.id = favorite.itemId
          ORDER BY cached.filterYear, cached.makeId
          LIMIT 1
        ), $ALL_MODEL_YEARS) ELSE $ALL_MODEL_YEARS END
      FROM favorites_v1 AS favorite
      """.trimIndent()
    )
    db.execSQL("DROP TABLE favorites_v1")
  }
}

fun MakeEntity.toDomain(): Make = Make(id = id, name = name)

// Unfiltered rows (ALL_MODEL_YEARS) have no year to show, so they map to null.
fun ModelEntity.toDomain(): VehicleModel = VehicleModel(
  id = id,
  makeId = makeId,
  name = name,
  year = filterYear.takeIf { it != ALL_MODEL_YEARS },
)
