package com.nammarailu.buddy.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.nammarailu.buddy.data.model.Coach
import com.nammarailu.buddy.data.model.Train
import com.nammarailu.buddy.data.repository.StationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CoachPositionViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val trainId: String = checkNotNull(savedStateHandle["trainId"])

    private val _train = MutableStateFlow<Train?>(
        StationRepository.sampleTrains.find { it.id == trainId }
    )
    val train: StateFlow<Train?> = _train.asStateFlow()

    val coaches: StateFlow<List<Coach>> = MutableStateFlow(
        _train.value?.coachLayout?.sortedBy { it.position } ?: emptyList()
    )

    val generalCoachInfo: String
        get() {
            val generalCoaches = _train.value?.coachLayout
                ?.filter { it.type.name == "GENERAL" }
                ?.sortedBy { it.position }
            return if (generalCoaches.isNullOrEmpty()) {
                "No General Coaches"
            } else {
                val positions = generalCoaches.map { it.position }
                "General coaches at positions: ${positions.joinToString(", ")}"
            }
        }

    val ladiesCoachInfo: String
        get() {
            val ladiesCoach = _train.value?.coachLayout?.find { it.type.name == "LADIES" }
            return ladiesCoach?.let {
                "Ladies coach at position ${it.position} (${
                    if (it.position <= 3) "near front/engine" else "towards rear"
                })"
            } ?: "No Ladies Coach"
        }
}
