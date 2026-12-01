package org.towerporchfest.feature.schedule

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.towerporchfest.data.SyncStatus
import org.towerporchfest.feature.schedule.ScheduleUiState
import org.towerporchfest.feature.schedule.ScheduleViewModel
import org.towerporchfest.model.Genre
import org.towerporchfest.model.ScheduleItem
import org.towerporchfest.model.ScheduleSection
import org.towerporchfest.ui.PreviewData
import org.towerporchfest.ui.PreviewSurface
import org.towerporchfest.ui.injectedViewModel
import java.text.DateFormat
import java.util.Date

/** The Schedule tab: every performance in time order, with search, genre filters and pull to refresh. */
@Composable
fun ScheduleScreen(onPorchClick: (String) -> Unit, modifier: Modifier = Modifier, viewModel: ScheduleViewModel = injectedViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ScheduleContent(state = state, actions = viewModel, onPorchClick = onPorchClick, modifier = modifier)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun ScheduleContent(state: ScheduleUiState, actions: ScheduleActions, onPorchClick: (String) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        OutlinedTextField(
            value = state.search,
            onValueChange = actions::setSearch,
            placeholder = { Text("Search bands, porches, streets") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        )
        if (state.genres.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(state.genres, key = { it.id }) { genre ->
                    FilterChip(
                        selected = state.selectedGenre == genre,
                        // Tapping the selected genre again clears the filter.
                        onClick = { actions.selectGenre(if (state.selectedGenre == genre) null else genre) },
                        label = { Text(genre.name) },
                    )
                }
            }
        }
        SyncBanner(state)

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = actions::refresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            LazyColumn(Modifier.fillMaxSize()) {
                state.sections.forEach { section ->
                    stickyHeader(key = "time-${section.startMinute}") {
                        Surface(color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                section.title,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                    }
                    items(section.items, key = { it.performanceId }) { item ->
                        ScheduleRow(item, onClick = { onPorchClick(item.porchId) })
                        HorizontalDivider()
                    }
                }
                if (state.sections.isEmpty()) {
                    item(key = "empty") { EmptyMessage(state, Modifier.fillParentMaxSize()) }
                }
            }
        }
    }
}

@Composable
private fun ScheduleRow(item: ScheduleItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    ListItem(
        headlineContent = { Text(item.performerName) },
        supportingContent = {
            Column {
                Text(item.porchLabel)
                if (item.genres.isNotEmpty()) {
                    Text(item.genres, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        overlineContent = { Text(item.timeRange) },
        modifier = modifier.clickable(onClick = onClick),
    )
}

@Composable
private fun SyncBanner(state: ScheduleUiState, modifier: Modifier = Modifier) {
    val sync = state.sync
    val lastSynced = state.lastSyncedAtEpochMillis
    val (text, isError) = when {
        sync is SyncStatus.Failed && lastSynced != null ->
            "Couldn't update. Showing the schedule saved ${formatSyncTime(lastSynced)}." to true
        // The message is written for the user by the data layer; no exception text reaches here.
        sync is SyncStatus.Failed -> sync.message to true
        lastSynced != null -> "Updated ${formatSyncTime(lastSynced)}" to false
        else -> return
    }
    Text(
        text,
        style = MaterialTheme.typography.labelMedium,
        color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
    )
}

@Composable
private fun EmptyMessage(state: ScheduleUiState, modifier: Modifier = Modifier) {
    val message = when {
        state.isRefreshing -> "Loading the schedule…"
        state.hasNoData -> "No schedule yet. Pull down to try again once you're online."
        state.isFiltered -> "Nothing matches your search."
        else -> "No performances have been scheduled yet."
    }
    Box(modifier.padding(32.dp), contentAlignment = Alignment.Center) {
        Text(message, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private fun formatSyncTime(epochMillis: Long): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(epochMillis))

private object NoScheduleActions : ScheduleActions {
    override fun setSearch(text: String) = Unit
    override fun selectGenre(genre: Genre?) = Unit
    override fun refresh() = Unit
}

@PreviewLightDark
@Composable
private fun SchedulePreview() {
    val sections = PreviewData.schedule.groupBy { it.startMinute }.map { (minute, items) -> ScheduleSection(minute, items.first().timeRange.substringBefore(" –"), items) }
    PreviewSurface {
        ScheduleContent(
            ScheduleUiState(sections, PreviewData.genres, selectedGenre = PreviewData.genres[1], lastSyncedAtEpochMillis = 1_800_000_000_000),
            NoScheduleActions,
            onPorchClick = {},
        )
    }
}

@PreviewLightDark
@Composable
private fun ScheduleOfflinePreview() {
    PreviewSurface {
        ScheduleContent(ScheduleUiState(sync = SyncStatus.Failed(null, "Can't reach the server. Check your connection.")), NoScheduleActions, onPorchClick = {})
    }
}
