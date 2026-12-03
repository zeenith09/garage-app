package io.github.zeenith09.garage.domain

data class Make(val id: Int, val name: String)

// The year is the filter the model was viewed under. Null means no year was stored.
data class VehicleModel(val id: Int, val makeId: Int, val name: String, val year: Int? = null)

// A model is favorited per year, so the same model id can appear under several keys.
data class FavoriteModelKey(val modelId: Int, val year: Int?)
