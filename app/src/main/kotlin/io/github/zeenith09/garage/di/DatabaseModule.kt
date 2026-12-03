package io.github.zeenith09.garage.di

import android.content.Context
import androidx.room.Room
import io.github.zeenith09.garage.data.local.FavoriteDao
import io.github.zeenith09.garage.data.local.MIGRATION_1_2
import io.github.zeenith09.garage.data.local.GarageDatabase
import io.github.zeenith09.garage.data.local.MakeDao
import io.github.zeenith09.garage.data.local.ModelDao
import io.github.zeenith09.garage.data.repository.RoomVehicleRepository
import io.github.zeenith09.garage.data.repository.VehicleRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DatabaseModule {
  @Binds
  abstract fun bindVehicleRepository(implementation: RoomVehicleRepository): VehicleRepository

  companion object {
    @Provides
    @Singleton
    fun provideGarageDatabase(@ApplicationContext context: Context): GarageDatabase =
      Room.databaseBuilder(context, GarageDatabase::class.java, "garage.db")
        .addMigrations(MIGRATION_1_2)
        .build()

    @Provides
    fun provideMakeDao(database: GarageDatabase): MakeDao = database.makeDao()

    @Provides
    fun provideModelDao(database: GarageDatabase): ModelDao = database.modelDao()

    @Provides
    fun provideFavoriteDao(database: GarageDatabase): FavoriteDao = database.favoriteDao()
  }
}
