package org.towerporchfest.feature.map

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.towerporchfest.feature.porch.PorchDetailContent
import org.towerporchfest.feature.porch.porchDetailViewModel
import org.towerporchfest.map.FestivalMap
import org.towerporchfest.ui.ScopedViewModels
import org.towerporchfest.ui.injectedViewModel

/** The Map tab: every porch as a pin, and a sheet with the selected porch's details. */
@Composable
fun MapScreen(mapStyleUrl: String, onOpenPorch: (String) -> Unit, modifier: Modifier = Modifier, viewModel: MapViewModel = injectedViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    MapContent(state = state, actions = viewModel, mapStyleUrl = mapStyleUrl, onOpenPorch = onOpenPorch, modifier = modifier)
}

// No preview: the map view needs a device to draw.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MapContent(state: MapUiState, actions: MapActions, mapStyleUrl: String, onOpenPorch: (String) -> Unit, modifier: Modifier = Modifier) {
    FestivalMap(
        pins = state.pins,
        selectedPorchId = state.selectedPorchId,
        onPinClick = actions::selectPorch,
        onMapClick = { actions.selectPorch(null) },
        styleUrl = mapStyleUrl,
        modifier = modifier.fillMaxSize(),
    )

    state.selectedPorchId?.let { porchId ->
        ModalBottomSheet(onDismissRequest = { actions.selectPorch(null) }) {
            // The sheet's view model lives exactly as long as the sheet shows this porch.
            ScopedViewModels(key = porchId) {
                val detail by porchDetailViewModel(porchId).state.collectAsStateWithLifecycle()
                Column(
                    Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PorchDetailContent(state = detail, showTitle = true)
                    if (!detail.isMissing) {
                        TextButton(
                            onClick = {
                                actions.selectPorch(null)
                                onOpenPorch(porchId)
                            },
                            modifier = Modifier.align(Alignment.End).padding(horizontal = 8.dp),
                        ) { Text("Open full page") }
                    }
                }
            }
        }
    }
}
