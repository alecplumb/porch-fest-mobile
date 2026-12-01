package org.towerporchfest.feature.porch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.towerporchfest.data.EventRepository
import org.towerporchfest.model.Porch
import org.towerporchfest.model.PorchPerformance

data class PorchDetailUiState(
    /** True until the database has answered once. */
    val isLoading: Boolean = true,
    /** Null while loading, or when the porch is not in the database: a sync removed it. */
    val porch: Porch? = null,
    val performances: List<PorchPerformance> = emptyList(),
) {
    /** The porch was looked for and is not there, as opposed to not looked for yet. */
    val isMissing: Boolean get() = !isLoading && porch == null
}

class PorchDetailViewModel(
    porchId: String,
    repository: EventRepository,
) : ViewModel() {
    val state: StateFlow<PorchDetailUiState> =
        combine(repository.porch(porchId), repository.performancesAt(porchId)) { porch, performances -> PorchDetailUiState(isLoading = false, porch, performances) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PorchDetailUiState())

    /** Creation-extras key under which a caller passes the porch to show. */
    object PorchId : CreationExtras.Key<String>
}
