package com.nammarailu.buddy.data.model

data class PlatformPing(
    val id: String = "",
    val trainNumber: String = "",
    val trainName: String = "",
    val stationId: String = "",
    val platformNumber: Int = 1,
    val confirmations: Int = 0,
    val reportedBy: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isActive: Boolean = true
) {
    // No-arg constructor required for Firebase
    constructor() : this(id = "")

    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "trainNumber" to trainNumber,
        "trainName" to trainName,
        "stationId" to stationId,
        "platformNumber" to platformNumber,
        "confirmations" to confirmations,
        "reportedBy" to reportedBy,
        "timestamp" to timestamp,
        "isActive" to isActive
    )
}
