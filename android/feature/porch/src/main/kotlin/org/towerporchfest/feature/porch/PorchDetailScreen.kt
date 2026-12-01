package org.towerporchfest.feature.porch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.MutableCreationExtras
import org.towerporchfest.model.PorchPerformance
import org.towerporchfest.ui.PreviewData
import org.towerporchfest.ui.PreviewSurface
import org.towerporchfest.ui.injectedViewModel
import org.towerporchfest.ui.R as UiR

/**
 * The detail view model for [porchId], in the current view model scope. Shared by the full page
 * and the map's sheet, which each give it a scope of their own.
 */
@Composable
fun porchDetailViewModel(porchId: String): PorchDetailViewModel =
    injectedViewModel(key = porchId, extras = MutableCreationExtras().apply { set(PorchDetailViewModel.PorchId, porchId) })

/** A porch's full page. */
@Composable
fun PorchDetailScreen(porchId: String, onBack: () -> Unit, modifier: Modifier = Modifier, viewModel: PorchDetailViewModel = porchDetailViewModel(porchId)) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    PorchDetailPage(state = state, onBack = onBack, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PorchDetailPage(state: PorchDetailUiState, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(state.porch?.label.orEmpty()) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(painterResource(UiR.drawable.ic_arrow_back), contentDescription = "Back") }
                },
            )
        },
    ) { padding ->
        PorchDetailContent(state = state, showTitle = false, modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()))
    }
}

/** Porch details without any screen chrome, so the map's bottom sheet can show the same content. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PorchDetailContent(state: PorchDetailUiState, showTitle: Boolean, modifier: Modifier = Modifier) {
    val porch = state.porch
    if (porch == null) {
        // Either the database hasn't answered yet, or a sync took this porch off the schedule.
        Box(modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
            if (state.isMissing) {
                Text("This porch is no longer on the schedule.", textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                CircularProgressIndicator()
            }
        }
        return
    }
    Column(modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showTitle) Text(porch.label, style = MaterialTheme.typography.headlineSmall)
        Text(
            listOf(porch.streetAddress, porch.city).filter { it.isNotBlank() }.joinToString(", "),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (porch.amenities.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                porch.amenities.forEach { amenity -> AmenityTag(amenity.label) }
            }
        }
        if (porch.details.isNotBlank()) Text(porch.details)
        porch.sponsorName?.let {
            Text("Sponsored by $it", style = MaterialTheme.typography.labelLarge)
        }

        Text("Performances", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        if (state.performances.isEmpty()) {
            Text("No performances scheduled here.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        state.performances.forEach { performance ->
            HorizontalDivider()
            PerformanceBlock(performance)
        }
    }
}

/** A label, not a control: a chip would announce itself as a button that does nothing. */
@Composable
private fun AmenityTag(label: String, modifier: Modifier = Modifier) {
    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp), modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
    }
}

@Composable
private fun PerformanceBlock(performance: PorchPerformance, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(performance.timeRange, style = MaterialTheme.typography.labelMedium)
        Text(performance.performerName, style = MaterialTheme.typography.titleSmall)
        if (performance.genres.isNotEmpty()) {
            Text(performance.genres, style = MaterialTheme.typography.bodySmall)
        }
        if (performance.performerBio.isNotBlank()) {
            Text(performance.performerBio, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@PreviewLightDark
@Composable
private fun PorchDetailPreview() {
    PreviewSurface { PorchDetailPage(PorchDetailUiState(isLoading = false, PreviewData.porch, PreviewData.performances), onBack = {}) }
}

@PreviewLightDark
@Composable
private fun PorchDetailMissingPreview() {
    PreviewSurface { PorchDetailPage(PorchDetailUiState(isLoading = false), onBack = {}) }
}
