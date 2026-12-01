package org.towerporchfest.feature.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.towerporchfest.data.EventRepository
import org.towerporchfest.model.MapPin

data class MapUiState(
    val pins: List<MapPin> = emptyList(),
    /** Porch whose pin is selected, if any. */
    val selectedPorchId: String? = null,
)

/** What the user can do on the map. The view model implements it; a preview passes a no-op. */
interface MapActions {
    /** Pass null to clear the selection. */
    fun selectPorch(porchId: String?)
}

class MapViewModel(repository: EventRepository) :
    ViewModel(),
    MapActions {
    private val selectedPorchId = MutableStateFlow<String?>(null)

    val state: StateFlow<MapUiState> =
        combine(repository.mapPins(), selectedPorchId) { pins, selected ->
            // Drop the selection if a sync removed that porch.
            MapUiState(pins, selected?.takeIf { id -> pins.any { it.porchId == id } })
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MapUiState())

    override fun selectPorch(porchId: String?) = selectedPorchId.update { porchId }
}
