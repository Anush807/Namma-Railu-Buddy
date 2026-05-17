package com.nammarailu.buddy.data.model

/**
 * Represents a crowdsourced delay report for a train.
 */
data class DelayReport(
    val id: String = "",
    val trainNumber: String = "",
    val trainName: String = "",
    val stationId: String = "",
    val delayMinutes: Int = 0,
    val reportedBy: String = "",
    val confirmations: Int = 0,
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
        "delayMinutes" to delayMinutes,
        "reportedBy" to reportedBy,
        "confirmations" to confirmations,
        "timestamp" to timestamp,
        "isActive" to isActive
    )
}
