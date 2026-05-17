package com.nammarailu.buddy.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammarailu.buddy.data.model.DelayReport
import com.nammarailu.buddy.data.repository.DelayReportRepository
import com.nammarailu.buddy.data.repository.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.UUID

class DelayReportViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val stationId: String = checkNotNull(savedStateHandle["stationId"])

    val station = StationRepository.getStationById(stationId)
    val trains = StationRepository.getTrainsForStation(stationId)

    private val _reports = MutableStateFlow<List<DelayReport>>(getSampleReports())
    val reports: StateFlow<List<DelayReport>> = _reports.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _submissionState = MutableStateFlow<SubmissionState>(SubmissionState.Idle)
    val submissionState: StateFlow<SubmissionState> = _submissionState.asStateFlow()

    // Track which report IDs have been confirmed by this user
    private val confirmedReportIds = mutableSetOf<String>()

    init {
        observeFirebaseReports()
    }

    private fun observeFirebaseReports() {
        viewModelScope.launch {
            DelayReportRepository.getReportsForStation(stationId)
                .catch {
                    // Fallback to sample data if Firebase not configured
                    _reports.value = getSampleReports()
                }
                .collect { reports ->
                    _reports.value = reports
                }
        }
    }

    fun submitReport(trainNumber: String, trainName: String, delayMinutes: Int) {
        viewModelScope.launch {
            _submissionState.value = SubmissionState.Loading
            val report = DelayReport(
                trainNumber = trainNumber,
                trainName = trainName,
                stationId = stationId,
                delayMinutes = delayMinutes,
                confirmations = 1,
                reportedBy = "user_${System.currentTimeMillis() % 10000}"
            )
            try {
                val result = DelayReportRepository.submitReport(report)
                if (result.isSuccess) {
                    _submissionState.value = SubmissionState.Success
                } else {
                    _reports.value = listOf(report.copy(id = UUID.randomUUID().toString())) + _reports.value
                    _submissionState.value = SubmissionState.Success
                }
            } catch (e: Exception) {
                _reports.value = listOf(report.copy(id = UUID.randomUUID().toString())) + _reports.value
                _submissionState.value = SubmissionState.Success
            }
        }
    }

    fun confirmReport(reportId: String) {
        if (confirmedReportIds.contains(reportId)) return
        confirmedReportIds.add(reportId)

        // Optimistic update
        _reports.value = _reports.value.map {
            if (it.id == reportId) it.copy(confirmations = it.confirmations + 1) else it
        }

        viewModelScope.launch {
            try {
                DelayReportRepository.confirmReport(reportId)
            } catch (e: Exception) {
                // Local update already applied
            }
        }
    }

    fun isConfirmed(reportId: String) = confirmedReportIds.contains(reportId)

    fun resetSubmissionState() {
        _submissionState.value = SubmissionState.Idle
    }

    private fun getSampleReports(): List<DelayReport> = listOf(
        DelayReport(
            id = "delay_1",
            trainNumber = "56201",
            trainName = "MYS-SBC Passenger",
            stationId = stationId,
            delayMinutes = 15,
            confirmations = 4,
            reportedBy = "user_1234",
            timestamp = System.currentTimeMillis() - 10 * 60 * 1000
        ),
        DelayReport(
            id = "delay_2",
            trainNumber = "66524",
            trainName = "MYS-YNK MEMU",
            stationId = stationId,
            delayMinutes = 30,
            confirmations = 7,
            reportedBy = "user_5678",
            timestamp = System.currentTimeMillis() - 25 * 60 * 1000
        )
    )
}
