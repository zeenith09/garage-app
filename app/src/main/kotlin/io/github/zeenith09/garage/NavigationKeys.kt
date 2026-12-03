package io.github.zeenith09.garage

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed class GarageRoute : NavKey {
  @Serializable
  data object Makes : GarageRoute()

  @Serializable
  data class Models(val makeName: String, val makeId: Int) : GarageRoute()

  @Serializable
  data object Favorites : GarageRoute()

  @Serializable
  data object About : GarageRoute()
}
