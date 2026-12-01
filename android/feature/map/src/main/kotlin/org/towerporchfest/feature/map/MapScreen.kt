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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.towerporchfest.feature.map.MapViewModel
import org.towerporchfest.feature.porch.PorchDetailContent
import org.towerporchfest.feature.porch.porchDetailViewModel
import org.towerporchfest.map.FestivalMap
import org.towerporchfest.ui.injectedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MapScreen(
    mapStyleUrl: String,
    onOpenPorch: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapViewModel = injectedViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.refresh() }

    FestivalMap(
        pins = state.pins,
        selectedPorchId = state.selectedPorchId,
        onPinClick = viewModel::selectPorch,
        onMapClick = { viewModel.selectPorch(null) },
        styleUrl = mapStyleUrl,
        modifier = modifier.fillMaxSize(),
    )

    state.selectedPorchId?.let { porchId ->
        ModalBottomSheet(onDismissRequest = { viewModel.selectPorch(null) }) {
            val detailViewModel = porchDetailViewModel(porchId, keyPrefix = "sheet:")
            val detail by detailViewModel.state.collectAsStateWithLifecycle()
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PorchDetailContent(state = detail, showTitle = true)
                TextButton(
                    onClick = {
                        viewModel.selectPorch(null)
                        onOpenPorch(porchId)
                    },
                    modifier = Modifier.align(Alignment.End).padding(horizontal = 8.dp),
                ) { Text("Open full page") }
            }
        }
    }
}
