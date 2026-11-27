package com.example.myapp.data.remote

import com.example.myapp.data.remote.dto.MakeDto
import com.example.myapp.data.remote.dto.ModelDto
import com.example.myapp.data.remote.dto.VpicResponse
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
