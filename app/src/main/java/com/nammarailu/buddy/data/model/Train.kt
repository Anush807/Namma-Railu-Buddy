package com.nammarailu.buddy.data.model

data class Train(
    val id: String,
    val number: String,
    val name: String,
    val departureTime: String,
    val arrivalTime: String,
    val fromStation: String,
    val toStation: String,
    val trainType: TrainType = TrainType.PASSENGER,
    val coachLayout: List<Coach> = emptyList(),
    val status: TrainStatus = TrainStatus.ON_TIME
)

enum class TrainType {
    PASSENGER, EXPRESS, MEMU, DEMU
}

enum class TrainStatus {
    ON_TIME, DELAYED, CANCELLED, ARRIVED
}
