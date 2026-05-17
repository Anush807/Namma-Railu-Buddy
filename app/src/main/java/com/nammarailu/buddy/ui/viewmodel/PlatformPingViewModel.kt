package com.nammarailu.buddy.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammarailu.buddy.data.model.PlatformPing
import com.nammarailu.buddy.data.repository.PlatformPingRepository
import com.nammarailu.buddy.data.repository.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.UUID

class PlatformPingViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val stationId: String = checkNotNull(savedStateHandle["stationId"])

    val station = StationRepository.getStationById(stationId)
    val trains = StationRepository.getTrainsForStation(stationId)

    private val _pings = MutableStateFlow<List<PlatformPing>>(getSamplePings())
    val pings: StateFlow<List<PlatformPing>> = _pings.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _submissionState = MutableStateFlow<SubmissionState>(SubmissionState.Idle)
    val submissionState: StateFlow<SubmissionState> = _submissionState.asStateFlow()

    // Track which ping IDs have been confirmed by this user
    private val confirmedPingIds = mutableSetOf<String>()

    init {
        observeFirebasePings()
    }

    private fun observeFirebasePings() {
        viewModelScope.launch {
            PlatformPingRepository.getPingsForStation(stationId)
                .catch {
                    // Fallback to sample data if Firebase not configured
                    _pings.value = getSamplePings()
                }
                .collect { pings ->
                    _pings.value = pings
                }
        }
    }

    fun submitPing(trainNumber: String, trainName: String, platformNumber: Int) {
        viewModelScope.launch {
            _submissionState.value = SubmissionState.Loading
            val ping = PlatformPing(
                trainNumber = trainNumber,
                trainName = trainName,
                stationId = stationId,
                platformNumber = platformNumber,
                confirmations = 1,
                reportedBy = "user_${System.currentTimeMillis() % 10000}"
            )
            try {
                val result = PlatformPingRepository.submitPing(ping)
                if (result.isSuccess) {
                    _submissionState.value = SubmissionState.Success
                } else {
                    // Add to local list as fallback
                    _pings.value = listOf(ping.copy(id = UUID.randomUUID().toString())) + _pings.value
                    _submissionState.value = SubmissionState.Success
                }
            } catch (e: Exception) {
                _pings.value = listOf(ping.copy(id = UUID.randomUUID().toString())) + _pings.value
                _submissionState.value = SubmissionState.Success
            }
        }
    }

    fun confirmPing(pingId: String) {
        if (confirmedPingIds.contains(pingId)) return
        confirmedPingIds.add(pingId)

        // Optimistic update
        _pings.value = _pings.value.map {
            if (it.id == pingId) it.copy(confirmations = it.confirmations + 1) else it
        }

        viewModelScope.launch {
            try {
                PlatformPingRepository.confirmPing(pingId)
            } catch (e: Exception) {
                // Local update already applied; silently ignore remote error
            }
        }
    }

    fun isConfirmed(pingId: String) = confirmedPingIds.contains(pingId)

    fun resetSubmissionState() {
        _submissionState.value = SubmissionState.Idle
    }

    private fun getSamplePings(): List<PlatformPing> = listOf(
        PlatformPing(
            id = "sample_1",
            trainNumber = "56201",
            trainName = "MYS-SBC Passenger",
            stationId = stationId,
            platformNumber = 2,
            confirmations = 5,
            reportedBy = "user_1234",
            timestamp = System.currentTimeMillis() - 5 * 60 * 1000
        ),
        PlatformPing(
            id = "sample_2",
            trainNumber = "66523",
            trainName = "YNK-MYS MEMU",
            stationId = stationId,
            platformNumber = 1,
            confirmations = 3,
            reportedBy = "user_5678",
            timestamp = System.currentTimeMillis() - 12 * 60 * 1000
        ),
        PlatformPing(
            id = "sample_3",
            trainNumber = "56277",
            trainName = "SBC-TK DEMU",
            stationId = stationId,
            platformNumber = 3,
            confirmations = 1,
            reportedBy = "user_9012",
            timestamp = System.currentTimeMillis() - 20 * 60 * 1000
        )
    )
}

sealed class SubmissionState {
    data object Idle : SubmissionState()
    data object Loading : SubmissionState()
    data object Success : SubmissionState()
    data class Error(val message: String) : SubmissionState()
}
