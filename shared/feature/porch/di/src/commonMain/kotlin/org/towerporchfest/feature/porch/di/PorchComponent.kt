package org.towerporchfest.feature.porch.di

import me.tatarka.inject.annotations.IntoSet
import me.tatarka.inject.annotations.Provides
import org.towerporchfest.data.EventRepository
import org.towerporchfest.data.SyncEngine
import org.towerporchfest.feature.porch.HomeViewModel
import org.towerporchfest.feature.porch.PorchDetailViewModel
import org.towerporchfest.viewmodel.ViewModelEntry
import software.amazon.lastmile.kotlin.inject.anvil.AppScope
import software.amazon.lastmile.kotlin.inject.anvil.ContributesTo

@ContributesTo(AppScope::class)
interface PorchComponent {
    @Provides @IntoSet
    fun provideHomeViewModel(repository: EventRepository, syncEngine: SyncEngine): ViewModelEntry =
        ViewModelEntry(HomeViewModel::class) { HomeViewModel(repository, syncEngine) }

    // The porch id is a runtime argument: the caller passes it in the creation extras.
    @Provides @IntoSet
    fun providePorchDetailViewModel(repository: EventRepository): ViewModelEntry =
        ViewModelEntry(PorchDetailViewModel::class) { extras -> PorchDetailViewModel(checkNotNull(extras[PorchDetailViewModel.PorchId]), repository) }
}
