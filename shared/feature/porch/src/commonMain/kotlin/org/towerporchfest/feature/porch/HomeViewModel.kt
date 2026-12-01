package org.towerporchfest.feature.porch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import org.towerporchfest.data.EventRepository
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.data.SyncStatus
import org.towerporchfest.model.Sponsor
import org.towerporchfest.model.SponsorGroup
import org.towerporchfest.model.sponsorLevelTitle

data class HomeUiState(
    /** Sponsors by tier, highest tier first. Empty until the first sync. */
    val sponsorGroups: List<SponsorGroup> = emptyList(),
    val sync: SyncStatus = SyncStatus.Idle,
) {
    val isRefreshing: Boolean get() = sync is SyncStatus.Syncing
}

/** What the user can do on the home tab. The view model implements it; a preview passes a no-op. */
interface HomeActions {
    /** Asks for a sync. The sync runs in the app's scope, so it survives this view model. */
    fun refresh()
}

/** The home ("Porch") tab: festival art and the sponsor list. */
class HomeViewModel(
    repository: EventRepository,
    private val syncEngine: SyncEngine,
) : ViewModel(),
    HomeActions {
    val state: StateFlow<HomeUiState> =
        combine(repository.sponsors(), syncEngine.status) { sponsors, sync ->
            HomeUiState(sponsors.toGroups(), sync)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    override fun refresh() = syncEngine.requestSync()

    /** [refresh] for a caller that shows progress until it is done, such as pull to refresh on iOS. */
    suspend fun awaitRefresh() {
        syncEngine.sync()
    }
}

internal fun List<Sponsor>.toGroups(): List<SponsorGroup> =
    groupBy { it.level }
        .map { (level, sponsors) -> SponsorGroup(level, sponsorLevelTitle(level), sponsors.sortedBy { it.name.lowercase() }) }
        .sortedBy { it.level }
