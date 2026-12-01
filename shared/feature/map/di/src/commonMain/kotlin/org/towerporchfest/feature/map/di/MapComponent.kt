package org.towerporchfest.feature.map.di

import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.data.EventRepository
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.feature.map.MapViewModel
import org.towerporchfest.viewmodel.ViewModelEntry
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesTo

@ContributesTo(AppScope::class)
interface MapComponent {
    @Provides @IntoSet
    fun provideMapViewModel(repository: EventRepository, syncEngine: SyncEngine): ViewModelEntry =
        ViewModelEntry(MapViewModel::class) { MapViewModel(repository, syncEngine) }
}
