package com.nammarailu.buddy.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nammarailu.buddy.data.model.Station
import com.nammarailu.buddy.data.repository.StationRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.stateIn

@OptIn(FlowPreview::class)
class HomeViewModel : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val stations: StateFlow<List<Station>> = _searchQuery
        .debounce(300L)
        .combine(MutableStateFlow(StationRepository.stations)) { query, allStations ->
            if (query.isBlank()) allStations
            else {
                val lowered = query.lowercase()
                allStations.filter {
                    it.name.lowercase().contains(lowered) ||
                            it.code.lowercase().contains(lowered) ||
                            it.division.lowercase().contains(lowered)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = StationRepository.stations
        )

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun clearSearch() {
        _searchQuery.value = ""
    }
}
