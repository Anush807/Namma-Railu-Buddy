package com.nammarailu.buddy.data.repository

import com.google.firebase.database.*
import com.nammarailu.buddy.data.model.DelayReport
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository for Firebase-backed train delay crowdsourcing.
 */
object DelayReportRepository {

    private val database: DatabaseReference by lazy {
        FirebaseDatabase.getInstance().reference.child("delay_reports")
    }

    /**
     * Submit a new delay report
     */
    suspend fun submitReport(report: DelayReport): Result<String> {
        return try {
            val key = database.push().key ?: return Result.failure(Exception("Failed to generate key"))
            val reportWithId = report.copy(id = key)
            database.child(key).setValue(reportWithId.toMap()).await()
            Result.success(key)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Confirm an existing delay report (increment confirmation count)
     */
    suspend fun confirmReport(reportId: String): Result<Unit> {
        return try {
            database.child(reportId).child("confirmations")
                .runTransaction(object : Transaction.Handler {
                    override fun doTransaction(data: MutableData): Transaction.Result {
                        val currentCount = data.getValue(Int::class.java) ?: 0
                        data.value = currentCount + 1
                        return Transaction.success(data)
                    }

                    override fun onComplete(
                        error: DatabaseError?,
                        committed: Boolean,
                        snapshot: DataSnapshot?
                    ) {
                        // Handle completion
                    }
                })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get real-time delay reports for a station
     */
    fun getReportsForStation(stationId: String): Flow<List<DelayReport>> = callbackFlow {
        val query = database
            .orderByChild("stationId")
            .equalTo(stationId)

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val reports = mutableListOf<DelayReport>()
                for (child in snapshot.children) {
                    child.getValue(DelayReport::class.java)?.let { report ->
                        // Only show reports from last 60 minutes
                        if (System.currentTimeMillis() - report.timestamp < 60 * 60 * 1000) {
                            reports.add(report)
                        }
                    }
                }
                trySend(reports.sortedByDescending { it.timestamp })
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }
}
