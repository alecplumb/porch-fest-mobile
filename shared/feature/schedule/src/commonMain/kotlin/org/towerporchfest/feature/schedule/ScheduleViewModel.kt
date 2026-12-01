package org.towerporchfest.feature.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import org.towerporchfest.data.EventRepository
import org.towerporchfest.data.ScheduleFilter
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.data.SyncStatus
import org.towerporchfest.model.Genre
import org.towerporchfest.model.ScheduleItem
import org.towerporchfest.model.ScheduleSection
import org.towerporchfest.model.formatMinuteOfDay

data class ScheduleUiState(
    val sections: List<ScheduleSection> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val search: String = "",
    val selectedGenre: Genre? = null,
    val sync: SyncStatus = SyncStatus.Idle,
    /** Epoch milliseconds of the last successful sync; null before the first one. */
    val lastSyncedAtEpochMillis: Long? = null,
) {
    val isRefreshing: Boolean get() = sync is SyncStatus.Syncing
    val isFiltered: Boolean get() = search.isNotBlank() || selectedGenre != null
    /** Nothing has ever been downloaded, as opposed to a filter matching nothing. */
    val hasNoData: Boolean get() = sections.isEmpty() && !isFiltered && lastSyncedAtEpochMillis == null
}

/** What the user can do on the schedule. The view model implements it; a preview passes a no-op. */
interface ScheduleActions {
    fun setSearch(text: String)

    /** Pass null to clear the genre filter. */
    fun selectGenre(genre: Genre?)

    /** Asks for a sync. The sync runs in the app's scope, so it survives this view model. */
    fun refresh()
}

class ScheduleViewModel(
    private val repository: EventRepository,
    private val syncEngine: SyncEngine,
) : ViewModel(),
    ScheduleActions {
    private val search = MutableStateFlow("")
    private val selectedGenre = MutableStateFlow<Genre?>(null)

    // The text field shows every keystroke at once (state reads `search` directly); the query
    // waits for a pause in typing so each letter doesn't run its own search.
    @OptIn(FlowPreview::class)
    private val filter = combine(search.debounce(SEARCH_DEBOUNCE_MILLIS), selectedGenre) { text, genre -> ScheduleFilter(text, genre?.id) }

    private val sections = filter
        .flatMapLatest { repository.schedule(it) }
        .map { it.toSections() }

    val state: StateFlow<ScheduleUiState> =
        combine(
            combine(sections, repository.genres(), ::Pair),
            combine(search, selectedGenre, ::Pair),
            syncEngine.status,
            repository.lastSyncedAt(),
        ) { (sections, genres), (search, genre), sync, lastSynced ->
            ScheduleUiState(sections, genres, search, genre, sync, lastSynced)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ScheduleUiState())

    override fun setSearch(text: String) = search.update { text }

    override fun selectGenre(genre: Genre?) = selectedGenre.update { genre }

    override fun refresh() = syncEngine.requestSync()

    /** [refresh] for a caller that shows progress until it is done, such as pull to refresh on iOS. */
    suspend fun awaitRefresh() {
        syncEngine.sync()
    }
}

private const val SEARCH_DEBOUNCE_MILLIS = 250L

internal fun List<ScheduleItem>.toSections(): List<ScheduleSection> =
    groupBy { it.startMinute }
        .map { (minute, items) -> ScheduleSection(minute, formatMinuteOfDay(minute), items) }
        .sortedBy { it.startMinute }
