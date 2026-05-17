package com.nammarailu.buddy.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammarailu.buddy.data.model.Station
import com.nammarailu.buddy.data.repository.StationRepository
import com.nammarailu.buddy.service.LocationAlarmService
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class DestinationAlarmViewModel : ViewModel() {

    private val _selectedStation = MutableStateFlow<Station?>(null)
    val selectedStation: StateFlow<Station?> = _selectedStation.asStateFlow()

    private val _isAlarmActive = MutableStateFlow(LocationAlarmService.isServiceRunning())
    val isAlarmActive: StateFlow<Boolean> = _isAlarmActive.asStateFlow()

    private val _radiusKm = MutableStateFlow(5f)
    val radiusKm: StateFlow<Float> = _radiusKm.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showStationPicker = MutableStateFlow(false)
    val showStationPicker: StateFlow<Boolean> = _showStationPicker.asStateFlow()

    private val _filteredStations = MutableStateFlow(StationRepository.stations)
    val filteredStations: StateFlow<List<Station>> = _filteredStations.asStateFlow()

    private var searchJob: Job? = null

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(200L)
            _filteredStations.value = StationRepository.searchStations(query)
        }
    }

    fun onStationSelected(station: Station) {
        _selectedStation.value = station
        _showStationPicker.value = false
        _searchQuery.value = ""
        _filteredStations.value = StationRepository.stations
    }

    fun onRadiusChanged(radius: Float) {
        _radiusKm.value = radius
    }

    fun toggleStationPicker() {
        _showStationPicker.value = !_showStationPicker.value
    }

    fun startAlarm(context: Context) {
        val station = _selectedStation.value ?: return
        LocationAlarmService.startAlarm(
            context = context,
            stationName = station.name,
            destLat = station.latitude,
            destLng = station.longitude,
            radiusKm = _radiusKm.value
        )
        _isAlarmActive.value = true
    }

    fun stopAlarm(context: Context) {
        LocationAlarmService.stopAlarm(context)
        _isAlarmActive.value = false
    }

    fun refreshAlarmState() {
        _isAlarmActive.value = LocationAlarmService.isServiceRunning()
    }
}
