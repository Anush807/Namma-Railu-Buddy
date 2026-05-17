package com.nammarailu.buddy.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.nammarailu.buddy.data.model.Station
import com.nammarailu.buddy.data.model.Train
import com.nammarailu.buddy.data.repository.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class StationDashboardViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val stationId: String = checkNotNull(savedStateHandle["stationId"])

    private val _station = MutableStateFlow<Station?>(StationRepository.getStationById(stationId))
    val station: StateFlow<Station?> = _station.asStateFlow()

    private val _trains = MutableStateFlow<List<Train>>(StationRepository.getTrainsForStation(stationId))
    val trains: StateFlow<List<Train>> = _trains.asStateFlow()

    private val _uiState = MutableStateFlow(StationDashboardUiState())
    val uiState: StateFlow<StationDashboardUiState> = _uiState.asStateFlow()

    fun onRefresh() {
        // Re-fetch trains - in production this would call an API
        _trains.value = StationRepository.getTrainsForStation(stationId)
    }
}

data class StationDashboardUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)
