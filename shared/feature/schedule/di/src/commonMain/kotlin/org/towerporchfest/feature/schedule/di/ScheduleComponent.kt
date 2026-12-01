package org.towerporchfest.feature.schedule.di

import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.data.EventRepository
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.feature.schedule.ScheduleViewModel
import org.towerporchfest.viewmodel.ViewModelEntry
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesTo

@ContributesTo(AppScope::class)
interface ScheduleComponent {
    @Provides @IntoSet
    fun provideScheduleViewModel(repository: EventRepository, syncEngine: SyncEngine): ViewModelEntry =
        ViewModelEntry(ScheduleViewModel::class) { ScheduleViewModel(repository, syncEngine) }
}
