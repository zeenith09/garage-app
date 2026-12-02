package io.github.zeenith09.garage.domain

data class Make(val id: Int, val name: String)

data class VehicleModel(val id: Int, val makeId: Int, val name: String)
