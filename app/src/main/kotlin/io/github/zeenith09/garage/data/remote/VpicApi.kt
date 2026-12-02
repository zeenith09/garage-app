package io.github.zeenith09.garage.data.remote

import io.github.zeenith09.garage.data.remote.dto.MakeDto
import io.github.zeenith09.garage.data.remote.dto.ModelDto
import io.github.zeenith09.garage.data.remote.dto.VpicResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface VpicApi {
  @GET("getallmakes?format=json")
  suspend fun getAllMakes(): VpicResponse<MakeDto>

  @GET("GetModelsForMake/{make}?format=json")
  suspend fun getModelsForMake(@Path("make") make: String): VpicResponse<ModelDto>

  @GET("GetModelsForMakeYear/make/{make}/modelyear/{year}?format=json")
  suspend fun getModelsForMakeYear(
    @Path("make") make: String,
    @Path("year") year: Int,
  ): VpicResponse<ModelDto>
}
