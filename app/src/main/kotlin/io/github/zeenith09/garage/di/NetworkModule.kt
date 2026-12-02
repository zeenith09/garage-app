package io.github.zeenith09.garage.di

import io.github.zeenith09.garage.BuildConfig
import io.github.zeenith09.garage.data.remote.VpicApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
  @Provides
  @Singleton
  fun provideVpicApi(): VpicApi {
    val client = OkHttpClient.Builder()
    if (BuildConfig.DEBUG) {
      val logging = HttpLoggingInterceptor()
      logging.level = HttpLoggingInterceptor.Level.BASIC
      client.addInterceptor(logging)
    }

    val json = Json { ignoreUnknownKeys = true }
    return Retrofit.Builder()
      .baseUrl("https://vpic.nhtsa.dot.gov/api/vehicles/")
      .client(client.build())
      .addConverterFactory(json.asConverterFactory(MediaType.get("application/json")))
      .build()
      .create(VpicApi::class.java)
  }
}
