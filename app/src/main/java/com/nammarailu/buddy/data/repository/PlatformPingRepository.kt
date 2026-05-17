package com.nammarailu.buddy.data.repository

import com.google.firebase.database.*
import com.nammarailu.buddy.data.model.PlatformPing
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Repository for Firebase-backed Platform Ping crowdsourcing.
 */
object PlatformPingRepository {

    private val database: DatabaseReference by lazy {
        FirebaseDatabase.getInstance().reference.child("platform_pings")
    }

    /**
     * Submit a new platform ping
     */
    suspend fun submitPing(ping: PlatformPing): Result<String> {
        return try {
            val key = database.push().key ?: return Result.failure(Exception("Failed to generate key"))
            val pingWithId = ping.copy(id = key)
            database.child(key).setValue(pingWithId.toMap()).await()
            Result.success(key)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Confirm an existing platform ping (increment confirmation count)
     */
    suspend fun confirmPing(pingId: String): Result<Unit> {
        return try {
            database.child(pingId).child("confirmations")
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
     * Get real-time platform pings for a station
     */
    fun getPingsForStation(stationId: String): Flow<List<PlatformPing>> = callbackFlow {
        val query = database
            .orderByChild("stationId")
            .equalTo(stationId)

        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val pings = mutableListOf<PlatformPing>()
                for (child in snapshot.children) {
                    child.getValue(PlatformPing::class.java)?.let { ping ->
                        // Only show pings from last 30 minutes
                        if (System.currentTimeMillis() - ping.timestamp < 30 * 60 * 1000) {
                            pings.add(ping)
                        }
                    }
                }
                trySend(pings.sortedByDescending { it.timestamp })
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }

        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }
}
