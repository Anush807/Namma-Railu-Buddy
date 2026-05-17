package com.nammarailu.buddy.data.model

data class Station(
    val id: String,
    val name: String,
    val code: String,
    val latitude: Double,
    val longitude: Double,
    val zone: String = "SWR",           // South Western Railway
    val division: String = "Mysuru",
    val platforms: Int = 2
)
