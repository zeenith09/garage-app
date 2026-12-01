package com.example.myapp.di

import android.content.Context
import androidx.room.Room
import com.example.myapp.data.local.FavoriteDao
import com.example.myapp.data.local.GarageDatabase
import com.example.myapp.data.local.MakeDao
import com.example.myapp.data.local.ModelDao
import com.example.myapp.data.repository.RoomVehicleRepository
import com.example.myapp.data.repository.VehicleRepository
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
      Room.databaseBuilder(context, GarageDatabase::class.java, "garage.db").build()

    @Provides
    fun provideMakeDao(database: GarageDatabase): MakeDao = database.makeDao()

    @Provides
    fun provideModelDao(database: GarageDatabase): ModelDao = database.modelDao()

    @Provides
    fun provideFavoriteDao(database: GarageDatabase): FavoriteDao = database.favoriteDao()
  }
}
