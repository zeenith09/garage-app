package io.github.zeenith09.garage.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VpicResponse<T>(
  @SerialName("Count") val count: Int,
  @SerialName("Message") val message: String,
  @SerialName("Results") val results: List<T>,
)

@Serializable
data class MakeDto(
  @SerialName("Make_ID") val makeId: Int,
  @SerialName("Make_Name") val makeName: String,
)

@Serializable
data class ModelDto(
  @SerialName("Make_ID") val makeId: Int,
  @SerialName("Make_Name") val makeName: String,
  @SerialName("Model_ID") val modelId: Int,
  @SerialName("Model_Name") val modelName: String,
)
