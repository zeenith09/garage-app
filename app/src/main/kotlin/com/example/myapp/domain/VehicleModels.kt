package com.example.myapp.domain

data class Make(val id: Int, val name: String)

data class VehicleModel(val id: Int, val makeId: Int, val name: String)
